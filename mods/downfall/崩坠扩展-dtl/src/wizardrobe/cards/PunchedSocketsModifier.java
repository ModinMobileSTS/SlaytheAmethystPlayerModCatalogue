package wizardrobe.cards;

import basemod.abstracts.AbstractCardModifier;
import basemod.helpers.CardModifierManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import guardian.GuardianMod;
import guardian.cards.AbstractGemCard;
import guardian.cards.AbstractGuardianCard;
import guardian.cards.Strike_Guardian;
import java.util.ArrayList;

/** Card modifier that adds extra gem sockets to non-Guardian cards ("Hole Puncher"). */
public final class PunchedSocketsModifier extends AbstractCardModifier {
    public static final String ID = "wizardrobe:PunchedSockets";
    public static final int MAX_USES = 5;
    public int punches = 0;
    public ArrayList<GuardianMod.socketTypes> gems = new ArrayList<GuardianMod.socketTypes>();
    private static transient AbstractGuardianCard helper;

    public static PunchedSocketsModifier get(AbstractCard card) {
        if (card == null) {
            return null;
        }
        for (AbstractCardModifier mod : CardModifierManager.getModifiers(card, ID)) {
            if (!(mod instanceof PunchedSocketsModifier)) continue;
            return (PunchedSocketsModifier) mod;
        }
        return null;
    }

    public static boolean isSafeHost(AbstractCard card) {
        if (card == null || card.cost < -1 || card instanceof AbstractGemCard || card.color == AbstractCard.CardColor.CURSE
                || card.rarity == AbstractCard.CardRarity.CURSE || card.hasTag(GuardianMod.GEM)) {
            return false;
        }
        if (card instanceof AbstractGuardianCard && ((AbstractGuardianCard) card).thisGemsType != null) {
            return false;
        }
        return card.type == AbstractCard.CardType.ATTACK || card.type == AbstractCard.CardType.SKILL || card.type == AbstractCard.CardType.POWER;
    }

    public static boolean isSafeGem(AbstractCard card) {
        if (!(card instanceof AbstractGemCard) || !card.hasTag(GuardianMod.GEM) || ((AbstractGuardianCard) card).thisGemsType == null) {
            return false;
        }
        AbstractGuardianCard gem = (AbstractGuardianCard) card;
        PunchedSocketsModifier extra = PunchedSocketsModifier.get(card);
        boolean carriesSockets = extra != null && (extra.punches != 0 || extra.gems != null && !extra.gems.isEmpty());
        boolean nativeSockets = gem.socketCount != null && gem.socketCount != 0 || gem.sockets != null && !gem.sockets.isEmpty();
        return !carriesSockets && !nativeSockets;
    }

    public void sanitize(AbstractCard card) {
        if (this.gems == null) {
            this.gems = new ArrayList<GuardianMod.socketTypes>();
        }
        if (!PunchedSocketsModifier.isSafeHost(card)) {
            this.punches = 0;
            this.gems.clear();
            return;
        }
        this.punches = Math.max(0, Math.min(MAX_USES, this.punches));
        this.gems.removeIf(gem -> gem == null);
        while (this.gems.size() > this.punches) {
            this.gems.remove(this.gems.size() - 1);
        }
    }

    public static void repairGroup(CardGroup group) {
        if (group == null) {
            return;
        }
        for (AbstractCard card : new ArrayList<AbstractCard>(group.group)) {
            PunchedSocketsModifier mod = PunchedSocketsModifier.get(card);
            if (mod == null) continue;
            mod.sanitize(card);
            if (PunchedSocketsModifier.isSafeHost(card)) continue;
            CardModifierManager.removeSpecificModifier(card, mod, true);
        }
    }

    public static boolean canPunch(AbstractCard card) {
        if (!PunchedSocketsModifier.isSafeHost(card)) {
            return false;
        }
        PunchedSocketsModifier mod = PunchedSocketsModifier.get(card);
        if (mod != null) {
            mod.sanitize(card);
        }
        return mod == null || mod.punches < MAX_USES;
    }

    public static boolean punch(AbstractCard card) {
        if (!PunchedSocketsModifier.canPunch(card)) {
            return false;
        }
        PunchedSocketsModifier mod = PunchedSocketsModifier.get(card);
        if (mod == null) {
            mod = new PunchedSocketsModifier();
            mod.punches = 1;
            CardModifierManager.addModifier(card, mod);
        } else {
            ++mod.punches;
            card.initializeDescription();
        }
        return true;
    }

