package loadoutpatch.powerselect;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import loadout.LoadoutMod;

/**
 * Sanitizes the power list right after Loadout builds it, so modded powers that were already
 * registered in {@code BaseMod} at that point never reach the power selection screen.
 */
@SpirePatch2(clz = LoadoutMod.class, method = "createStuffLists", paramtypez = {})
public class PowerListVanillaOnlyPatch {

    @SpirePostfixPatch
    public static void Postfix() {
        try {
            int removed = VanillaPowerFilter.apply();
            LoadoutMod.logger.info("[LoadoutPowerFix] power list restricted to base game powers; "
                    + removed + " modded/unsupported power(s) removed, "
                    + VanillaPowerFilter.size() + " power(s) kept.");
        } catch (Throwable t) {
            LoadoutMod.logger.warn("[LoadoutPowerFix] failed to restrict the power list", t);
        }
    }
}
