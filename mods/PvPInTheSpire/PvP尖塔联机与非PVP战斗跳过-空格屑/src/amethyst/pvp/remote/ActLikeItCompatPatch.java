package amethyst.pvp.remote;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.ui.buttons.ProceedButton;
import java.util.ArrayList;
import pvp_in_the_spire.AutomaticSocketServer;
import pvp_in_the_spire.dungeon.FakeEnding;

/**
 * 让 PvP 对局始终留在 PvP 幕里，不被别的 mod（Act Like It、蛊真人等）送去原版第四幕。
 *
 * <p>每场 PvP 的每一幕都是一个新建的 {@link FakeEnding}，所以离开一幕时只要保持「再来一幕
 * PvP」这件事就够了。可问题是：只要装了任何会改写幕序列的 mod，它们就会在第三幕结束后把
 * {@code CardCrawlGame.nextDungeon} 写成 {@code "TheEnding"}——原版第四幕，第一个房间就是
 * 心脏房。
 *
 * <ul>
 *   <li>Act Like It：自己的幕列表用完了就写 {@code TheEnding}，而且是从事件按钮里写的；</li>
 *   <li>蛊真人：龙宫 boss 走原版第四幕的流程（{@code LongGongBossPatch} 会用到
 *       {@code TheEnding}），所以它会让「三层之后进第四幕」这条原版路径变得可用。</li>
 * </ul>
 *
 * <p>原来只在「最近 10 秒内见过 PvP 幕」时改写。装了上百个 mod 的机器上，切幕要卸载战斗
 * 场景、加载下一幕，很容易超过 10 秒（这期间 {@code CardCrawlGame.dungeon} 是 null），
 * 窗口一过期，{@code TheEnding} 就被放行 → 房主进了心脏房。
 *
 * <p>现在判定条件改成三条（任意一条成立就算 PvP 上下文）：
 * <ol>
 *   <li>当前场景就是 {@link FakeEnding}；</li>
 *   <li>联机会话还开着（{@code AutomaticSocketServer.globalServer != null}）——整场比赛都算；</li>
 *   <li>最近 60 秒内见过 PvP 幕（兜住慢速切幕期间 dungeon 为 null 的窗口）。</li>
 * </ol>
 * 同时：一旦建好了一个**非 PvP** 场景且没有联机会话，就立刻忘掉 PvP 记忆——
 * 上一场比赛结束后新开的单人局不会被劫持。
 *
 * <p>改写点仍然是三处（事件按钮当帧写入、proceed 按钮、{@code CardCrawlGame.getDungeon}
 * 这个最后关口），并且只碰 {@code TheCity / TheBeyond / TheEnding} 这三个原版 key。
 */
public final class ActLikeItCompatPatch {

    /** The dungeon key and id the parent mod uses for every PvP act. */
    private static final String PVP_DUNGEON_KEY = "Exordium";

    /** Vanilla act keys that must never be loaded in the middle of a PvP run. */
    private static final String[] VANILLA_ACT_KEYS = {"TheCity", "TheBeyond", "TheEnding"};

    /**
     * How long a PvP run is still recognised after the last PvP act was seen.
     *
     * <p>切幕要把战斗场景卸掉再加载下一幕，装了上百个 mod 时经常超过十秒，
     * 所以窗口放宽到 60 秒；真正保证正确性的是「联机会话还开着」这条判定。
     */
    private static final long PVP_MEMORY_MS = 60000L;

    private static final long LOG_INTERVAL_MS = 5000L;

    private static volatile long lastPvpSeenMs = 0L;

    private static long lastLogTime = 0L;

    private ActLikeItCompatPatch() {
    }

    static void markPvpTransition() {
        lastPvpSeenMs = System.currentTimeMillis();
    }

    /** True while a PvP match is running, including the moment the next PvP act is created. */
    static boolean isPvpActive() {
        return pvpActive();
    }

