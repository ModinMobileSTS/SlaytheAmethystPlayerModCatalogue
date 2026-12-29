package hallownestwatcherfix.patches;

import Hallownest.monsters.CityofTearsEnemies.eliteWatcherKnight;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 守望者骑士（Hallownest 二章精英 eliteWatcherKnight）的「增员复活」状态机。
 *
 * 原实现：
 *   die() -> FakeDead()：把血设成 999、halfDead = true、nextMove = 4，并 setMove(4, NONE)；
 *   等到它的回合，takeTurn() 的 case 4 什么都不做，然后 RollMoveAction -> getMove()；
 *   getMove() 里用 `if (lastMove((byte)4)) setMove(3, UNKNOWN); return;` 把招式切回复活。
 *
 * 问题：
 *   1) 用「招式历史最后一条是不是 4」这种历史判断来切回复活招式，而不用 halfDead 状态。
 *      moveHistory 是每次 setMove 都会追加的全局列表，只要这中间有一次别的 setMove，
 *      或者这一轮没掷出 3，骑士就永远停在 nextMove = 4 的「空过」分支上，
 *      以半死状态（999 血、血条隐藏、不可被选中）一直待机，再也不会复活。
 *   2) setMove(3, UNKNOWN) 只写 this.move，nextMove 是 createIntent() 才会更新的；
 *      这个类只在 FakeDead() 里调用过 createIntent()，掷完招式后自己从不刷新意图。
 *      一旦引擎侧没有补上这次刷新，nextMove 就还是 4，同样卡死在半死状态。
 *   3) 只要还有骑士是半死，areMonstersDead() 就为 false，而房间的 cannotLose
 *      只有在某只骑士把 Revive_COUNTER 减到 0 的 Revive() 里才会被清掉，
 *      于是战斗永远无法结算（「增员复活不出现，但战斗也结束不了」）。
 *
 * 修复：直接用 halfDead 状态判断，并立刻调用 createIntent() 同步 nextMove，
 * 让「半死 -> 复活招式」这一步不再依赖任何历史记录或外部刷新时机。
 */
@SpirePatch2(clz = eliteWatcherKnight.class, method = "getMove", paramtypez = {int.class})
public class WatcherKnightReviveMovePatch {

    /** eliteWatcherKnight.REVIVE_MOVE */
    private static final byte REVIVE_MOVE = 3;

    @SpirePrefixPatch
    public static SpireReturn<Void> prefix(eliteWatcherKnight __instance) {
        if (__instance.halfDead) {
            __instance.setMove(REVIVE_MOVE, AbstractMonster.Intent.UNKNOWN);
            __instance.createIntent();
            return SpireReturn.Return(null);
        }
        return SpireReturn.Continue();
    }
}
