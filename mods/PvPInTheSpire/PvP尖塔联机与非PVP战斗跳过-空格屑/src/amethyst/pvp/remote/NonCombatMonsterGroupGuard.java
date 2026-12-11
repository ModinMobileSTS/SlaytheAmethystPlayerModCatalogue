package amethyst.pvp.remote;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.monsters.MonsterGroup;
import com.megacrit.cardcrawl.rooms.AbstractRoom;

/**
 * 让 {@code AbstractDungeon.getMonsters()} 在「没有怪物列表的房间」里返回空组，而不是 null。
 *
 * <p>这是 {@code ApplyPowerAction.<init>(ApplyPowerAction.java:102)} 空指针的**根因**：
 *
 * <pre>
 * if (AbstractDungeon.getMonsters().areMonstersBasicallyDead()) {   // ← 102 行
 *     this.duration = 0.0f;
 *     this.isDone = true;
 * }
 * </pre>
 *
 * <p>{@code getMonsters()} 就是 {@code getCurrRoom().monsters}，而火堆、商店、事件、宝箱、
 * 奖励、地图、切幕这些非战斗房间里它是 {@code null}，走到这一行必然空指针。
 *
 * <p>只要返回一个**空组**，{@code areMonstersBasicallyDead()} 为 true，动作直接
 * {@code isDone = true} 变成无害空转——这正是原版期望的语义（没有怪 = 没有目标）。
 *
 * <p>这里**不做任何 PvP 条件判断**：只把「没有怪时返回 null」换成「返回空组」，
 * 房间里有怪时原样放行，所以对单人流程和其它模组都是纯防御，不会改变正常行为。
 * 任何异常都退回原版实现。
 */
public final class NonCombatMonsterGroupGuard {

    private static final long LOG_INTERVAL_MS = 4000L;

    private static long lastLogTime = 0L;

    private NonCombatMonsterGroupGuard() {
    }

    /** 当前房间是否有可用的怪物列表；false 表示父模组那条 buff 应用路径必然空指针。 */
    static boolean battleRoomReady() {
        try {
            if (AbstractDungeon.currMapNode == null) {
                return false;
            }
            AbstractRoom room = AbstractDungeon.getCurrRoom();
            return room != null && room.monsters != null;
        } catch (Throwable t) {
            return false;
        }
    }

    @SpirePatch2(clz = AbstractDungeon.class, method = "getMonsters", paramtypez = {})
    public static class SafeGetMonsters {

        @SpirePrefixPatch
        public static SpireReturn<MonsterGroup> prefix() {
            try {
                if (battleRoomReady()) {
                    return SpireReturn.Continue();
                }
                logThrottled("[PvP-Diag] getMonsters() called without a monster list, "
                        + "returning an empty monster group instead of null");
                return SpireReturn.Return(emptyGroup());
            } catch (Throwable t) {
                return SpireReturn.Continue();
            }
        }
    }

    private static MonsterGroup emptyGroup() {
        // 每次都给新实例：万一有代码往里加东西，也不会污染下一次查询
        return new MonsterGroup(new AbstractMonster[0]);
    }

    private static void logThrottled(String message) {
        long now = System.currentTimeMillis();
        if (now - lastLogTime < LOG_INTERVAL_MS) {
            return;
        }
        lastLogTime = now;
        RemoteSupport.log(message);
    }
}
