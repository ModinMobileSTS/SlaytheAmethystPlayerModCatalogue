package loadoutpatch.killfix;

import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.InstantKillAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import java.util.ArrayList;

/**
 * Shared helpers for the Loadout kill-all-enemies fixes.
 *
 * <p>Loadout's {@code TildeKey.killAllMonsters()} queues one vanilla
 * {@link InstantKillAction} per monster of the current room onto
 * {@code AbstractDungeon.actionManager}. That queue is a global singleton which survives room
 * and battle changes, so an unconditional call (for example
 * {@code StatModSelectScreen.close()} while the "kill all enemies" switch is on) can leave
 * kill actions behind that only execute in the <em>next</em> battle - the enemies then die
 * even though the switch has been turned off in the meantime.
 */
public final class KillActions {

    private KillActions() {
    }

    /**
     * @return true only while a real, still running combat is going on
     */
    public static boolean isActiveCombat() {
        AbstractRoom room = AbstractDungeon.getCurrRoom();
        if (room == null) {
            return false;
        }
        if (room.phase != AbstractRoom.RoomPhase.COMBAT) {
            return false;
        }
        if (room.isBattleOver) {
            return false;
        }
        if (AbstractDungeon.loading_post_combat) {
            return false;
        }
        return AbstractDungeon.getMonsters() != null;
    }

    /**
     * Drops every not-yet-executed kill action from the action queue.
     *
     * @return how many queued actions were removed
     */
    public static int purgePendingKills() {
        int removed = 0;
        ArrayList<AbstractGameAction> actions = AbstractDungeon.actionManager.actions;
        if (actions != null) {
            for (int i = actions.size() - 1; i >= 0; --i) {
                if (actions.get(i) instanceof InstantKillAction) {
                    actions.remove(i);
                    ++removed;
                }
            }
        }
        ArrayList<AbstractGameAction> preTurnActions = AbstractDungeon.actionManager.preTurnActions;
        if (preTurnActions != null) {
            for (int i = preTurnActions.size() - 1; i >= 0; --i) {
                if (preTurnActions.get(i) instanceof InstantKillAction) {
                    preTurnActions.remove(i);
                    ++removed;
                }
            }
        }
        return removed;
    }
}
