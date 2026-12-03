package wizardrobe.patches;
import com.evacipated.cardcrawl.modthespire.lib.*;
import guardian.relics.GemstoneGun;
import wizardrobe.GunSelectionSafety;
@SpirePatch2(cls="guardian.relics.GemstoneGun", method="atBattleStart", paramtypez={})
public final class GunBattleSafetyPatch {
    @SpirePrefixPatch public static SpireReturn<Void> Prefix(GemstoneGun __instance) {
        return GunSelectionSafety.battleAllowed(__instance) ? SpireReturn.Continue() : SpireReturn.Return();
    }
}
