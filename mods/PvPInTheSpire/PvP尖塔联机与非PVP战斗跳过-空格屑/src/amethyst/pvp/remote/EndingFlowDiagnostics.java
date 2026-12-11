package amethyst.pvp.remote;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.cutscenes.Cutscene;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.rooms.TrueVictoryRoom;
import java.lang.reflect.Field;
import pvp_in_the_spire.GlobalManager;
import pvp_in_the_spire.dungeon.FakeEnding;
import pvp_in_the_spire.patches.ActionNetworkPatches;
import pvp_in_the_spire.screens.PVPVictory;

/**
 * 胜利结算（结束页面）诊断 + 卡住时把战斗房间收尾。
 *
 * <p>父模组的胜利流程是：{@code ControlMoster.makeItDie()} 把
 * {@code GlobalManager.prepareWin} 置 true，之后 {@code MapPatch$CheckWin} 每帧调用
 * {@link PVPVictory#enterVictory()}，把 {@code AbstractDungeon.nextRoom} 指向一个
 * {@link TrueVictoryRoom}（原版胜利过场）。
 *
 * <p>屏幕一直停在战斗画面上不动，只有两种可能：
 *
 * <ol>
 *   <li>房间没结束（{@code phase} 还是 {@code COMBAT}），父模组的翻页动作
 *       （{@code PauseAction} / {@code MultiPauseAction}）在等对方的下一个包，
 *       于是 {@code nextRoom} 永远没被消费；</li>
 *   <li>过场已经进来了，但过场本身不推进。</li>
 * </ol>
 *
 * <p>{@link UnstickVictoryTransition} 针对第一种情况：胜利之后如果房间还卡在战斗状态、
 * 而且场上怪物都已经倒下，就把房间收尾（{@code phase = END}）并清掉父模组的等待动作，
 * 让 {@code nextRoom} 能被正常消费、过场能开始。第二种情况只记录状态，不做干预。
 *
 * <p>状态日志每秒最多一条，写进 {@code pvp-diag.log}，形如：
 * <pre>
 * [PvP-Diag] victory state: room=MonsterRoom phase=COMBAT screen=NONE isScreenUp=false
 *            nextRoom=set actions=3 head=PauseAction prepareWin=true combatDisabled=false monstersDead=true
 * </pre>
 */
public final class EndingFlowDiagnostics {

    private static final long LOG_INTERVAL_MS = 1000L;

    private static long lastStateLog = 0L;
    private static long lastVictoryLog = 0L;
    private static long lastDungeonLog = 0L;
    private static long lastUnstickLog = 0L;
    private static long lastCutsceneLog = 0L;

    /** {@link PVPVictory#enterVictory()} 本场是否已经真正生效过一次。 */
    private static boolean victoryEntered = false;

    private static Field cutsceneIsDone = null;
    private static Field cutsceneSwitchTimer = null;
    private static boolean cutsceneFieldsResolved = false;

    private EndingFlowDiagnostics() {
    }

    /** 记录每一次「加载下一幕」的 key，尤其是 {@code TheEnding} / {@code Exordium}。 */
    @SpirePatch2(clz = CardCrawlGame.class, method = "getDungeon",
            paramtypez = {String.class, AbstractPlayer.class})
    public static class DungeonKeyLog {
        @SpirePrefixPatch
        public static void prefix(String key, AbstractPlayer p) {
            long now = System.currentTimeMillis();
            if (now - lastDungeonLog < LOG_INTERVAL_MS) {
                return;
            }
            lastDungeonLog = now;
            RemoteSupport.log("[PvP-Diag] getDungeon('" + key + "') dungeon=" + dungeonName()
                    + " next=" + CardCrawlGame.nextDungeon
                    + " prepareWin=" + GlobalManager.prepareWin);
        }
    }

    /**
     * 胜利过场只启动一次。
     *
     * <p>父模组的 {@code MapPatch$CheckWin} 是每帧执行的：只要 {@code prepareWin} 为真就会一直
     * 调 {@code enterVictory()}，而它会每帧重新写 {@code AbstractDungeon.nextRoom} 并
     * {@code closeCurrentScreen()}。转场于是被反复重置，画面就永远停在结束页不动。
     *
     * <p>这里把「已经启动过」记下来：一旦 {@code nextRoom} 已就位或已经进入
     * {@link TrueVictoryRoom}，后续调用直接跳过；{@code prepareWin} 变回 false（新的一局）
     * 时自动重置。万一第一次启动丢了，条件不成立，仍然允许重新触发。
     */
    @SpirePatch2(clz = PVPVictory.class, method = "enterVictory", paramtypez = {})
    public static class UnstickVictoryTransition {

