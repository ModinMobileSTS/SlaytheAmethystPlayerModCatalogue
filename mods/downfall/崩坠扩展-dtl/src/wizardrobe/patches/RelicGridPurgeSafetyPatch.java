package wizardrobe.patches;
import com.evacipated.cardcrawl.modthespire.lib.*;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import wizardrobe.GunSelectionSafety;
import wizardrobe.relics.HolePuncher;
@SpirePatch2(cls="com.megacrit.cardcrawl.rooms.ShopRoom", method="updatePurge", paramtypez={})
public final class RelicGridPurgeSafetyPatch {
    public static boolean ownedGrid() {
        if (AbstractDungeon.player == null) return false;
        if (GunSelectionSafety.ownsAnyGrid()) return true;
        for (AbstractRelic relic : AbstractDungeon.player.relics)
            if (relic instanceof HolePuncher && ((HolePuncher) relic).ownsGrid()) return true;
        return false;
    }
    @SpirePrefixPatch public static SpireReturn<Void> Prefix() {
        return ownedGrid() ? SpireReturn.Return() : SpireReturn.Continue();
    }
}
