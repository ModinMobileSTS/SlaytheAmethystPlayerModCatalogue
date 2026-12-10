package amethyst.pvp.remote;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import pvp_in_the_spire.character.ControlMoster;

/**
 * 让「复活类遗物 / 道具」在 PvP 里也能救回一命。
 *
 * <p>父模组只会处理两种复活：蜥蜴尾巴（{@code SocketServer.tailNum}）和精灵药
 * （{@code ControlMoster.fairyPotionNum}）。别的模组（蕾忍、valencina 以及各种
 * 「死亡时复活」类遗物）父模组完全不知道，于是会走出下面这条死路：
 *
 * <ol>
 *   <li>我在本地被打死 → 复活遗物把我救回来，本地其实还活着；</li>
 *   <li>但伤害包早就发出去了，对方屏幕上「我」的血量归零 →
 *       {@link ControlMoster#makeItDie()}；</li>
 *   <li>因为对方的 {@code SocketServer.tailNum == 0}，它直接
 *       {@code prepareWin = true} + {@code onBossVictoryLogic()} —— 对方那边 PvP 结束；</li>
 *   <li>同时它发出 10019 秒杀包，并且 {@code disableCombatTrigger = true}、
 *       {@code oppositePlayerReady = false}，我这边的回合再也推不动，卡在结束回合。</li>
 * </ol>
 *
 * <p>修法不需要认识具体是哪个模组的复活道具：把「对面替身血量归零」这件事**先挂起 2 秒**，
 * 因为真正复活的那一方会在受伤结算完的同一帧里立刻补发一次绝对血量快照（10038，
 * 见 {@link BattleHealthSyncFix}）。只要宽限期内收到「对面血量 &gt; 0」的权威修正，
 * 就撤销这次判负，战斗照常继续；收不到才按父模组原逻辑判死，只是晚 2 秒。
 *
 * <p>副作用只有「真正的死亡，胜利结算晚 2 秒」，换来所有未知复活手段都能正常工作；
 * 对没有装本补丁的对手完全无影响（走的还是原来的包）。
 */
public final class OpponentDeathGraceGuard {

    /** 挂起窗口：足够一次网络往返，又不会让正常胜利结算卡太久。 */
    private static final long GRACE_MS = 2000L;

    /** 日志节流，避免连续多段致死伤害刷屏。 */
    private static final long LOG_INTERVAL_MS = 2000L;

    private static ControlMoster pendingDeath = null;
    private static long pendingDeadline = 0L;

    /** 宽限期到点后由我们自己重放一次父模组原逻辑，重放时要放行。 */
    private static boolean replaying = false;

    private static long lastLogTime = 0L;

    private OpponentDeathGraceGuard() {
    }

    /** 对方替身的血量归零时先挂起，不立刻判负。 */
    @SpirePatch2(clz = ControlMoster.class, method = "makeItDie", paramtypez = {})
    public static class DeferOpponentDeath {

        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(ControlMoster __instance) {
            try {
                if (replaying || __instance == null) {
                    return SpireReturn.Continue();
                }
                // 只在真正的 PvP 战斗里挂起，商店/火堆/单人流程一律走原逻辑
                if (!BattleHealthSyncFix.pvpBattleRunning()) {
                    return SpireReturn.Continue();
                }
                pendingDeath = __instance;
                pendingDeadline = System.currentTimeMillis() + GRACE_MS;
                // 别留在 0：0 血会被其它判定当成已经死了，先抬到 1，等权威修正覆盖它
                if (__instance.currentHealth <= 0) {
                    __instance.currentHealth = 1;
                    __instance.healthBarUpdatedEvent();
                }
                logThrottled("[PvP-Diag] opponent avatar hit 0 hp, holding the defeat for "
                        + GRACE_MS + "ms in case a revive relic saves them");
                return SpireReturn.Return();
            } catch (Throwable t) {
                RemoteSupport.log("deferring the opponent death failed: " + t);
                return SpireReturn.Continue();
            }
        }
    }

    /**
     * 收到对方替身的权威血量修正（10015 治疗 / 10017 复活 / 10038 快照）。
     *
     * <p>{@code health > 0} 说明对方其实没死（复活类遗物/道具生效了），撤销挂起的判负。
     */
    static void onHealthCorrection(int health) {
        try {
            if (pendingDeath == null || health <= 0) {
                return;
            }
            pendingDeath = null;
            pendingDeadline = 0L;
            RemoteSupport.log("[PvP-Diag] opponent survived the lethal hit with " + health
                    + " hp, cancelling the deferred defeat");
        } catch (Throwable ignored) {
            // 撤销失败不至于影响战斗
        }
    }

    /** 宽限期到点：没人来救，按父模组原逻辑判死。 */
    @SpirePatch2(clz = AbstractRoom.class, method = "update", paramtypez = {})
    public static class DeathGraceTicker {

        @SpirePostfixPatch
        public static void postfix() {
            try {
                if (pendingDeath == null) {
                    return;
                }
                if (!BattleHealthSyncFix.pvpBattleRunning()) {
                    // 已经离开战斗房间，挂起状态作废
                    pendingDeath = null;
                    pendingDeadline = 0L;
                    return;
                }
                if (System.currentTimeMillis() < pendingDeadline) {
                    return;
                }
                ControlMoster monster = pendingDeath;
                pendingDeath = null;
                pendingDeadline = 0L;
                RemoteSupport.log("[PvP-Diag] no revive correction arrived, resolving the opponent defeat");
                replaying = true;
                try {
                    monster.makeItDie();
                } finally {
                    replaying = false;
                }
            } catch (Throwable t) {
                replaying = false;
                RemoteSupport.log("resolving the deferred opponent death failed: " + t);
            }
        }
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
