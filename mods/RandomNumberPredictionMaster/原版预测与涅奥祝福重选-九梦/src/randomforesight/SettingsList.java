package randomforesight;

import basemod.IUIElement;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.input.InputHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * 设置面板里的一列控件，按 {@link #add} 的顺序从上往下自动排列。
 *
 * <ul>
 *   <li>以后加选项只要多一行 {@code list.add(...)}，不用改坐标；「重置为默认」放最后就永远在最后；</li>
 *   <li>总高度超出可见区域时（现在的选项放得下），在面板里上下拖动或用滚轮翻看；</li>
 *   <li>拖动超过 {@link #DRAG_THRESHOLD} 就算「滑动」而不是「点击」，松手时控件不会被误触发；</li>
 *   <li>不在可见区域里的控件既不绘制也不响应，点不到屏幕外看不见的开关。</li>
 * </ul>
 */
public class SettingsList implements IUIElement {

    /** 一行选项的行高（含行间距），开关/循环控件共用。 */
    static final float ROW_PITCH = 68.0f;
    /** 选项左侧方框的边长。 */
    static final float ROW_BOX = 28.0f;
    /** 选项的点击范围：从方框一直盖到右侧的「开／关」。 */
    static final float ROW_HB_WIDTH = 520.0f;
    static final float ROW_HB_HEIGHT = 44.0f;

    /** 判定「滑动」而不是「点击」的位移阈值（像素）。 */
    private static final float DRAG_THRESHOLD = 12.0f;

    /** 一帧里「这一下是滑动」的标记，供控件判断松手时该不该触发点击。 */
    private static boolean dragging = false;

    private final List<Entry> entries = new ArrayList<>();
    private final float left;
    private final float right;
    private final float top;
    private final float bottom;

    private float scroll;
    private float maxScroll;

    private boolean pressed;
    private float pressY;
    private float lastY;

    /** 控件 + 它在未滚动时的基准 Y。 */
    private static final class Entry {
        private final ScrollItem item;
        private float baseY;

        private Entry(ScrollItem item) {
            this.item = item;
        }
    }

    /**
     * @param posLeft   可见区域左边界（1080 高度空间，内部乘 {@code Settings.scale}）
     * @param posRight  可见区域右边界
     * @param posTop    第一个控件的 Y
     * @param posBottom 可见区域下边界
     */
    public SettingsList(float posLeft, float posRight, float posTop, float posBottom) {
        this.left = posLeft * Settings.scale;
        this.right = posRight * Settings.scale;
        this.top = posTop * Settings.scale;
        this.bottom = posBottom * Settings.scale;
    }

    /** 加入一个控件；位置由列表自动安排。 */
    public void add(ScrollItem item) {
        if (item == null) {
            return;
        }
        this.entries.add(new Entry(item));
        layout();
    }

    /** 这一帧是不是在滑动（控件松手时用它决定要不要算点击）。 */
    public static boolean isDragging() {
        return dragging;
    }

    /** 从顶部往下排，并重新算出可滚动范围。 */
    private void layout() {
        float y = this.top;
        for (Entry entry : this.entries) {
            entry.baseY = y;
            y -= entry.item.pitch();
        }
        float contentHeight = this.top - y;
        this.maxScroll = Math.max(0.0f, contentHeight - (this.top - this.bottom));
        apply();
    }

    /** 把滚动量应用到每个控件上。 */
    private void apply() {
        this.scroll = Math.max(0.0f, Math.min(this.maxScroll, this.scroll));
        // 注意是「加」：scroll 变大 = 已经往下看过一段，控件整体往上移，后面的选项才露出来
        for (Entry entry : this.entries) {
            entry.item.setY(entry.baseY + this.scroll);
        }
    }

    private boolean visible(Entry entry) {
        float y = entry.baseY + this.scroll;
        return y <= this.top + 1.0f && y >= this.bottom - 1.0f;
    }

    @Override
    public void render(SpriteBatch sb) {
        for (Entry entry : this.entries) {
            if (visible(entry)) {
                entry.item.render(sb);
            }
        }
    }

    @Override
    public void update() {
        handleScroll();
        for (Entry entry : this.entries) {
            if (visible(entry)) {
                entry.item.update();
            }
        }
        // 松手之后再清标记：控件在这一帧已经看到「刚才那下是滑动」了
        if (!InputHelper.isMouseDown) {
            dragging = false;
        }
    }

    private void handleScroll() {
        // 滚轮往下 = 看后面的选项（列表跟着往上走），和触摸屏手势一致
        if (InputHelper.scrolledDown) {
            scrollBy(60.0f * Settings.scale);
        } else if (InputHelper.scrolledUp) {
            scrollBy(-60.0f * Settings.scale);
        }
        for (Entry entry : this.entries) {
            if (visible(entry) && entry.item.blocksScroll()) {
                // 正在拉滑条之类，别让整页跟着动
                this.pressed = false;
                dragging = false;
                return;
            }
        }
        boolean inside = InputHelper.mX >= this.left && InputHelper.mX <= this.right
                && InputHelper.mY <= this.top && InputHelper.mY >= this.bottom;
        if (InputHelper.justClickedLeft) {
            this.pressed = inside;
            this.pressY = InputHelper.mY;
            this.lastY = InputHelper.mY;
            dragging = false;
        } else if (this.pressed && InputHelper.isMouseDown) {
            if (Math.abs(InputHelper.mY - this.pressY) > DRAG_THRESHOLD * Settings.scale) {
                dragging = true;
            }
            if (dragging) {
                // 手指往上推 → 看后面的选项；往下拉 → 回到前面的选项（跟手）
                scrollBy(InputHelper.mY - this.lastY);
            }
            this.lastY = InputHelper.mY;
        } else if (!InputHelper.isMouseDown) {
            this.pressed = false;
        }
    }

    private void scrollBy(float delta) {
        this.scroll = Math.max(0.0f, Math.min(this.maxScroll, this.scroll + delta));
        apply();
    }

    @Override
    public int renderLayer() {
        return 1;
    }

    @Override
    public int updateOrder() {
        return 1;
    }
}
