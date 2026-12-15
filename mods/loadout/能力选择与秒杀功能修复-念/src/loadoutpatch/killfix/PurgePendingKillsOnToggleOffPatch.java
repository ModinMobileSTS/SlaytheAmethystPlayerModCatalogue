package loadoutpatch.killfix;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import loadout.LoadoutMod;
import loadout.relics.TildeKey;
import loadout.screens.HeaderButtonPlus;
import loadout.screens.StatModSortHeader;

/**
 * Makes turning the "kill all enemies" switch off take effect immediately: any kill action
 * that was already queued while the switch was on is dropped instead of executing later
 * (for example at the start of the next battle).
 */
@SpirePatch2(clz = StatModSortHeader.class, method = "didChangeOrder", paramtypez = { HeaderButtonPlus.class, boolean.class })
public class PurgePendingKillsOnToggleOffPatch {

    @SpirePostfixPatch
    public static void Postfix() {
        try {
            if (!TildeKey.isKillAllMode) {
                int removed = KillActions.purgePendingKills();
                if (removed > 0) {
                    LoadoutMod.logger.info("[LoadoutKillFix] dropped " + removed
                            + " pending instant-kill action(s) after the kill-all switch was turned off.");
                }
            }
        } catch (Throwable t) {
            LoadoutMod.logger.warn("[LoadoutKillFix] failed to purge pending instant-kill actions", t);
        }
    }
}