    public boolean hasEmptySocket() {
        return this.punches > 0 && this.punches <= MAX_USES && this.gems != null && this.punches > this.gems.size();
    }

    public boolean insert(AbstractCard card, AbstractGuardianCard gem) {
        this.sanitize(card);
        if (!(PunchedSocketsModifier.isSafeHost(card) && this.hasEmptySocket() && PunchedSocketsModifier.isSafeGem(gem) && card != gem
                && AbstractDungeon.player != null && PunchedSocketsModifier.get(card) == this
                && AbstractDungeon.player.masterDeck.contains(card) && AbstractDungeon.player.masterDeck.contains(gem))) {
            return false;
        }
        this.gems.add(gem.thisGemsType);
        AbstractDungeon.player.masterDeck.removeCard(gem);
        card.initializeDescription();
        return true;
    }

    private AbstractGuardianCard helper() {
        if (helper == null) {
            helper = new Strike_Guardian();
        }
        helper.socketCount = this.punches;
        helper.sockets = new ArrayList<GuardianMod.socketTypes>(this.gems);
        return helper;
    }

    @Override
    public String identifier(AbstractCard card) {
        return ID;
    }

    @Override
    public String modifyDescription(String raw, AbstractCard card) {
        this.sanitize(card);
        if (this.punches <= 0) {
            return raw;
        }
        return this.helper().updateGemDescription(raw, true);
    }

    @Override
    public boolean shouldApply(AbstractCard card) {
        return PunchedSocketsModifier.isSafeHost(card);
    }

    @Override
    public void onUse(AbstractCard card, AbstractCreature target, UseCardAction action) {
        this.sanitize(card);
        if (this.gems.isEmpty() || AbstractDungeon.player == null || AbstractDungeon.actionManager == null || AbstractDungeon.getCurrMapNode() == null) {
            return;
        }
        AbstractRoom room = AbstractDungeon.getCurrRoom();
        if (room == null || room.phase != AbstractRoom.RoomPhase.COMBAT || room.monsters == null || room.isBattleOver || room.smoked) {
            return;
        }
        Strike_Guardian effects = new Strike_Guardian();
        effects.sockets = new ArrayList<GuardianMod.socketTypes>(this.gems);
        effects.useGems(AbstractDungeon.player, target instanceof AbstractMonster ? (AbstractMonster) target : null);
    }

    @Override
    public void onRender(AbstractCard card, SpriteBatch sb) {
        this.sanitize(card);
        if (card.isFlipped || this.punches <= 0 || GuardianMod.socketTextures.isEmpty()) {
            return;
        }
        float oldColor = sb.getPackedColor();
        sb.setColor(1.0f, 1.0f, 1.0f, 1.0f);
        float s = card.drawScale * Settings.scale;
        for (int i = 0; i < this.punches; ++i) {
            int index = i < this.gems.size() ? PunchedSocketsModifier.textureIndex(this.gems.get(i)) : 0;
            Texture texture = GuardianMod.socketTextures.get(index);
            sb.draw(texture, card.current_x - 256.0f - (float) i * 28.0f * s, card.current_y - 256.0f + 28.0f * s,
                    256.0f, 256.0f, 512.0f, 512.0f, s, s, card.angle, 0, 0, 512, 512, false, false);
        }
        sb.setColor(oldColor);
    }

    private static int textureIndex(GuardianMod.socketTypes gem) {
        switch (gem) {
            case RED: return 1;
            case GREEN: return 2;
            case ORANGE: return 3;
            case WHITE: return 4;
            case CYAN: return 5;
            case BLUE: return 6;
            case CRIMSON: return 7;
            case FRAGMENTED: return 8;
            case PURPLE: return 9;
            case SYNTHETIC: return 10;
            case YELLOW: return 11;
            case LIGHTBLUE: return 12;
            default: return 0;
        }
    }

    @Override
    public AbstractCardModifier makeCopy() {
        PunchedSocketsModifier copy = new PunchedSocketsModifier();
        copy.punches = this.punches;
        copy.gems = new ArrayList<GuardianMod.socketTypes>(this.gems);
        return copy;
    }
}
