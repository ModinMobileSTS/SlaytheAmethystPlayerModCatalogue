package wizardrobe.patches;
import com.evacipated.cardcrawl.modthespire.lib.*;
import guardian.relics.GemstoneGun;
import wizardrobe.GunSelectionSafety;
import wizardrobe.StartingRelicQueue;
/** Queued grant finishes its pickup animation first, then opens the native three-choice flow. */
@SpirePatch2(cls="guardian.relics.GemstoneGun", method="onEquip", paramtypez={})
public final class QueuedGunEquipPatch {
    @SpirePrefixPatch public static SpireReturn<Void> Prefix(GemstoneGun __instance) {
        if (!StartingRelicQueue.isActive(__instance)) return SpireReturn.Continue();
        GunSelectionSafety.beforeEquip(__instance);
        return SpireReturn.Return();
    }
}
