package hextechdownfall;

import basemod.BaseMod;
import basemod.ReflectionHacks;
import basemod.interfaces.PostUpdateSubscriber;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import hextechrunes.core.HextechTier;
import hextechrunes.patches.TriggerHextechPatch;
import hextechrunes.ui.HextechSelectScreen;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 在每一幕地图刚打开、还没选择第一个房间时补触发一次海克斯选择。
 *
 * 崩坠模式（Downfall Evil Mode）里起始事件是 HeartEvent 而不是 NeowEvent，原模组第 1 幕的
 * 触发条件永远不成立；第 2/3 幕的起始房间判定在翻转地图后也不可靠。这里统一用
 * “地图界面已打开 + firstRoomChosen == false” 作为每一幕的起始信号。
 *
 * 触发时直接调用本体自己的发放入口 openHextechForAct(act)，因此会自动沿用本体的
 * 每幕我方/敌方海克斯数量、连续多选与敌方海克斯预抽逻辑；只有在该方法不可用时
 * 才退回“单次抽取 + 打开界面”的做法。
 */
public class ActStartRuneTrigger implements PostUpdateSubscriber {

    private static final Logger logger = LogManager.getLogger(ActStartRuneTrigger.class.getName());

    private static final Set<Integer> HANDLED_ACTS = new HashSet<Integer>();

    private static Method parentOpenMethod = null;
    private static boolean parentOpenLookupDone = false;

    public static void reset() {
        HANDLED_ACTS.clear();
    }

    /**
     * 当前幕次（1~3）。不在可处理的幕次时返回 -1。
     */
    public static int currentActNumber() {
        if (!CardCrawlGame.isInARun() || AbstractDungeon.player == null) {
            return -1;
        }
        String dungeonId = AbstractDungeon.id;
        if (dungeonId == null || "TheEnding".equals(dungeonId)) {
            return -1;
        }
        int act = AbstractDungeon.actNum;
        if (act < 1 || act > 3) {
            if ("Exordium".equals(dungeonId)) {
                act = 1;
            } else if ("TheCity".equals(dungeonId)) {
                act = 2;
            } else if ("TheBeyond".equals(dungeonId)) {
                act = 3;
            }
        }
        if (act < 1 || act > 3) {
            return -1;
        }
        return act;
    }

    @Override
    public void receivePostUpdate() {
        if (!CardCrawlGame.isInARun() || AbstractDungeon.player == null || AbstractDungeon.currMapNode == null) {
            return;
        }
        int act = currentActNumber();
        if (act < 1 || HANDLED_ACTS.contains(Integer.valueOf(act))) {
            return;
        }
        if (AbstractDungeon.screen != AbstractDungeon.CurrentScreen.MAP) {
            return;
        }
        if (AbstractDungeon.firstRoomChosen) {
            return;
        }
        if (AbstractDungeon.isFadingIn || AbstractDungeon.isFadingOut) {
            return;
        }
        if (CardCrawlGame.dungeonTransitionScreen != null && !CardCrawlGame.dungeonTransitionScreen.isComplete) {
            return;
        }
        HANDLED_ACTS.add(Integer.valueOf(act));
        if (SelectionTracker.wasShown(act)) {
            logger.info("[HextechDownfall] Act {} already offered a hextech choice, skipping extra trigger.", Integer.valueOf(act));
            return;
        }
        logger.info("[HextechDownfall] Triggering hextech choice at start of act {} (downfall/evil-mode fallback).", Integer.valueOf(act));
        markParentActHandled(act);
        if (openViaParent(act)) {
            return;
        }
        HextechTier tier = TriggerHextechPatch.rollTierForAct(act);
        BaseMod.openCustomScreen(HextechSelectScreen.Enum.HEXTECH_SELECT, new Object[] { tier });
    }

    /**
     * 让本体自己的按幕判定不要再补一次，避免把本体的多选队列冲掉。
     * 本体内部字段改名/改类型时只记录日志，不影响主要功能。
     */
    private static void markParentActHandled(int act) {
        try {
            Set<Integer> triggeredActs = ReflectionHacks.getPrivateStatic(TriggerHextechPatch.class, "triggeredActs");
            if (triggeredActs != null) {
                triggeredActs.add(Integer.valueOf(act));
            }
        } catch (Throwable t) {
            logger.warn("[HextechDownfall] Could not mark parent trigger state: {}", t.toString());
        }
    }

    private static boolean openViaParent(int act) {
        if (!parentOpenLookupDone) {
            parentOpenLookupDone = true;
            parentOpenMethod = findParentOpenMethod();
            if (parentOpenMethod == null) {
                logger.warn("[HextechDownfall] Parent per-act opener not found, using single-pick fallback.");
            } else {
                logger.info("[HextechDownfall] Using parent opener {}(int) for per-act triggering.", parentOpenMethod.getName());
            }
        }
        if (parentOpenMethod == null) {
            return false;
        }
        try {
            parentOpenMethod.invoke(null, Integer.valueOf(act));
            return true;
        } catch (Throwable t) {
            logger.warn("[HextechDownfall] Parent opener failed, using single-pick fallback: {}", t.toString());
            return false;
        }
    }

    /**
     * 先按精确签名查找，再退化为“名字里带 open、参数只有一个 int、返回 void 的静态方法”，
     * 这样本体重命名或调整可见性时也不至于完全失效。
     */
    private static Method findParentOpenMethod() {
        try {
            Method exact = TriggerHextechPatch.class.getDeclaredMethod("openHextechForAct", int.class);
            exact.setAccessible(true);
            return exact;
        } catch (Throwable ignored) {
            // 继续尝试宽松查找
        }
        for (Method candidate : TriggerHextechPatch.class.getDeclaredMethods()) {
            Class<?>[] params = candidate.getParameterTypes();
            if (params.length == 1 && params[0] == int.class
                    && candidate.getReturnType() == Void.TYPE
                    && candidate.getName().toLowerCase().contains("open")) {
                try {
                    candidate.setAccessible(true);
                    return candidate;
                } catch (Throwable ignored) {
                    // 换下一个候选
                }
            }
        }
        return null;
    }
}
