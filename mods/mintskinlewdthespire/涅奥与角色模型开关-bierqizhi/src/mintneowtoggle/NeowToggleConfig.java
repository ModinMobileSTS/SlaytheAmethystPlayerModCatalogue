package mintneowtoggle;

import com.evacipated.cardcrawl.modthespire.lib.SpireConfig;
import java.io.IOException;
import java.util.Properties;

public class NeowToggleConfig {
    public static boolean enableNeow = true;
    private static SpireConfig config;

    static {
        try {
            Properties defaults = new Properties();
            defaults.setProperty("enableNeow", "true");
            config = new SpireConfig("MintMod", "NeowToggle", defaults);
            enableNeow = config.getBool("enableNeow");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        try {
            if (config != null) {
                config.setBool("enableNeow", enableNeow);
                config.save();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
