package hextechdownfall.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import hextechdownfall.ActStartRuneTrigger;
import hextechdownfall.SelectionTracker;
import hextechrunes.core.HextechTier;
import hextechrunes.ui.HextechSelectScreen;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 每幕只允许弹出一次海克斯选择界面。
 *
 * 原模组自带的触发（Neow 结算 / 第 2、3 幕判定）与本补丁的补触发可能在同一幕都调用
 * HextechSelectScreen.open，这里做一次互斥，避免同一幕重复刷新选项。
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
        if (!SelectionTracker.tryMarkShown(act)) {
            logger.info("[HextechDownfall] Act {} already showed a hextech choice, ignoring duplicate open (tier={}).", Integer.valueOf(act), tier);
            return SpireReturn.Return();
        }
        return SpireReturn.Continue();
    }
}
