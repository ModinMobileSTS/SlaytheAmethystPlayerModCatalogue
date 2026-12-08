package hextechdownfall.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import hextechdownfall.ActStartRuneTrigger;
import hextechdownfall.SelectionTracker;
import hextechrunes.core.HextechTier;
import hextechrunes.ui.HextechSelectScreen;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 每一幕只允许发放一次海克斯选择界面。
 *
 * 本体的按幕触发与本补丁的补触发可能在同一幕都调用 HextechSelectScreen.open；
 * 同时 SL（存档/读档）后本体静态状态会重置，也会让同一幕再弹一次。这里用写入存档的
 * SelectionTracker 做互斥：真正弹出过界面才会记录，读档后依然有效。
 */
@SpirePatch2(clz = HextechSelectScreen.class, method = "open", paramtypez = { HextechTier.class })
public class OncePerActScreenPatch {

    private static final Logger logger = LogManager.getLogger(OncePerActScreenPatch.class.getName());

    @SpirePrefixPatch
    public static SpireReturn<Void> prefix(HextechSelectScreen __instance, HextechTier tier) {
        int act = ActStartRuneTrigger.currentActNumber();
        if (act < 1) {
            return SpireReturn.Continue();
        }
        if (SelectionTracker.wasShown(act)) {
            logger.info("[HextechDownfall] Act {} already granted a hextech choice, ignoring duplicate open (tier={}).", Integer.valueOf(act), tier);
            return SpireReturn.Return();
        }
        return SpireReturn.Continue();
    }

    @SpirePostfixPatch
    public static void postfix(HextechSelectScreen __instance, HextechTier tier) {
        int act = ActStartRuneTrigger.currentActNumber();
        if (act < 1) {
            return;
        }
        if (AbstractDungeon.screen == HextechSelectScreen.Enum.HEXTECH_SELECT) {
            SelectionTracker.markShown(act);
        }
    }
}
