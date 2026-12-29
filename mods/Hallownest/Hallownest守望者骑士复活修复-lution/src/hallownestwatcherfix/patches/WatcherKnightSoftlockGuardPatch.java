package hallownestwatcherfix.patches;

import Hallownest.monsters.CityofTearsEnemies.eliteWatcherKnight;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.rooms.AbstractRoom;

/**
 * 守望者骑士战斗的兜底：房间的 cannotLose 只有在某只骑士 Revive() 把 Revive_COUNTER
 * 减到 0 时才会被清掉。如果因为任何原因（例如「半死待复活」的链条断掉、被其它效果
 * 直接置成死亡等）场上已经没有「存活」或「半死待复活」的骑士，而 cannotLose 仍为 true，
 * 那么 AbstractMonster.updateDeathAnimation() 里的
 *   areMonstersDead() && !isBattleOver && !cannotLose -> endBattle()
 * 永远不会成立，战斗就卡死了（怪都死了却不结算）。
 *
 * 这里在 AbstractMonster.updateDeathAnimation() 之后检查：如果房间里存在守望者骑士，
 * 且它们全部已经是 isDead / isDying（再没有任何能复活的单位），就把 cannotLose 清掉，
 * 下一帧 updateDeathAnimation() 就能正常触发 endBattle()。
 * 正常战斗中只要还有一只骑士活着（或 halfDead 等复活）就直接返回，不会影响原流程。
 */
@SpirePatch2(clz = AbstractMonster.class, method = "updateDeathAnimation", paramtypez = {})
public class WatcherKnightSoftlockGuardPatch {

    @SpirePostfixPatch
    public static void postfix() {
        if (AbstractDungeon.currMapNode == null) {
            return;
        }
        AbstractRoom room = AbstractDungeon.getCurrRoom();
        if (room == null || room.phase != AbstractRoom.RoomPhase.COMBAT || room.isBattleOver) {
            return;
        }
        if (!room.cannotLose || room.monsters == null || room.monsters.monsters == null) {
            return;
        }
        boolean hasWatcherKnight = false;
        for (AbstractMonster m : room.monsters.monsters) {
            if (!(m instanceof eliteWatcherKnight)) {
                continue;
            }
            hasWatcherKnight = true;
            // 还有活着的、或者 halfDead 等待复活的骑士，说明战斗还能继续
            if (!m.isDead && !m.isDying) {
                return;
            }
        }
        if (hasWatcherKnight) {
            room.cannotLose = false;
        }
    }
}
