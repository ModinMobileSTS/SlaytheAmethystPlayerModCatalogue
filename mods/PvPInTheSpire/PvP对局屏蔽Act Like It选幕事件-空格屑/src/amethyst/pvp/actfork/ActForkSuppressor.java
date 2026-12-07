package amethyst.pvp.actfork;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import pvp_in_the_spire.dungeon.FakeEnding;

/**
 * 在 PvP 对局内屏蔽 Act Like It 的「岔路」选幕事件（Get Forked）。
 *
 * <p>Act Like It 通过 {@code actlikeit.dungeons.CustomDungeon#isForkNecessary()} 一个方法决定
 * 是否插播选幕事件；该方法为 true 时，它会在换幕链路上把当前房间换成
 * {@code actlikeit.rooms.ForkEventRoom}（内部是 {@code actlikeit.events.GetForked}），并让
 * {@code ProceedButton#goToNextDungeon} 提前返回。PvP 模组每一幕都是同一个 {@code FakeEnding}，
 * 选幕没有任何意义；但事件房会顶掉当前房间、隐藏「继续」按钮并要求玩家做出选择，而联机中只有
 * 一侧玩家会看到这个事件，容易一边卡在事件房、一边已经进入下一幕。
 *
 * <p>所以这里只在 PvP 对局内把 {@code isForkNecessary()} 强制为 {@code false}，其余时间
 * 完全放行（{@link SpireReturn#Continue()}），不影响正常单人 + Act Like It 的选幕流程。
 * 该判定点同时覆盖三个入口：{@code ProceedButton} 换幕、心脏房（goToVictoryRoomOrTheDoor）、
 * 门后解锁（DoorUnlockScreen.exit），因为它们最终都调用同一个方法。
 *
 * <p>PvP 状态判定：{@code CardCrawlGame.dungeon instanceof FakeEnding}，并用 10 秒短时记忆兜住
 * 换幕瞬间 {@code CardCrawlGame.dungeon} 已被置空、而选幕判定还在进行的那一小段窗口。
 * 本类自带判定，不依赖主补丁，因此可以单独启用/禁用。
 */
public final class ActForkSuppressor {

    /** 换幕瞬间 dungeon 会短暂为 null，用短时记忆记住「刚才还在 PvP 里」。 */
    private static final long PVP_MEMORY_MS = 10000L;

    private static long lastPvpSeenMs = 0L;
    private static boolean warned = false;

    private ActForkSuppressor() {
    }

    /** 当前是否处于 PvP 对局（含换幕前后的短暂窗口）。 */
    public static boolean pvpActive() {
        if (CardCrawlGame.dungeon instanceof FakeEnding) {
            lastPvpSeenMs = System.currentTimeMillis();
            return true;
        }
        return System.currentTimeMillis() - lastPvpSeenMs < PVP_MEMORY_MS;
    }

    private static void log(String message) {
        System.out.println("[PvPActForkGuard] " + message);
    }

    /** 每帧刷新 PvP 记忆，保证换幕判定期间仍然算「在 PvP 里」。 */
    @SpirePatch2(clz = AbstractDungeon.class, method = "update", paramtypez = {})
    public static class PvpStateTicker {
        @SpirePostfixPatch
        public static void postfix() {
            if (CardCrawlGame.dungeon instanceof FakeEnding) {
                lastPvpSeenMs = System.currentTimeMillis();
            }
        }
    }

    /** Act Like It 唯一的选幕决策点；PvP 内返回 false 即可让岔路事件不再出现。 */
    @SpirePatch2(cls = "actlikeit.dungeons.CustomDungeon", method = "isForkNecessary", paramtypez = {},
            requiredModId = "actlikeit")
    public static class SkipForkEventInPvp {
        @SpirePrefixPatch
        public static SpireReturn<Boolean> prefix() {
            try {
                if (!pvpActive()) {
                    return SpireReturn.Continue();
                }
                if (!warned) {
                    warned = true;
                    log("Act Like It 的岔路选幕事件在 PvP 对局内已屏蔽（PvP 幕固定为同一个 FakeEnding）");
                }
                return SpireReturn.Return(Boolean.FALSE);
            } catch (Throwable t) {
                // 出任何意外都退回原版行为，绝不因为本补丁打断换幕
                return SpireReturn.Continue();
            }
        }
    }
}
