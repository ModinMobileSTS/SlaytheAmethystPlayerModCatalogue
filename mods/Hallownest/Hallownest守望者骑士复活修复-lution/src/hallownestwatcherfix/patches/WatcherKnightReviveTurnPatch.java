package hallownestwatcherfix.patches;

import Hallownest.monsters.CityofTearsEnemies.eliteWatcherKnight;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.actions.GameActionManager;

/**
 * 守望者骑士在 halfDead（假死）状态下出手时，无条件走原版 takeTurn() 的 case 3 复活分支。
 *
 * 原实现里 nextMove 是 4（FakeDead 里设的“空过”分支），要等一次 RollMoveAction → getMove()
 * 把招式换成 3、且意图被刷新，下一回合才能复活；这条链任何一环没接上就永远停在 case 4 空过。
 * 这里直接按 halfDead 状态把 nextMove 改成 3，复活的时机不再依赖任何招式/意图状态。
 *
 * 复活后 takeTurn() 末尾照旧 addToBottom(new RollMoveAction(this)) → getMove()，
 * 那时 halfDead 已经是 false，由 WatcherKnightReviveMovePatch 清掉历史里遗留的 4 并正常掷招。
 */
@SpirePatch2(clz = eliteWatcherKnight.class, method = "takeTurn", paramtypez = {})
public class WatcherKnightReviveTurnPatch {

    /** eliteWatcherKnight.REVIVE_MOVE */
    private static final byte REVIVE_MOVE = 3;

    @SpirePrefixPatch
    public static void prefix(eliteWatcherKnight __instance) {
        if (__instance.halfDead && __instance.nextMove != REVIVE_MOVE) {
            Diag.log("takeTurn: halfDead with nextMove=" + __instance.nextMove
                    + " intent=" + __instance.intent + " turn=" + GameActionManager.turn
                    + " -> force case 3 (revive)");
            __instance.nextMove = REVIVE_MOVE;
        }
    }
}
