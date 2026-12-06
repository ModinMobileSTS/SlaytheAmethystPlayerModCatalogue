package hextechdownfall;

import basemod.BaseMod;
import basemod.interfaces.PreStartGameSubscriber;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 让 Hextech Runes 在 Downfall（崩坠）Evil Mode 下也能正常获得海克斯强化。
 *
 * 原模组的问题：
 * 1) 第 1 幕的选择界面只挂在 NeowEvent.buttonEffect 上；崩坠模式的起始事件被 Downfall
 *    替换成了 HeartEvent，因此永远不触发。
 * 2) 第 2/3 幕依赖 Dungeon id 与房间起始判定，崩坠模式地图翻转后同样容易错过。
 *
 * 本补丁在每一幕（第 1~3 幕）地图刚打开、尚未选择第一个房间时统一补触发一次选择界面，
 * 并用“每幕只弹一次”的互斥保证不会与原模组自身的触发重复。
 */
@SpireInitializer
public class HextechDownfallCompat implements PreStartGameSubscriber {

    private static final Logger logger = LogManager.getLogger(HextechDownfallCompat.class.getName());

    public static void initialize() {
        HextechDownfallCompat mod = new HextechDownfallCompat();
        BaseMod.subscribe(mod);
        BaseMod.subscribe(new ActStartRuneTrigger());
        logger.info("[HextechDownfall] Initialized hextech compatibility for Downfall (evil) mode.");
    }

    @Override
    public void receivePreStartGame() {
        ActStartRuneTrigger.reset();
        SelectionTracker.reset();
    }
}
