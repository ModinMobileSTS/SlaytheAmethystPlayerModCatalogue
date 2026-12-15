package loadoutpatch.killfix;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.screens.CombatRewardScreen;
import loadout.LoadoutMod;
import loadout.screens.AbstractSelectScreen;

/**
 * Restores the vanilla combat reward screen after a Loadout selection screen is closed.
 *
 * <p>{@code AbstractSelectScreen.close()} replaces {@code AbstractDungeon.screen} with
 * {@code FTUE} and then calls {@code AbstractDungeon.closeCurrentScreen()}. When the battle
 * reward screen opened (or was about to open) <em>while</em> the Loadout screen was up - which
 * happens when the kill-all switch wipes the room and the room finishes its battle - the
 * reward screen state is overwritten: {@code screen} ends up as {@code NONE} with
 * {@code isScreenUp == false} while the room is already {@code COMPLETE}. The rewards list is
 * still there, but nothing ever shows it again, so the reward page is lost until the save is
 * reloaded.
 *
 * <p>This postfix detects exactly that lost state and re-opens the reward screen through the
 * vanilla {@code CombatRewardScreen.reopen()} path (the same call
 * {@code AbstractDungeon.openPreviousScreen(COMBAT_REWARD)} uses).
 */
@SpirePatch2(clz = AbstractSelectScreen.class, method = "close", paramtypez = {})
public class RestoreCombatRewardAfterScreenClosePatch {

    @SpirePostfixPatch
    public static void Postfix() {
        try {
            // something else is already on screen - leave vanilla behaviour alone
            if (AbstractDungeon.isScreenUp) {
                return;
            }
            AbstractDungeon.CurrentScreen current = AbstractDungeon.screen;
            if (current != AbstractDungeon.CurrentScreen.NONE && current != AbstractDungeon.CurrentScreen.FTUE) {
                return;
            }
            AbstractRoom room = AbstractDungeon.getCurrRoom();
            if (room == null || room.phase != AbstractRoom.RoomPhase.COMPLETE) {
                return;
            }
            if (!room.rewardTime) {
                return;
            }
            CombatRewardScreen rewardScreen = AbstractDungeon.combatRewardScreen;
            if (rewardScreen == null || rewardScreen.rewards == null || rewardScreen.rewards.isEmpty()) {
                return;
            }
            AbstractDungeon.overlayMenu.showBlackScreen(0.5f);
            rewardScreen.reopen();
            LoadoutMod.logger.info("[LoadoutKillFix] restored the combat reward screen that was lost while a Loadout screen was open.");
        } catch (Throwable t) {
            LoadoutMod.logger.warn("[LoadoutKillFix] failed to restore the combat reward screen", t);
        }
    }
}
