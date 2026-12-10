package amethyst.pvp.remote;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.monsters.MonsterGroup;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import pvp_in_the_spire.AutomaticSocketServer;
import pvp_in_the_spire.dungeon.FakeEnding;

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
 * 父模组在战斗外用 10003 / 10030 包补 buff、或者战斗结束瞬间还有 buff 包在路上时，
 * 就不会再把游戏打崩。
 *
 * <p>只在 PvP 会话里生效（{@link FakeEnding} 或已连接的对局），单人流程完全不受影响，
 * 别人的原版行为也不会改变。任何异常都退回原版实现。
 */
public final class NonCombatMonsterGroupGuard {

    private static final long LOG_INTERVAL_MS = 4000L;

    private static long lastLogTime = 0L;

    private NonCombatMonsterGroupGuard() {
    }

    @SpirePatch2(clz = AbstractDungeon.class, method = "getMonsters", paramtypez = {})
    public static class SafeGetMonsters {

        @SpirePrefixPatch
        public static SpireReturn<MonsterGroup> prefix() {
            try {
                if (!pvpSessionActive()) {
                    return SpireReturn.Continue();
                }
                if (AbstractDungeon.currMapNode == null) {
                    // 切幕瞬间连地图节点都没有，父模组的包还在路上
                    return SpireReturn.Return(emptyGroup());
                }
                AbstractRoom room = AbstractDungeon.getCurrRoom();
                if (room != null && room.monsters != null) {
                    return SpireReturn.Continue();
                }
                logThrottled("[PvP-Diag] getMonsters() called outside a battle room, "
                        + "returning an empty monster group instead of null");
                return SpireReturn.Return(emptyGroup());
            } catch (Throwable t) {
                return SpireReturn.Continue();
            }
        }
    }

    private static boolean pvpSessionActive() {
        if (CardCrawlGame.dungeon instanceof FakeEnding) {
            return true;
        }
        return AutomaticSocketServer.globalServer != null;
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
