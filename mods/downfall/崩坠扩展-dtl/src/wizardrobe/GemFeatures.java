package wizardrobe;

import basemod.BaseMod;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.RunModStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.powers.FrailPower;
import com.megacrit.cardcrawl.powers.VulnerablePower;
import com.megacrit.cardcrawl.powers.WeakPower;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.screens.custom.CustomMod;
import java.util.List;

/** Custom-mode modifiers: "Seventh Mistress' Wrath" and the optional "Campfire Auction exclusive lot". */
public final class GemFeatures {
    private GemFeatures() {
    }

    public static void loadStrings() {
        BaseMod.loadCustomStringsFile(RunModStrings.class, "wizardrobe/localization/RunModStrings.json");
    }

    public static void addOptions(List<CustomMod> mods) {
        if (mods.stream().noneMatch(m -> GemRules.HUNTER.equals(m.ID))) {
            mods.add(new CustomMod(GemRules.HUNTER, "g", true));
        }
        if (mods.stream().noneMatch(m -> GemRules.GEM_POWER.equals(m.ID))) {
            mods.add(new CustomMod(GemRules.GEM_POWER, "g", true));
        }
        if (mods.stream().noneMatch(m -> GemRules.WRATH.equals(m.ID))) {
            mods.add(new CustomMod(GemRules.WRATH, "r", true));
        }
        if (GemRules.auctionLoaded() && mods.stream().noneMatch(m -> GemRules.AUCTION.equals(m.ID))) {
            mods.add(new CustomMod(GemRules.AUCTION, "g", true));
        }
    }

    public static int gemBlock(AbstractCard card) {
        if (card == null) return 0;
        int count = Math.min(5, GemRules.gemCount(card));
        if (card.type == AbstractCard.CardType.SKILL) return 3 * count;
        if (card.type == AbstractCard.CardType.POWER) return 6 * count;
        return 0;
    }

    private static void grantGemBlock(AbstractCard card) {
        if (card == null || card.dontTriggerOnUseCard || !GemRules.enabled(GemRules.GEM_POWER)
                || AbstractDungeon.player == null || AbstractDungeon.actionManager == null
                || AbstractDungeon.getCurrMapNode() == null) return;
        AbstractRoom room = AbstractDungeon.getCurrRoom();
        if (room == null || room.phase != AbstractRoom.RoomPhase.COMBAT || room.isBattleOver) return;
        int block = gemBlock(card);
        if (block > 0) AbstractDungeon.actionManager.addToBottom(
                new com.megacrit.cardcrawl.actions.common.GainBlockAction(AbstractDungeon.player, AbstractDungeon.player, block));
    }

    /** Seventh Mistress' Wrath: playing a gemmed card inflicts 1 Weak / Vulnerable / Frail on the player. */
    public static void cardUsed(AbstractCard card) {
        grantGemBlock(card);
        if (!GemRules.enabled(GemRules.WRATH) || !GemRules.hasGem(card) || card.dontTriggerOnUseCard
                || AbstractDungeon.player == null || AbstractDungeon.actionManager == null || AbstractDungeon.getCurrMapNode() == null) {
            return;
        }
        AbstractRoom room = AbstractDungeon.getCurrRoom();
        if (room == null || room.phase != AbstractRoom.RoomPhase.COMBAT || room.isBattleOver) {
            return;
        }
        AbstractPower power;
        switch (AbstractDungeon.cardRandomRng.random(2)) {
            case 0:
                power = new WeakPower(AbstractDungeon.player, 1, false);
                break;
            case 1:
                power = new VulnerablePower(AbstractDungeon.player, 1, false);
                break;
            default:
                power = new FrailPower(AbstractDungeon.player, 1, false);
                break;
        }
        AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(AbstractDungeon.player, AbstractDungeon.player, power, 1));
    }
}
