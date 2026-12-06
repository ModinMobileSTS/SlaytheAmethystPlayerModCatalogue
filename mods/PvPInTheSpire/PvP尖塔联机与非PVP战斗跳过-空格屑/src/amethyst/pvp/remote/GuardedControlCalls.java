package amethyst.pvp.remote;

import pvp_in_the_spire.character.ControlMoster;

/**
 * Null safe entry points for the packet handlers that still assume the legacy single-monster mode.
 *
 * <p>The parent mod handles packets 10007 (evoke orb), 10010 (decrease slots), 10018 (make it die)
 * and 10021 (clear debuffs) with {@code ControlMoster.instance.xxx()} without a null check.
 * {@code ControlMoster} is never created in the normal team battle mode, so that call dereferences
 * {@code null} and terminates the game. These helpers simply skip the call in that case; with a
 * legacy monster present the original behaviour is unchanged.
 */
public final class GuardedControlCalls {

    private GuardedControlCalls() {
    }

    public static void evokeOrb(ControlMoster monster) {
        if (monster == null) {
            return;
        }
        try {
            monster.evokeOrb();
        } catch (Throwable t) {
            RemoteSupport.log("evoking the orb on the legacy monster failed: " + t);
        }
    }

    public static void decreaseMaxOrbSlots(ControlMoster monster, int amount) {
        if (monster == null) {
            return;
        }
        try {
            monster.decreaseMaxOrbSlots(amount);
        } catch (Throwable t) {
            RemoteSupport.log("decreasing the orb slots on the legacy monster failed: " + t);
        }
    }

    public static void makeItDie(ControlMoster monster) {
        if (monster == null) {
            return;
        }
        try {
            monster.makeItDie();
        } catch (Throwable t) {
            RemoteSupport.log("killing the legacy monster failed: " + t);
        }
    }

    public static void removeAllDebuff(ControlMoster monster) {
        if (monster == null) {
            return;
        }
        try {
            monster.removeAllDebuff();
        } catch (Throwable t) {
            RemoteSupport.log("clearing the debuffs of the legacy monster failed: " + t);
        }
    }
}
