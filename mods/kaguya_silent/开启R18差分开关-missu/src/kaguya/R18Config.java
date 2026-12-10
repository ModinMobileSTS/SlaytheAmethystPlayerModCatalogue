package kaguya;

import com.evacipated.cardcrawl.modthespire.lib.SpireConfig;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Restores the R18 switch that the original mod hard-disables in
 * KaguyaInit.loadConfig() (nsfw is always forced to false there) and keeps it
 * in its own config file so the choice survives restarts.
 */
public final class R18Config {
    private static final String CONFIG_MOD = "kaguya_silent_r18";
    private static final String CONFIG_FILE = "settings";
    private static final String KEY = "r18";

    private static SpireConfig config;
    private static boolean r18 = true;
    private static boolean loaded = false;

    private R18Config() {
    }

    public static boolean isEnabled() {
        return r18;
    }

    /** Reads the stored value (default: enabled) and pushes it into the mod. */
    public static void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        try {
            Properties defaults = new Properties();
            defaults.setProperty(KEY, "true");
            config = new SpireConfig(CONFIG_MOD, CONFIG_FILE, defaults);
            r18 = config.getBool(KEY);
        }
        catch (Throwable t) {
            r18 = true;
            System.err.println("[KaguyaR18] Config unavailable, defaulting to enabled: " + t);
        }
        KaguyaInit.nsfw = r18;
        System.out.println("[KaguyaR18] R18 content " + (r18 ? "enabled" : "disabled") + assetReport());
    }

    /** Called from the mod settings panel toggle. */
    public static void setEnabled(boolean value) {
        if (r18 == value) {
            return;
        }
        r18 = value;
        KaguyaInit.nsfw = value;
        save();
        try {
            KaguyaSelect.invalidate();
        }
        catch (Throwable t) {
            System.err.println("[KaguyaR18] Select screen refresh failed: " + t);
        }
        try {
            KaguyaRigPack.register();
        }
        catch (Throwable t) {
            System.err.println("[KaguyaR18] Campfire scene refresh failed: " + t);
        }
        System.out.println("[KaguyaR18] R18 content " + (r18 ? "enabled" : "disabled") + assetReport());
    }

    private static void save() {
        if (config == null) {
            return;
        }
        try {
            config.setBool(KEY, r18);
            config.save();
        }
        catch (Throwable t) {
            System.err.println("[KaguyaR18] Cannot save config: " + t);
        }
    }

    /** Logs which R18 asset folders are present next to the mod jar. */
    private static String assetReport() {
        StringBuilder sb = new StringBuilder();
        try {
            Path root = KaguyaSelect.root();
            sb.append(" (assets: ").append(root).append(')');
            String[] folders = {
                "select_nsfw",
                "characters/theSilent/idle_r18",
                "merchant_r18",
                "rest_r18",
                "scenes_r18"
            };
            for (String folder : folders) {
                boolean found = Files.isDirectory(root.resolve(folder));
                sb.append(' ').append(found ? "[ok] " : "[missing] ").append(folder);
            }
        }
        catch (Throwable t) {
            sb.append(" (asset check failed: ").append(t).append(')');
        }
        return sb.toString();
    }
}