        @SpirePrefixPatch
        public static SpireReturn<Void> prefix() {
            try {
                if (!GlobalManager.prepareWin) {
                    victoryEntered = false;
                    return SpireReturn.Continue();
                }
                AbstractRoom room = AbstractDungeon.currMapNode == null
                        ? null
                        : AbstractDungeon.getCurrRoom();
                boolean alreadySettled = AbstractDungeon.nextRoom != null
                        || room instanceof TrueVictoryRoom;
                if (victoryEntered && alreadySettled) {
                    // 已经在转场 / 已经在过场里，不要再反复重置 nextRoom 和当前界面
                    return SpireReturn.Return();
                }
                victoryEntered = true;
                long now = System.currentTimeMillis();
                if (now - lastVictoryLog >= LOG_INTERVAL_MS) {
                    lastVictoryLog = now;
                    RemoteSupport.log("[PvP-Diag] PVPVictory.enterVictory() starts the ending, room="
                            + roomName() + " phase=" + roomPhase());
                }
                if (room == null || room.phase != AbstractRoom.RoomPhase.COMBAT) {
                    return SpireReturn.Continue();
                }
                if (room.monsters == null || !room.monsters.areMonstersBasicallyDead()) {
                    return SpireReturn.Continue();
                }
                room.phase = AbstractRoom.RoomPhase.COMPLETE;
                dropParentWaitActions();
                if (now - lastUnstickLog >= LOG_INTERVAL_MS) {
                    lastUnstickLog = now;
                    RemoteSupport.log("[PvP-Diag] victory transition unstick: combat room was still "
                            + "running after the win, its phase was set to COMPLETE");
                }
                return SpireReturn.Continue();
            } catch (Throwable t) {
                RemoteSupport.log("unsticking the victory transition failed: " + t);
                return SpireReturn.Continue();
            }
        }
    }

    /** 胜利过场本身的进度：每秒一条，能区分「过场在跑但慢」和「过场完全不动」。 */
    @SpirePatch2(clz = Cutscene.class, method = "update", paramtypez = {})
    public static class CutsceneProgressLog {
        @SpirePostfixPatch
        public static void postfix(Cutscene __instance) {
            try {
                long now = System.currentTimeMillis();
                if (now - lastCutsceneLog < LOG_INTERVAL_MS) {
                    return;
                }
                lastCutsceneLog = now;
                resolveCutsceneFields();
                RemoteSupport.log("[PvP-Diag] cutscene: isDone=" + readField(cutsceneIsDone, __instance)
                        + " switchTimer=" + readField(cutsceneSwitchTimer, __instance));
            } catch (Throwable ignored) {
                // 诊断不抛错
            }
        }
    }

    /** 每秒最多一条状态日志，用来判断到底卡在战斗房间还是卡在过场里。 */
    @SpirePatch2(clz = AbstractDungeon.class, method = "update", paramtypez = {})
    public static class VictoryStateTicker {
        @SpirePostfixPatch
        public static void postfix() {
            try {
                boolean pvp = CardCrawlGame.dungeon instanceof FakeEnding;
                AbstractRoom currentRoom = AbstractDungeon.currMapNode == null
                        ? null
                        : AbstractDungeon.getCurrRoom();
                if (!pvp && !(currentRoom instanceof TrueVictoryRoom)) {
                    return;
                }
                AbstractRoom room = currentRoom;
                boolean suspect = AbstractDungeon.nextRoom != null
                        || room instanceof TrueVictoryRoom
                        || (room != null && room.phase == AbstractRoom.RoomPhase.COMBAT
                        && room.monsters != null && room.monsters.areMonstersBasicallyDead());
                if (!suspect) {
                    return;
                }
                long now = System.currentTimeMillis();
                if (now - lastStateLog < LOG_INTERVAL_MS) {
                    return;
                }
                lastStateLog = now;
                RemoteSupport.log("[PvP-Diag] victory state: room=" + roomName()
                        + " phase=" + roomPhase()
                        + " screen=" + AbstractDungeon.screen
                        + " isScreenUp=" + AbstractDungeon.isScreenUp
                        + " nextRoom=" + (AbstractDungeon.nextRoom == null ? "null" : "set")
                        + " actions=" + actionCount()
                        + " head=" + actionHead()
                        + " prepareWin=" + GlobalManager.prepareWin
                        + " combatDisabled=" + ActionNetworkPatches.disableCombatTrigger
                        + " monstersDead=" + monstersBasicallyDead());
            } catch (Throwable ignored) {
                // 诊断本身绝不抛错
            }
        }
    }

