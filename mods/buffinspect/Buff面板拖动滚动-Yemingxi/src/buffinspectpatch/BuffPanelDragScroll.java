package buffinspectpatch;

import basemod.ReflectionHacks;
import buffinspect.BuffPanel;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.input.InputHelper;
import java.util.ArrayList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 手机端适配：Buff 详情面板内容区支持按住上下拖动滚动。
 *
 * 原版面板只响应滚轮（InputHelper.scrolledUp / scrolledDown），
 * 这里在 BuffPanel.update() 之后接管按住拖动：把拖动的像素距离
 * 按行高累积换算成首行索引（firstIndex），从而实现与滚轮一致的滚动，
 * 且不影响原有的点击、关闭与滚轮逻辑。
 */
public final class BuffPanelDragScroll {
    private static final Logger logger = LogManager.getLogger(BuffPanelDragScroll.class.getName());

    /** 判定为拖动所需的最小位移（未缩放像素）。 */
    private static final float DRAG_SLOP = 6.0f;
    /** 累积位移达到整行高度的该比例即滚动一行，避免拖动过迟钝。 */
    private static final float STEP_RATIO = 0.4f;
    /** 单帧最多换算的行数，防御性上限。 */
    private static final int MAX_STEPS = 128;

    private static boolean dragging = false;
    private static boolean dragMoved = false;
    private static int anchorY = 0;
    private static int lastY = 0;
    private static float pending = 0.0f;
    private static boolean errorLogged = false;

    private BuffPanelDragScroll() {
    }

    @SpirePatch2(clz = BuffPanel.class, method = "update", paramtypez = {})
    public static class UpdatePatch {
        public static void Postfix() {
            BuffPanelDragScroll.updateDrag();
        }
    }

    public static void updateDrag() {
        try {
            if (!BuffPanel.isOpen()) {
                reset();
                return;
            }
            if (!InputHelper.isMouseDown) {
                reset();
                return;
            }
            int mx = InputHelper.mX;
            int my = InputHelper.mY;
            if (!dragging) {
                if (!insideScrollView(mx, my)) {
                    return;
                }
                dragging = true;
                dragMoved = false;
                anchorY = my;
                lastY = my;
                return;
            }
            if (!dragMoved) {
                float slop = DRAG_SLOP * Math.max(0.5f, Settings.scale);
                if ((float) Math.abs(my - anchorY) <= slop) {
                    lastY = my;
                    return;
                }
                dragMoved = true;
                lastY = my;
                return;
            }
            int dy = my - lastY;
            lastY = my;
            if (dy == 0) {
                return;
            }
            pending += (float) dy;
            applyScroll();
        }
        catch (Throwable t) {
            reset();
            if (!errorLogged) {
                errorLogged = true;
                logger.error("[BuffInspectPatch] 拖动滚动失败（仅首次打印堆栈）", t);
            }
        }
    }

    private static void reset() {
        dragging = false;
        dragMoved = false;
        pending = 0.0f;
    }

    private static void applyScroll() {
        ArrayList<?> rows = rowList();
        int maxFirst = intField("maxFirst");
        if (rows == null || rows.isEmpty() || maxFirst <= 0) {
            pending = 0.0f;
            return;
        }
        int first = intField("firstIndex");
        int steps = 0;
        while (steps++ < MAX_STEPS) {
            if (pending > 0.0f) {
                if (first >= maxFirst) {
                    pending = 0.0f;
                    break;
                }
                float h = rowHeight(rows, first);
                if (h <= 0.0f) {
                    pending = 0.0f;
                    break;
                }
                if (pending < h * STEP_RATIO) {
                    break;
                }
                first += 1;
                pending -= h;
            } else if (pending < 0.0f) {
                if (first <= 0) {
                    pending = 0.0f;
                    break;
                }
                float h = rowHeight(rows, first - 1);
                if (h <= 0.0f) {
                    pending = 0.0f;
                    break;
                }
                if (-pending < h * STEP_RATIO) {
                    break;
                }
                first -= 1;
                pending += h;
            } else {
                break;
            }
        }
        if (first < 0) {
            first = 0;
        }
        if (first > maxFirst) {
            first = maxFirst;
        }
        ReflectionHacks.setPrivateStatic(BuffPanel.class, "firstIndex", Integer.valueOf(first));
    }

    private static boolean insideScrollView(int mx, int my) {
        float x = floatField("panelX");
        float w = floatField("panelW");
        float top = floatField("viewTop");
        float bottom = floatField("viewBottom");
        if (w <= 0.0f || top <= bottom) {
            return false;
        }
        float margin = 4.0f * Math.max(0.5f, Settings.scale);
        return (float) mx >= x - margin && (float) mx <= x + w + margin
                && (float) my >= bottom - margin && (float) my <= top + margin;
    }

    private static ArrayList<?> rowList() {
        Object rows = ReflectionHacks.getPrivateStatic(BuffPanel.class, "rows");
        return rows instanceof ArrayList ? (ArrayList<?>) rows : null;
    }

    private static float rowHeight(ArrayList<?> rows, int index) {
        if (index < 0 || index >= rows.size()) {
            return 0.0f;
        }
        Object row = rows.get(index);
        if (row == null) {
            return 0.0f;
        }
        Object h = ReflectionHacks.getPrivate(row, row.getClass(), "h");
        return h instanceof Float ? ((Float) h).floatValue() : 0.0f;
    }

    private static float floatField(String name) {
        Object value = ReflectionHacks.getPrivateStatic(BuffPanel.class, name);
        return value instanceof Float ? ((Float) value).floatValue() : 0.0f;
    }

    private static int intField(String name) {
        Object value = ReflectionHacks.getPrivateStatic(BuffPanel.class, name);
        return value instanceof Integer ? ((Integer) value).intValue() : 0;
    }
}
