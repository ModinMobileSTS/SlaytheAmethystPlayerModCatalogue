package wizardrobe.relics;

import automaton.AutomatonChar;
import basemod.abstracts.CustomSavable;
import com.evacipated.cardcrawl.mod.stslib.StSLib;
import com.evacipated.cardcrawl.mod.stslib.relics.OnSkipCardRelic;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardSave;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rewards.RewardItem;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.rooms.MonsterRoomBoss;
import com.megacrit.cardcrawl.unlock.UnlockTracker;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import wizardrobe.WizardRobeMod;

/**
 * Knowledge Base: once per floor, a real card-reward victory grants one extra card reward of the same
 * rarity layout containing only cards accepted by {@link #isRewardCard(AbstractCard)}. The offer is saved
 * so reloading a save cannot reroll it.
 */
public class KnowledgeBase extends LobbyRareRelic implements CustomSavable<KnowledgeBase.SavedOffer>, OnSkipCardRelic {
    public static final String ID = WizardRobeMod.makeID("KnowledgeBase");
    private SavedOffer savedOffer;
    private transient AbstractRoom offerRoom;
    private transient RewardItem offer;

    public KnowledgeBase() {
        super(ID, "KnowledgeBase");
    }

    protected KnowledgeBase(String id, String image, String outline) {
        super(id, image, outline);
    }

    protected long rewardSeedSalt() {
        return 4892769456122773545L;
    }

    @Override
    public AbstractRelic makeCopy() {
        return new KnowledgeBase();
    }

    private boolean hasOfferOnThisFloor() {
        return this.savedOffer != null && this.savedOffer.floor == AbstractDungeon.floorNum && this.savedOffer.act == AbstractDungeon.actNum;
    }

    @Override
    public Type savedType() {
        return SavedOffer.class;
    }

    @Override
    public SavedOffer onSave() {
        return this.hasOfferOnThisFloor() ? this.savedOffer : null;
    }

    @Override
    public void onLoad(SavedOffer data) {
        this.savedOffer = data;
        this.offerRoom = null;
        this.offer = null;
    }

    public void beginBattle(AbstractRoom room) {
        if (!room.isBattleOver && !AbstractDungeon.loading_post_combat) {
            this.onLoad(null);
        }
    }

    @Override
    public void onEnterRoom(AbstractRoom room) {
        if (this.offerRoom != null || !this.hasOfferOnThisFloor()) {
            this.onLoad(null);
        }
    }

    @Override
    public void onSkipCard(RewardItem reward) {
    }

    @Override
    public void onSkipSingingBowl(RewardItem reward) {
        this.finishOffer(reward);
    }

    public void finishOffer(RewardItem item) {
        if (item != null && item == this.offer && this.hasOfferOnThisFloor() && AbstractDungeon.getCurrMapNode() != null
                && AbstractDungeon.getCurrRoom() == this.offerRoom) {
            this.savedOffer.finished = true;
        }
    }

    public RewardItem getBattleReward(AbstractPlayer player, AbstractRoom room, List<AbstractCard> normalChoices) {
        if (this.offerRoom != room) {
            if (this.offerRoom != null || !this.hasOfferOnThisFloor()) {
                this.savedOffer = null;
            }
            this.offerRoom = room;
            this.offer = null;
        }
        if (this.savedOffer != null) {
            if (this.savedOffer.finished) {
                return null;
            }
            if (this.offer == null) {
                List<AbstractCard> choices = new ArrayList<AbstractCard>();
                for (CardSave save : this.savedOffer.cards) {
                    AbstractCard card = CardLibrary.getCard(save.id);
                    if (card == null || !this.isRewardCard(card)) continue;
                    choices.add(CardLibrary.getCopy(save.id, save.upgrades, save.misc));
                }
                this.offer = this.makeReward(choices, room);
            }
            return this.offer;
        }
        if (normalChoices == null || normalChoices.isEmpty()) {
            return null;
        }
        this.offer = this.makeReward(this.rollChoices(player, normalChoices), room);
        if (this.offer != null) {
            this.savedOffer = new SavedOffer(this.offer);
            this.flash();
        }
        return this.offer;
    }

    private RewardItem makeReward(List<AbstractCard> choices, AbstractRoom room) {
        if (choices.isEmpty()) {
            return null;
        }
        RewardItem reward = StSLib.generateCardReward(choices, room instanceof MonsterRoomBoss);
        reward.text = this.DESCRIPTIONS[1];
        return reward;
    }

    private List<AbstractCard> rollChoices(AbstractPlayer player, List<AbstractCard> normalChoices) {
        List<AbstractCard> pool = new ArrayList<AbstractCard>();
        boolean allUnlocked = Settings.treatEverythingAsUnlocked();
        for (AbstractCard card : CardLibrary.getAllCards()) {
            if (!this.isRewardCard(card) || !allUnlocked && UnlockTracker.isCardLocked(card.cardID)) continue;
            pool.add(card);
        }
        Collections.sort(pool, Comparator.comparing((AbstractCard card) -> card.cardID));
        long runSeed = Settings.seed == null ? 0L : Settings.seed;
        Random random = new Random(runSeed ^ (long) AbstractDungeon.floorNum * -7046029254386353131L ^ this.rewardSeedSalt());
        List<AbstractCard> choices = new ArrayList<AbstractCard>();
        for (AbstractCard slot : normalChoices) {
            if (pool.isEmpty()) break;
            List<AbstractCard> matching = new ArrayList<AbstractCard>();
            for (AbstractCard card : pool) {
                if (card.rarity == slot.rarity) {
                    matching.add(card);
                }
            }
            List<AbstractCard> candidates = matching.isEmpty() ? pool : matching;
            AbstractCard chosen = candidates.get(random.nextInt(candidates.size()));
            pool.remove(chosen);
            AbstractCard copy = chosen.makeCopy();
            if (slot.upgraded && copy.canUpgrade()) {
                copy.upgrade();
            }
            for (AbstractRelic relic : player.relics) {
                relic.onPreviewObtainCard(copy);
            }
            choices.add(copy);
        }
        return choices;
    }

    protected boolean isRewardCard(AbstractCard card) {
        boolean rightColor = card.color == AutomatonChar.Enums.BRONZE_AUTOMATON;
        boolean rightType = card.type == AbstractCard.CardType.ATTACK || card.type == AbstractCard.CardType.SKILL || card.type == AbstractCard.CardType.POWER;
        boolean rightRarity = card.rarity == AbstractCard.CardRarity.COMMON || card.rarity == AbstractCard.CardRarity.UNCOMMON || card.rarity == AbstractCard.CardRarity.RARE;
        return rightColor && rightType && rightRarity;
    }

    public static final class SavedOffer {
        private int floor;
        private int act;
        private ArrayList<CardSave> cards = new ArrayList<CardSave>();
        private boolean finished;

        private SavedOffer() {
        }

        SavedOffer(RewardItem reward) {
            this.floor = AbstractDungeon.floorNum;
            this.act = AbstractDungeon.actNum;
            for (AbstractCard card : reward.cards) {
                this.cards.add(new CardSave(card.cardID, card.timesUpgraded, card.misc));
            }
        }
    }
}
