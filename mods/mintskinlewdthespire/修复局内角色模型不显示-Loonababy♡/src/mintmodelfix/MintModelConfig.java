package mintmodelfix;

import UI.MintModConfig;
import com.evacipated.cardcrawl.modthespire.lib.SpireConfig;
import java.lang.reflect.Field;
import java.util.Properties;

/**
 * 读取 mint 皮肤 mod 的开关。
 *
 * mintskinlewdthespire 在 BaseMod 的 PostInitialize 里才调用 MintModConfig.init() 读取开关，
 * 而四个角色在 CardCrawlGame.create() 的 new CharacterManager() 中就已经构造完毕。
 * 这里在 create() 最开始预读同一份 SpireConfig，让角色构造函数里的模型替换补丁读到正确的值；
 * 如果父 mod 自己初始化成功，后续以它内存里的静态字段为准（这样设置面板里的开关能即时生效）。
 */
public final class MintModelConfig {

    private static boolean preloaded = false;
    private static boolean preloadedEnableModel = false;

    private static Field parentConfigField;
    private static boolean parentConfigFieldResolved = false;
    private static boolean parentConfigInitialized = false;

    private MintModelConfig() {
    }

    public static void preload() {
        if (preloaded) {
            return;
        }
        preloaded = true;
        try {
            Properties defaults = new Properties();
            defaults.setProperty("enableTitleBackground", "false");
            defaults.setProperty("enableModel", "false");
            defaults.setProperty("enableMerchantReplace", "false");
            defaults.setProperty("enableCardFace", "false");
            defaults.setProperty("enableCampfire", "false");

            SpireConfig config = new SpireConfig("MintMod", "Config", defaults);
            MintModConfig.enableTitleBackground = config.getBool("enableTitleBackground");
            MintModConfig.enableModel = config.getBool("enableModel");
            MintModConfig.enableMerchantReplace = config.getBool("enableMerchantReplace");
            MintModConfig.enableCardFace = config.getBool("enableCardFace");
            MintModConfig.enableCampfire = config.getBool("enableCampfire");
            preloadedEnableModel = MintModConfig.enableModel;
        } catch (Throwable ignored) {
            // 读取失败时保持默认值，不影响游戏启动
        }
    }

    /** “启用角色模型”是否开启。 */
    public static boolean isModelEnabled() {
        if (MintModConfig.enableModel) {
            return true;
        }
        return !isParentConfigInitialized() && preloadedEnableModel;
    }

    private static boolean isParentConfigInitialized() {
        if (parentConfigInitialized) {
            return true;
        }
        if (!parentConfigFieldResolved) {
            parentConfigFieldResolved = true;
            try {
                parentConfigField = MintModConfig.class.getDeclaredField("config");
                parentConfigField.setAccessible(true);
            } catch (Throwable ignored) {
                parentConfigField = null;
            }
        }
        if (parentConfigField == null) {
            return false;
        }
        try {
            if (parentConfigField.get(null) != null) {
                parentConfigInitialized = true;
            }
        } catch (Throwable ignored) {
            // 读取失败按未初始化处理
        }
        return parentConfigInitialized;
    }
}
