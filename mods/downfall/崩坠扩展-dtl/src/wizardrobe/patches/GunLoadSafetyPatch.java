package wizardrobe.patches;
import com.evacipated.cardcrawl.modthespire.lib.*;
import guardian.relics.GemstoneGun;
import java.util.ArrayList;
import wizardrobe.GunSelectionSafety;
@SpirePatch2(cls="guardian.relics.GemstoneGun", method="onLoad", paramtypez={ArrayList.class})
public final class GunLoadSafetyPatch {
    @SpirePrefixPatch public static SpireReturn<Void> Prefix(GemstoneGun __instance, Object[] __args) {
        GunSelectionSafety.load(__instance, (ArrayList<?>) __args[0]);
        return SpireReturn.Return();
    }
}
