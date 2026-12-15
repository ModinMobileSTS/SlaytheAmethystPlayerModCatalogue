package loadoutpatch.killfix;

import basemod.ReflectionHacks;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import java.util.HashMap;
import loadout.LoadoutMod;
import loadout.relics.TildeKey;
import loadout.screens.AbstractSelectScreen;
import loadout.screens.HeaderButtonPlus;
import loadout.screens.StatModSortHeader;

/**
 * Turns the "kill all enemies" switch off when a save is loaded.
 *
 * <p>{@code TildeKey.onSave()} stores {@code isKillAllMode} inside the run save and
 * {@code onLoad()} restores it, so after saving and reloading (the usual workaround for the
 * lost reward screen) the mode silently comes back and keeps wiping every following room even
 * though the player believes the switch is off. Resetting it on load keeps the in-session
 * state and the saved state from diverging in a way the player cannot see.
 */
@SpirePatch2(clz = TildeKey.class, method = "onLoad", paramtypez = { HashMap.class })
public class ResetKillAllModeOnLoadPatch {

    @SpirePostfixPatch
    public static void Postfix(TildeKey __instance) {
        try {
            if (!TildeKey.isKillAllMode) {
                return;
            }
            TildeKey.isKillAllMode = false;
            resetSwitchVisual(__instance);
            LoadoutMod.logger.info("[LoadoutKillFix] kill-all switch turned OFF after loading a save.");
        } catch (Throwable t) {
            LoadoutMod.logger.warn("[LoadoutKillFix] failed to reset the kill-all switch on load", t);
        }
    }

    private static void resetSwitchVisual(TildeKey relic) {
        if (relic == null || relic.selectScreen == null) {
            return;
        }
        Object header = ReflectionHacks.getPrivate(relic.selectScreen, AbstractSelectScreen.class, "sortHeader");
        if (!(header instanceof StatModSortHeader)) {
            return;
        }
        Object button = ReflectionHacks.getPrivate(header, StatModSortHeader.class, "killAllButton");
        if (button instanceof HeaderButtonPlus) {
            HeaderButtonPlus killAll = (HeaderButtonPlus) button;
            killAll.isAscending = false;
            killAll.isActive = false;
        }
    }
}
