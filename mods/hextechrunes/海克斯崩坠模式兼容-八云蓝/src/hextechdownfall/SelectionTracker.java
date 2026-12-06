package hextechdownfall;

import java.util.HashSet;
import java.util.Set;

/**
 * 记录每一幕是否已经弹出过海克斯选择界面，用于让原模组自带的触发与本补丁的补触发互斥。
 */
public final class SelectionTracker {

    private static final Set<Integer> SHOWN_ACTS = new HashSet<Integer>();

    private SelectionTracker() {
    }

    public static void reset() {
        SHOWN_ACTS.clear();
    }

    /**
     * @return true 表示本次是本幕第一次弹出选择界面。
     */
    public static boolean tryMarkShown(int act) {
        return SHOWN_ACTS.add(Integer.valueOf(act));
    }

    public static boolean wasShown(int act) {
        return SHOWN_ACTS.contains(Integer.valueOf(act));
    }
}
