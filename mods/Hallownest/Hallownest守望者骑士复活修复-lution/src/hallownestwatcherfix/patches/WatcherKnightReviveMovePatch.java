package hallownestwatcherfix.patches;

import Hallownest.monsters.CityofTearsEnemies.eliteWatcherKnight;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

import java.util.ArrayList;

/**
 * 守望者骑士（二章精英 eliteWatcherKnight）的「增员复活」招式切换。
 *
 * 原实现靠 getMove() 里 `if (lastMove((byte)4)) setMove(3, UNKNOWN);` 这种
 * “招式历史最后一条是不是 4”的历史判断来切回复活招式，并且 setMove 只写 this.move，
 * nextMove 只有 createIntent() 才更新（这个类只在 FakeDead() 里调用过一次）。
 *
 * 这里改成按状态判断：
 *   - halfDead == true：直接 setMove(3) 并立刻 createIntent()，nextMove 立刻变成 3；
 *   - halfDead == false：把招式历史里遗留的那条 4（假死时压进去的）删掉，
 *     否则原版 getMove 还会再选一次复活招式，导致刚复活的骑士下一回合又 Revive 一次。
 */
@SpirePatch2(clz = eliteWatcherKnight.class, method = "getMove", paramtypez = {int.class})
public class WatcherKnightReviveMovePatch {

    /** eliteWatcherKnight.REVIVE_MOVE / DEAD_MOVE */
    private static final byte REVIVE_MOVE = 3;
    private static final byte DEAD_MOVE = 4;

    @SpirePrefixPatch
    public static SpireReturn<Void> prefix(eliteWatcherKnight __instance) {
        if (__instance.halfDead) {
            __instance.setMove(REVIVE_MOVE, AbstractMonster.Intent.UNKNOWN);
            __instance.createIntent();
            return SpireReturn.Return(null);
        }
        ArrayList<Byte> history = __instance.moveHistory;
        if (history != null && !history.isEmpty() && history.get(history.size() - 1) == DEAD_MOVE) {
            history.remove(history.size() - 1);
        }
        return SpireReturn.Continue();
    }
}
