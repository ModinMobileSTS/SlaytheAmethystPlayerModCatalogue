package spirepilot.androidfix;

import com.badlogic.gdx.Gdx;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Spire Pilot 把日志与设置写在 {@code System.getProperty("user.home") + "/spire-pilot"} 下。
 * 在 Android 上 user.home 通常是 null 或 "/"，目录创建失败时父 Mod 会静默丢弃
 * solver.log 与 settings.txt（面板隐藏状态也因此无法持久化）。
 * 这里在启动早期把 user.home 换到一个真正可写的位置。
 */
public final class RuntimeDir {

    public static final String DIR_NAME = "spire-pilot";

    private static String action = "not run";

    private RuntimeDir() {
    }

    public static String dirPath() {
        String home = System.getProperty("user.home");
        if (home == null) {
            home = "";
        }
        return home + File.separator + DIR_NAME;
    }

    public static File dirFile() {
        return new File(dirPath());
    }

    /** base 可写，且 <base>/spire-pilot 能建目录时返回 true。 */
    private static boolean usable(String base) {
        if (base == null) {
            return false;
        }
        String trimmed = base.trim();
        if (trimmed.isEmpty()) {
            return false;
        }
        try {
            File dir = new File(trimmed, DIR_NAME);
            if (!dir.isDirectory() && !dir.mkdirs()) {
                return false;
            }
            return dir.isDirectory() && dir.canWrite();
        } catch (Throwable t) {
            return false;
        }
    }

    public static void ensure() {
        String current = System.getProperty("user.home");
        if (usable(current)) {
            if ("not run".equals(action)) {
                action = "user.home already usable: " + current;
            }
            return;
        }
        String base = pickBase();
        if (base == null) {
            action = "no writable base found (user.home=" + current + ")";
            return;
        }
        try {
            System.setProperty("user.home", base);
        } catch (Throwable t) {
            action = "setProperty failed: " + t;
            return;
        }
        action = "user.home [" + current + "] -> [" + base + "]";
    }

    public static String action() {
        return action;
    }

    private static String pickBase() {
        try {
            if (Gdx.files != null) {
                File local = Gdx.files.local("").file();
                if (local != null && usable(local.getAbsolutePath())) {
                    return local.getAbsolutePath();
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            if (usable(System.getProperty("user.dir"))) {
                return System.getProperty("user.dir");
            }
        } catch (Throwable ignored) {
        }
        try {
            if (usable(System.getProperty("java.io.tmpdir"))) {
                return System.getProperty("java.io.tmpdir");
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** 追加一行到 <运行目录>/android-fix.log，方便在设备上确认补丁做了哪些事。 */
    public static void note(String message) {
        try {
            File dir = dirFile();
            if (!dir.isDirectory()) {
                dir.mkdirs();
            }
            File file = new File(dir, "android-fix.log");
            PrintWriter writer = new PrintWriter(
                    new OutputStreamWriter(new FileOutputStream(file, true), "UTF-8"), true);
            try {
                writer.println(new SimpleDateFormat("MM-dd HH:mm:ss").format(new Date()) + " " + message);
            } finally {
                writer.close();
            }
        } catch (Throwable ignored) {
        }
    }
}
