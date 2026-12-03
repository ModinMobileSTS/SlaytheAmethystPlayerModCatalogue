package wizardrobe.relics;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardBrieflyEffect;
import wizardrobe.WizardRobeMod;
import wizardrobe.cards.PunchedSocketsModifier;

/** Hole Puncher: on pickup (counter +1 per copy) opens a grid to add one socket to a deck card. */
public final class HolePuncher extends LobbyRareRelic {
    public static final String ID = WizardRobeMod.makeID("HolePuncher");
    private transient CardGroup choices;
    private transient AbstractRoom selectingRoom;
    private transient AbstractRoom.RoomPhase previousPhase;

    public HolePuncher() {
        super(ID, "images/relics/drill.png", "images/relics/outline/drill.png");
    }

    @Override
    public AbstractRelic makeCopy() {
        return new HolePuncher();
    }

    @Override
    public void onEquip() {
        this.counter = Math.max(0, this.counter) + 1;
    }

    @Override
    public void update() {
        super.update();
        if (AbstractDungeon.player == null || AbstractDungeon.getCurrMapNode() == null) {
            return;
        }
        if (this.choices != null) {
            if (!AbstractDungeon.gridSelectScreen.selectedCards.isEmpty()) {
                AbstractCard selected = AbstractDungeon.gridSelectScreen.selectedCards.get(0);
                if (!this.choices.contains(selected)) {
                    return;
                }
                if (AbstractDungeon.player.masterDeck.contains(selected) && PunchedSocketsModifier.punch(selected)) {
                    this.flash();
                    AbstractDungeon.effectsQueue.add(new ShowCardBrieflyEffect(selected.makeStatEquivalentCopy()));
                }
                AbstractDungeon.gridSelectScreen.selectedCards.clear();
                if (this.selectingRoom == AbstractDungeon.getCurrRoom()) {
                    this.selectingRoom.phase = this.previousPhase;
                }
                this.choices = null;
                this.selectingRoom = null;
                if (--this.counter <= 0) {
                    this.counter = -1;
                }
            }
            return;
        }
        if (this.counter <= 0 || AbstractDungeon.isScreenUp || AbstractDungeon.getCurrRoom() == null
                || AbstractDungeon.getCurrRoom().phase == AbstractRoom.RoomPhase.COMBAT
                || AbstractDungeon.player.masterDeck.isEmpty() || !AbstractDungeon.gridSelectScreen.selectedCards.isEmpty()) {
            return;
        }
        CardGroup eligible = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
        for (AbstractCard card : AbstractDungeon.player.masterDeck.group) {
            if (!PunchedSocketsModifier.canPunch(card)) continue;
            eligible.addToBottom(card);
        }
        if (eligible.isEmpty()) {
            this.counter = -1;
            return;
        }
        this.choices = eligible;
        this.selectingRoom = AbstractDungeon.getCurrRoom();
        this.previousPhase = this.selectingRoom.phase;
        this.selectingRoom.phase = AbstractRoom.RoomPhase.INCOMPLETE;
        AbstractDungeon.gridSelectScreen.open(this.choices, 1, this.DESCRIPTIONS[1], false, false, false, false);
    }
}
