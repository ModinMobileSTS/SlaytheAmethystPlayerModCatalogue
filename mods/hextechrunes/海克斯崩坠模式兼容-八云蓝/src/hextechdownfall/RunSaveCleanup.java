package hextechdownfall;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.evacipated.cardcrawl.modthespire.lib.SpireConfig;
import java.util.Properties;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 一次性清理：删除修复生效之前那份“最近一局”的存档（*.autosave 及其 .backUp）。
 *
 * 目的：旧存档里没有本补丁的存档字段，不删掉的话这一局仍会按旧逻辑每幕重发。
 * 安全约束：
 * - 只执行一次（legacyRunSaveRemoved）；
 * - 只删在补丁首次运行之前就已存在的存档（早于 legacyCutoff），之后新开的局绝不会被删；
 * - 找不到存档时（例如测试环境）不写完成标记，留到真正的存档目录再删。
 */
public final class RunSaveCleanup {

    private static final Logger logger = LogManager.getLogger(RunSaveCleanup.class.getName());

    private static final String CONFIG_MOD_ID = "hextechdownfall";
    private static final String CONFIG_FILE = "compat";
    private static final String KEY_DONE = "legacyRunSaveRemoved";
    private static final String KEY_CUTOFF = "legacyCutoffMillis";
    private static final String SAVE_DIR = "saves";

    private RunSaveCleanup() {
    }

    public static void removeLegacyRunSaveOnce() {
        SpireConfig config;
        long cutoff;
        try {
            Properties defaults = new Properties();
            defaults.setProperty(KEY_DONE, "false");
            defaults.setProperty(KEY_CUTOFF, "0");
            config = new SpireConfig(CONFIG_MOD_ID, CONFIG_FILE, defaults);
            config.load();
            if (config.getBool(KEY_DONE)) {
                return;
            }
            cutoff = parseLong(config.getString(KEY_CUTOFF));
            if (cutoff <= 0L) {
                cutoff = System.currentTimeMillis();
                config.setString(KEY_CUTOFF, Long.toString(cutoff));
                config.save();
            }
        } catch (Throwable t) {
            logger.warn("[HextechDownfall] Could not read compat config, skipping run save cleanup: {}", t.toString());
            return;
        }

        try {
            FileHandle newest = findNewestRunSave();
            if (newest == null) {
                logger.info("[HextechDownfall] No run save found; legacy save cleanup will retry on a later launch.");
                return;
            }
            String name = newest.name();
            if (newest.lastModified() > cutoff) {
                logger.info("[HextechDownfall] Newest run save '{}' was created after this patch started; keeping it.", name);
                config.setBool(KEY_DONE, true);
                config.save();
                return;
            }
            FileHandle backup = newest.parent().child(name + ".backUp");
            boolean deleted = newest.delete();
            boolean backupDeleted = !backup.exists() || backup.delete();
            logger.info("[HextechDownfall] Removed legacy run save '{}' (deleted={}, backupDeleted={}).", name, Boolean.valueOf(deleted), Boolean.valueOf(backupDeleted));
            config.setBool(KEY_DONE, true);
            config.save();
        } catch (Throwable t) {
            logger.warn("[HextechDownfall] Run save cleanup failed: {}", t.toString());
        }
    }

    private static long parseLong(String value) {
        if (value == null) {
            return 0L;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    private static FileHandle findNewestRunSave() {
        FileHandle dir = Gdx.files.local(SAVE_DIR);
        if (dir == null || !dir.exists() || !dir.isDirectory()) {
            return null;
        }
        FileHandle[] files = dir.list();
        if (files == null) {
            return null;
        }
        FileHandle newest = null;
        for (FileHandle file : files) {
            if (file == null || file.isDirectory()) {
                continue;
            }
            String name = file.name();
            if (!name.endsWith(".autosave")) {
                continue;
            }
            if (newest == null || file.lastModified() > newest.lastModified()) {
                newest = file;
            }
        }
        return newest;
    }
}
