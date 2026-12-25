package kaguya;

import com.evacipated.cardcrawl.modthespire.lib.SpireConfig;
import java.util.Properties;

/**
 * Independent persistence for the R18 switch, so the parent mod's broken
 * loadConfig() (which always forces nsfw=false) cannot override it.
 */
public final class KaguyaR18Config {
    private static final String MOD_ID = "kaguya_silent";
    private static final String CONFIG_NAME = "kaguya_silent_r18";
    private static final String KEY = "nsfw";
    private static final boolean DEFAULT_NSFW = true;

    private static SpireConfig config;

    private KaguyaR18Config() {
    }

    static boolean load() {
        boolean value = DEFAULT_NSFW;
        try {
            Properties defaults = new Properties();
            defaults.setProperty(KEY, Boolean.toString(DEFAULT_NSFW));
            config = new SpireConfig(MOD_ID, CONFIG_NAME, defaults);
            value = config.getBool(KEY);
        } catch (Throwable throwable) {
            config = null;
            System.err.println("[Kaguya] R18 config unavailable, using default: " + throwable);
        }
        KaguyaInit.nsfw = value;
        System.out.println("[Kaguya] R18 config restored: nsfw=" + value);
        return value;
    }

    static void save(boolean value) {
        if (config == null) {
            return;
        }
        try {
            config.setBool(KEY, value);
            config.save();
        } catch (Throwable throwable) {
            System.err.println("[Kaguya] Cannot save R18 config: " + throwable);
        }
    }
}
