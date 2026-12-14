package loadoutpatch.powerselect;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import loadout.LoadoutMod;
import loadout.relics.AbstractCustomScreenRelic;
import loadout.screens.PowerSelectScreen;

/**
 * Filters the power list immediately before the power selection screen builds its buttons.
 *
 * <p>Mods may call {@code BaseMod.addPower} after Loadout generated its power list (for
 * example when a run or a pack loads), so the map can still contain modded powers by the time
 * the screen is opened. Cleaning it here guarantees the {@code PowerButton} loop never
 * reflects {@code powerStrings} of an incompatible modded power.
 */
@SpirePatch2(clz = PowerSelectScreen.class, method = SpirePatch.CONSTRUCTOR, paramtypez = { AbstractCustomScreenRelic.class })
public class PowerSelectScreenVanillaOnlyPatch {

    @SpirePrefixPatch
    public static void Prefix() {
        try {
            int removed = VanillaPowerFilter.apply();
            if (removed > 0) {
                LoadoutMod.logger.info("[LoadoutPowerFix] removed " + removed
                        + " modded/unsupported power(s) right before building the power selection screen; "
                        + VanillaPowerFilter.size() + " power(s) listed.");
            }
        } catch (Throwable t) {
            LoadoutMod.logger.warn("[LoadoutPowerFix] failed to restrict the power list", t);
        }
    }
}
