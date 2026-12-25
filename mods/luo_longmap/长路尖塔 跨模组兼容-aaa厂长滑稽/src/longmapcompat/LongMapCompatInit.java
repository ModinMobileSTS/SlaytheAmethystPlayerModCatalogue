package longmapcompat;

import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;

/**
 * 只负责在加载时打一行自检日志（安全探测，不会触发目标类的静态初始化）。
 */
@SpireInitializer
public class LongMapCompatInit {

    public static void initialize() {
        Compat.logger.info("[LongMapCompat] 加载完成：ActLikeIt 替代幕支持=" + Compat.aliAvailable()
                + "，崩坠恶人模式让路=" + Compat.downfallAvailable());
    }
}
