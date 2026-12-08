package hextechdownfall;

import basemod.abstracts.CustomSavable;
import java.lang.reflect.Type;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 记录每一幕是否已经发放过海克斯选择界面。
 *
 * 该状态会写入本局存档（BaseMod 自定义存档字段），因此：
 * - 退回到“选择之前”的存档再读档，会正常重新弹出选择；
 * - 读“已经选过之后”的存档，不会再多发一次（修复 SL 多选一次的问题）。
 */
public class SelectionTracker implements CustomSavable<String> {

    private static final Logger logger = LogManager.getLogger(SelectionTracker.class.getName());

    private static final String SAVE_KEY = "hextechdownfall:shownActs";

    public static final SelectionTracker INSTANCE = new SelectionTracker();

    private static final java.util.Set<Integer> SHOWN_ACTS = new java.util.HashSet<Integer>();

    public static String saveKey() {
        return SAVE_KEY;
    }

    public static void reset() {
        SHOWN_ACTS.clear();
    }

    public static boolean wasShown(int act) {
        return SHOWN_ACTS.contains(Integer.valueOf(act));
    }

    public static void markShown(int act) {
        if (SHOWN_ACTS.add(Integer.valueOf(act))) {
            logger.info("[HextechDownfall] Hextech choice granted for act {} (shown acts={}).", Integer.valueOf(act), SHOWN_ACTS);
        }
    }

    @Override
    public String onSave() {
        StringBuilder sb = new StringBuilder();
        for (Integer act : SHOWN_ACTS) {
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(act.intValue());
        }
        return sb.toString();
    }

    @Override
    public void onLoad(String saved) {
        SHOWN_ACTS.clear();
        if (saved != null) {
            for (String part : saved.split(",")) {
                String trimmed = part.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                try {
                    SHOWN_ACTS.add(Integer.valueOf(Integer.parseInt(trimmed)));
                } catch (NumberFormatException ignored) {
                    logger.warn("[HextechDownfall] Ignoring malformed saved act entry '{}'.", trimmed);
                }
            }
        }
        logger.info("[HextechDownfall] Restored shown hextech acts from run save: {}", SHOWN_ACTS);
    }

    @Override
    public Type savedType() {
        return String.class;
    }
}
