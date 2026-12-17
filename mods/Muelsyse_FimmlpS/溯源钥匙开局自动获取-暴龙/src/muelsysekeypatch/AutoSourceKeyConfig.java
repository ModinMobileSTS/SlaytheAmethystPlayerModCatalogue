package muelsysekeypatch;

import com.evacipated.cardcrawl.modthespire.lib.SpireConfig;
import com.megacrit.cardcrawl.core.Settings;
import java.util.Properties;

/**
 * 本补丁自己的配置项：是否在开局自动获得「溯源钥匙」。
 * 配置文件和本体模组放在同一个配置目录下（Muelsyse_FimmlpS），但使用独立文件名，互不干扰。
 */
public class AutoSourceKeyConfig {

    private static final String CONFIG_MOD = "Muelsyse_FimmlpS";
    private static final String CONFIG_FILE = "MuelsyseSourceKeyAutoGet";
    private static final String KEY_ENABLED = "muelsyse:AUTO_GET_SOURCE_KEY";

    /** 默认关闭：关闭时不改变本体模组的任何行为。 */
    public static boolean enabled = false;

    private static SpireConfig config = null;

    public static void load() {
        Properties defaults = new Properties();
        defaults.setProperty(KEY_ENABLED, String.valueOf(enabled));
        try {
            config = new SpireConfig(CONFIG_MOD, CONFIG_FILE, defaults);
            config.load();
            enabled = config.getBool(KEY_ENABLED);
        } catch (Exception e) {
            enabled = false;
            config = null;
        }
    }

    public static void save() {
        if (config == null) {
            return;
        }
        try {
            config.setBool(KEY_ENABLED, enabled);
            config.save();
        } catch (Exception ignored) {
            // 保存失败不影响本局游戏
        }
    }

    /** 设置面板上的开关文字。 */
    public static String getLabel() {
        Settings.GameLanguage lang = Settings.language;
        if (lang == Settings.GameLanguage.ZHS || lang == Settings.GameLanguage.ZHT) {
            return "开局自动获得溯源钥匙";
        }
        return "Auto-obtain Source Key at run start";
    }
}
