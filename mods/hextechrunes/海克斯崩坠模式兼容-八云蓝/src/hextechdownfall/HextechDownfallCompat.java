package hextechdownfall;

import basemod.BaseMod;
import basemod.interfaces.PostInitializeSubscriber;
import basemod.interfaces.PreStartGameSubscriber;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 让 Hextech Runes 在 Downfall（崩坠）Evil Mode 下也能正常获得海克斯强化。
 *
 * 本体的问题：第 1 幕的选择只挂在 NeowEvent.buttonEffect 上，而崩坠模式的起始事件被
 * Downfall 换成了 HeartEvent；第 2/3 幕依赖原版地图起始判定，翻转地图后也不可靠。
 *
 * 本补丁：
 * - 在每幕地图刚打开、尚未选第一个房间时补触发一次本体自己的发放入口
 *   （沿用本体的每幕我方/敌方海克斯数量与连续多选逻辑）；
 * - 用写入存档的“已发放幕次”互斥，避免本体触发与补触发重复弹窗，也避免 SL 多选一次；
 * - 抽取池优先通用/本职业海克斯，候选不足时用其它职业海克斯补足。
 */
@SpireInitializer
public class HextechDownfallCompat implements PreStartGameSubscriber, PostInitializeSubscriber {

    private static final Logger logger = LogManager.getLogger(HextechDownfallCompat.class.getName());

    public static void initialize() {
        BaseMod.subscribe(new HextechDownfallCompat());
        BaseMod.subscribe(new ActStartRuneTrigger());
        BaseMod.addSaveField(SelectionTracker.saveKey(), SelectionTracker.INSTANCE);
        logger.info("[HextechDownfall] Initialized hextech compatibility for Downfall (evil) mode.");
    }

    @Override
    public void receivePreStartGame() {
        ActStartRuneTrigger.reset();
        SelectionTracker.reset();
    }

    @Override
    public void receivePostInitialize() {
        RunSaveCleanup.removeLegacyRunSaveOnce();
    }
}
