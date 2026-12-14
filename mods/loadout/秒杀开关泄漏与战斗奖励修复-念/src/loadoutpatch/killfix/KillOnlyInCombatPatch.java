package loadoutpatch.killfix;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import loadout.relics.TildeKey;

/**
 * Prevents Loadout from queueing instant kills while no combat is running.
 *
 * <p>{@code TildeKey.killAllMonsters()} is reachable outside of combat (most notably from
 * {@code StatModSelectScreen.close()} whenever the "kill all enemies" switch is on, and from
 * Ctrl + right click). The queued {@code InstantKillAction}s stay in the global action queue
 * and fire later - typically at the start of the next battle - which makes enemies die after
 * the switch was already turned off, and makes them die outside the normal battle flow.
 */
@SpirePatch2(clz = TildeKey.class, method = "killAllMonsters", paramtypez = {})
public class KillOnlyInCombatPatch {

    @SpirePrefixPatch
    public static SpireReturn<Void> Prefix() {
        try {
            if (!KillActions.isActiveCombat()) {
                return SpireReturn.Return();
            }
        } catch (Throwable t) {
            // never break the parent feature because of a guard failure
        }
        return SpireReturn.Continue();
    }
}