    // ------------------------------------------------------------------ helpers

    private static void resolveCutsceneFields() {
        if (cutsceneFieldsResolved) {
            return;
        }
        cutsceneFieldsResolved = true;
        try {
            Field done = Cutscene.class.getDeclaredField("isDone");
            done.setAccessible(true);
            cutsceneIsDone = done;
        } catch (Throwable ignored) {
            cutsceneIsDone = null;
        }
        try {
            Field timer = Cutscene.class.getDeclaredField("switchTimer");
            timer.setAccessible(true);
            cutsceneSwitchTimer = timer;
        } catch (Throwable ignored) {
            cutsceneSwitchTimer = null;
        }
    }

    private static String readField(Field field, Object target) {
        if (field == null || target == null) {
            return "?";
        }
        try {
            return String.valueOf(field.get(target));
        } catch (Throwable t) {
            return "?";
        }
    }

    private static void dropParentWaitActions() {
        try {
            if (AbstractDungeon.actionManager == null
                    || AbstractDungeon.actionManager.actions == null) {
                return;
            }
            // 只清父模组那两个「等对面回包」的翻页动作，别动卡牌结算
            for (int i = AbstractDungeon.actionManager.actions.size() - 1; i >= 0; --i) {
                AbstractGameAction action = AbstractDungeon.actionManager.actions.get(i);
                if (action == null) {
                    continue;
                }
                String name = action.getClass().getName();
                if (name.endsWith("PauseAction") || name.endsWith("MultiPauseAction")) {
                    AbstractDungeon.actionManager.actions.remove(i);
                }
            }
        } catch (Throwable ignored) {
            // 清不掉就算了，至少 phase 已经改了
        }
    }

    private static String dungeonName() {
        try {
            return CardCrawlGame.dungeon == null
                    ? "null"
                    : CardCrawlGame.dungeon.getClass().getSimpleName();
        } catch (Throwable t) {
            return "?";
        }
    }

    private static String roomName() {
        try {
            AbstractRoom room = AbstractDungeon.currMapNode == null
                    ? null
                    : AbstractDungeon.getCurrRoom();
            return room == null ? "null" : room.getClass().getSimpleName();
        } catch (Throwable t) {
            return "?";
        }
    }

    private static String roomPhase() {
        try {
            AbstractRoom room = AbstractDungeon.currMapNode == null
                    ? null
                    : AbstractDungeon.getCurrRoom();
            return room == null || room.phase == null ? "?" : room.phase.name();
        } catch (Throwable t) {
            return "?";
        }
    }

    private static int actionCount() {
        try {
            return AbstractDungeon.actionManager == null
                    || AbstractDungeon.actionManager.actions == null
                    ? -1
                    : AbstractDungeon.actionManager.actions.size();
        } catch (Throwable t) {
            return -1;
        }
    }

    private static String actionHead() {
        try {
            if (AbstractDungeon.actionManager == null
                    || AbstractDungeon.actionManager.actions == null
                    || AbstractDungeon.actionManager.actions.isEmpty()) {
                return "-";
            }
            AbstractGameAction action = AbstractDungeon.actionManager.actions.get(0);
            return action == null ? "null" : action.getClass().getSimpleName();
        } catch (Throwable t) {
            return "?";
        }
    }

    private static String monstersBasicallyDead() {
        try {
            AbstractRoom room = AbstractDungeon.currMapNode == null
                    ? null
                    : AbstractDungeon.getCurrRoom();
            if (room == null || room.monsters == null) {
                return "n/a";
            }
            return String.valueOf(room.monsters.areMonstersBasicallyDead());
        } catch (Throwable t) {
            return "?";
        }
    }
}
