package hextechdownfall;

import basemod.BaseMod;
import basemod.interfaces.PostUpdateSubscriber;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import hextechrunes.config.HextechConfig;
import hextechrunes.core.HextechTier;
import hextechrunes.ui.HextechSelectScreen;
import java.util.HashSet;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 在每一幕地图刚打开、还没选择第一个房间时补触发一次海克斯选择界面。
 *
 * 崩坠模式（Downfall Evil Mode）里：
 * - 起始事件是 HeartEvent 而不是 NeowEvent，原模组第 1 幕的触发条件永远不成立；
 * - 地图被上下翻转，第 2/3 幕起始时的地图状态与原版的起始房间判定不一致。
 *
 * 这里统一用“地图界面已打开 + firstRoomChosen == false”作为每一幕的起始信号，
 * 两种模式都成立，并配合 SelectionTracker 保证每幕只弹出一次。
 */
public class ActStartRuneTrigger implements PostUpdateSubscriber {

    private static final Logger logger = LogManager.getLogger(ActStartRuneTrigger.class.getName());

    private static final Set<Integer> HANDLED_ACTS = new HashSet<Integer>();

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
        HextechTier tier = rollTier(act);
        logger.info("[HextechDownfall] Triggering hextech selection at start of act {} (tier={}).", Integer.valueOf(act), tier);
        BaseMod.openCustomScreen(HextechSelectScreen.Enum.HEXTECH_SELECT, new Object[] { tier });
    }

    private static HextechTier rollTier(int act) {
        if (HextechConfig.useCustomWeights) {
            return rollByWeights(HextechConfig.silverWeight, HextechConfig.goldWeight, HextechConfig.prismaticWeight);
        }
        if (act == 1) {
            return rollByWeights(55, 35, 10);
        }
        if (act == 2) {
            return rollByWeights(20, 55, 25);
        }
        return rollByWeights(5, 35, 60);
    }

    private static HextechTier rollByWeights(int silver, int gold, int prismatic) {
        int total = silver + gold + prismatic;
        if (total <= 0) {
            silver = 1;
            gold = 1;
            prismatic = 1;
            total = 3;
        }
        float roll = AbstractDungeon.miscRng.random(0.0f, (float) total);
        if (silver > 0 && roll < (float) silver) {
            return HextechTier.SILVER;
        }
        if (gold > 0 && roll < (float) (silver + gold)) {
            return HextechTier.GOLD;
        }
        if (prismatic > 0) {
            return HextechTier.PRISMATIC;
        }
        return gold > 0 ? HextechTier.GOLD : HextechTier.SILVER;
    }
}