    /** True while a PvP act is current, or while its replacement is being created. */
    private static boolean pvpActive() {
        try {
            long now = System.currentTimeMillis();
            if (CardCrawlGame.dungeon instanceof FakeEnding) {
                lastPvpSeenMs = now;
                return true;
            }
            if (lastPvpSeenMs > 0L && sessionConnected()) {
                // 联机会话还在：整场比赛都算 PvP 上下文，不再依赖时间窗口
                lastPvpSeenMs = now;
                return true;
            }
            if (CardCrawlGame.dungeon != null) {
                // 已经建好一个非 PvP 的正式场景，又没有联机会话：这是新开的一局，忘掉上一场
                lastPvpSeenMs = 0L;
                return false;
            }
            long seen = lastPvpSeenMs;
            return seen > 0L && now - seen <= PVP_MEMORY_MS;
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean sessionConnected() {
        try {
            return AutomaticSocketServer.globalServer != null;
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean isVanillaActKey(String key) {
        if (key == null) {
            return false;
        }
        for (String vanilla : VANILLA_ACT_KEYS) {
            if (vanilla.equals(key)) {
                return true;
            }
        }
        return false;
    }

    private static void guardNextDungeonKey() {
        try {
            boolean current = CardCrawlGame.dungeon instanceof FakeEnding;
            if (current) {
                lastPvpSeenMs = System.currentTimeMillis();
            }
            if (!current && !pvpActive()) {
                return;
            }
            String next = CardCrawlGame.nextDungeon;
            if (!isVanillaActKey(next)) {
                return;
            }
            CardCrawlGame.nextDungeon = PVP_DUNGEON_KEY;
            markPvpTransition();
            RemoteSupport.log("the vanilla act '" + next
                    + "' was replaced by the PvP act while the match is running");
        } catch (Throwable t) {
            RemoteSupport.log("guarding the PvP act failed: " + t);
        }
    }

    /** Runs before the frame body, so keys written by an event button cannot slip through. */
    @SpirePatch2(clz = AbstractDungeon.class, method = "update", paramtypez = {})
    public static class PvpActGuardPrefix {
        @SpirePrefixPatch
        public static void prefix() {
            guardNextDungeonKey();
        }
    }

    /** Runs after the frame body, so keys written during the frame are caught at once. */
    @SpirePatch2(clz = AbstractDungeon.class, method = "update", paramtypez = {})
    public static class PvpActGuardPostfix {
        @SpirePostfixPatch
        public static void postfix() {
            guardNextDungeonKey();
        }
    }

    /** Restores the PvP dungeon key after any other mod rewrote it while leaving the act. */
    @SpirePatch2(clz = ProceedButton.class, method = "goToNextDungeon",
            paramtypez = {AbstractRoom.class})
    public static class KeepPvpActTransition {
        @SpirePostfixPatch
        public static void postfix(AbstractRoom room) {
            try {
                if (!(CardCrawlGame.dungeon instanceof FakeEnding)) {
                    return;
                }
                markPvpTransition();
                String previous = CardCrawlGame.nextDungeon;
                if (!isVanillaActKey(previous)) {
                    return;
                }
                CardCrawlGame.nextDungeon = PVP_DUNGEON_KEY;
                RemoteSupport.log("kept the PvP act transition: next dungeon '" + previous
                        + "' was replaced by '" + PVP_DUNGEON_KEY + "'");
            } catch (Throwable t) {
                RemoteSupport.log("keeping the PvP act transition failed: " + t);
            }
        }
    }

    /**
     * Last resort: a vanilla act key that reaches {@code CardCrawlGame.getDungeon} during a PvP run
     * becomes a fresh PvP act, no matter which code path wrote it. Other keys are never touched.
     */
    @SpirePatch2(clz = CardCrawlGame.class, method = "getDungeon",
            paramtypez = {String.class, AbstractPlayer.class})
    public static class KeepPvpDungeon {
        @SpirePrefixPatch
        public static SpireReturn<AbstractDungeon> prefix(String key, AbstractPlayer p) {
            try {
                AbstractPlayer target = p != null ? p : AbstractDungeon.player;
                if (!isVanillaActKey(key)) {
                    return SpireReturn.Continue();
                }
                if (!pvpActive()) {
                    logThrottled("[PvP-Diag] vanilla act '" + key + "' reached getDungeon but the "
                            + "PvP context is gone (dungeon=" + dungeonName()
                            + ", socket=" + sessionConnected() + "), letting it load");
                    return SpireReturn.Continue();
                }
                if (target == null) {
                    return SpireReturn.Continue();
                }
                RemoteSupport.log("blocked the vanilla act '" + key
                        + "', the PvP run continues with the PvP dungeon");
                return SpireReturn.Return(new FakeEnding(target, new ArrayList<String>()));
            } catch (Throwable t) {
                RemoteSupport.log("blocking a vanilla act failed: " + t);
                return SpireReturn.Continue();
            }
        }
    }

    private static String dungeonName() {
        try {
            AbstractDungeon dungeon = CardCrawlGame.dungeon;
            return dungeon == null ? "null" : dungeon.getClass().getSimpleName();
        } catch (Throwable t) {
            return "?";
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
