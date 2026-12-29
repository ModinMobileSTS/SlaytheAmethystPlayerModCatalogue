package hallownestwatcherfix.patches;

import Hallownest.monsters.CityofTearsEnemies.eliteWatcherKnight;
import basemod.ReflectionHacks;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.rooms.AbstractRoom;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * 守望者骑士战斗的兜底看门狗（每帧随 AbstractMonster.updateDeathAnimation 跑一次）。
 *
 * 1) 半死看门狗：骑士 FakeDead 之后如果整整过了一个玩家回合还是 halfDead
 *    （正常流程它的下一个回合就会复活，说明这次它根本没轮到出手），
 *    直接反射调用它自己的 Revive() 强制复活，避免“多回合不复活、又打不完”。
 * 2) cannotLose 兜底：房间的 cannotLose 只在某只骑士 Revive() 把 Revive_COUNTER 减到 0 时
 *    才会被清掉。如果场上已经没有存活或半死待复活的骑士、cannotLose 却仍是 true，
 *    AbstractMonster.updateDeathAnimation() 里的
 *      areMonstersDead() && !isBattleOver && !cannotLose -> endBattle()
 *    永远不会成立，战斗就结算不了。这里把它清掉。
 */
@SpirePatch2(clz = AbstractMonster.class, method = "updateDeathAnimation", paramtypez = {})
public class WatcherKnightStateGuardPatch {

    /** 每只骑士第一次被看到处于 halfDead 时的回合数（GameActionManager.turn） */
    private static final Map<AbstractMonster, Integer> HALF_DEAD_SINCE = new IdentityHashMap<>();

    @SpirePostfixPatch
    public static void postfix() {
        if (AbstractDungeon.currMapNode == null) {
            return;
        }
        AbstractRoom room = AbstractDungeon.getCurrRoom();
        if (room == null || room.phase != AbstractRoom.RoomPhase.COMBAT || room.isBattleOver) {
            return;
        }
        if (room.monsters == null || room.monsters.monsters == null) {
            return;
        }

        boolean hasKnight = false;
        boolean anyKnightStillInPlay = false;
        int turn = GameActionManager.turn;

        for (AbstractMonster m : room.monsters.monsters) {
            if (!(m instanceof eliteWatcherKnight)) {
                continue;
            }
            hasKnight = true;

            if (!m.isDead && !m.isDying) {
                anyKnightStillInPlay = true;
            }

            if (m.isDead || m.isDying) {
                HALF_DEAD_SINCE.remove(m);
                continue;
            }

            if (m.halfDead) {
                Integer since = HALF_DEAD_SINCE.get(m);
                if (since == null) {
                    HALF_DEAD_SINCE.put(m, turn);
                    Diag.log("observe halfDead: turn=" + turn + " nextMove=" + m.nextMove
                            + " intent=" + m.intent
                            + " Revive_COUNTER=" + ReflectionHacks.getPrivate(m, eliteWatcherKnight.class, "Revive_COUNTER")
                            + " cannotLose=" + room.cannotLose);
                } else if (turn > since) {
                    Diag.log("halfDead a whole turn without revive -> force Revive(): turn=" + turn
                            + " since=" + since + " nextMove=" + m.nextMove + " intent=" + m.intent);
                    forceRevive((eliteWatcherKnight) m);
                    HALF_DEAD_SINCE.remove(m);
                }
            } else {
                HALF_DEAD_SINCE.remove(m);
            }
        }

        if (!hasKnight) {
            if (!HALF_DEAD_SINCE.isEmpty()) {
                HALF_DEAD_SINCE.clear();
            }
            return;
        }

        if (!anyKnightStillInPlay && room.cannotLose) {
            room.cannotLose = false;
            Diag.log("all watcher knights dead but cannotLose still true -> clear cannotLose (turn=" + turn + ")");
        }
    }

    private static void forceRevive(eliteWatcherKnight knight) {
        try {
            ReflectionHacks.setPrivate(knight, eliteWatcherKnight.class, "isDie", Boolean.FALSE);
            ReflectionHacks.privateMethod(eliteWatcherKnight.class, "Revive", new Class<?>[0])
                    .invoke(knight, new Object[0]);
            knight.resetAnimation();
        } catch (Throwable t) {
            Diag.log("forceRevive failed: " + t);
        }
    }
}
