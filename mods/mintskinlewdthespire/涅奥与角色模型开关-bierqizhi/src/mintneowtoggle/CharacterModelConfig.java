package mintneowtoggle;

import com.evacipated.cardcrawl.modthespire.lib.SpireConfig;
import java.io.IOException;
import java.util.Properties;

public class CharacterModelConfig {
    public static boolean enableIroncladModel = true;
    public static boolean enableSilentModel = true;
    public static boolean enableDefectModel = true;
    public static boolean enableWatcherModel = true;
    private static SpireConfig config;

    static {
        try {
            Properties defaults = new Properties();
            defaults.setProperty("enableIroncladModel", "true");
            defaults.setProperty("enableSilentModel", "true");
            defaults.setProperty("enableDefectModel", "true");
            defaults.setProperty("enableWatcherModel", "true");
            config = new SpireConfig("MintMod", "CharacterModel", defaults);
            enableIroncladModel = config.getBool("enableIroncladModel");
            enableSilentModel = config.getBool("enableSilentModel");
            enableDefectModel = config.getBool("enableDefectModel");
            enableWatcherModel = config.getBool("enableWatcherModel");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        try {
            if (config != null) {
                config.setBool("enableIroncladModel", enableIroncladModel);
                config.setBool("enableSilentModel", enableSilentModel);
                config.setBool("enableDefectModel", enableDefectModel);
                config.setBool("enableWatcherModel", enableWatcherModel);
                config.save();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
