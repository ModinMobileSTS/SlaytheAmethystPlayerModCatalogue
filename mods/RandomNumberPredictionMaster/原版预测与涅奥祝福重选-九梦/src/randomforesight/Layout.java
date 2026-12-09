package randomforesight;

import com.megacrit.cardcrawl.core.Settings;

/**
 * 归一化布局与安全区。
 *
 * <p>所有数值都是「占屏幕宽/高的比例」（0 = 最左/最上，1 = 最右/最下），横屏手机为基准：</p>
 * <ul>
 *   <li><b>卡牌本体</b>（卡图 + 文字 + 可点区域）必须落在 {@code BODY_LEFT..BODY_RIGHT} ×
 *       {@code BODY_BOTTOM..BODY_TOP}，即 X 0.08–0.92、Y 0.08–0.92。这是「保守通用」值：
 *       侧边挖孔、刘海、圆角都不至于压到牌面。</li>
 *   <li><b>装饰</b>（阴影、发光）可以少量探到 X 0.02–0.98，但关键文字与图标不允许出去。</li>
 *   <li>屏幕底下留 {@code BOTTOM_GESTURE}（0.06）避让手势条与圆角；顶部留 {@code TOP_BAR}
 *       （0.06）避让横屏状态栏，战斗/地图界面另有遗物顶栏，实际用 {@link #cardTopLimit()} 再收一点。</li>
 *   <li>单张重点展示的卡：中心约 0.5，纵向范围 0.20–0.80。</li>
 * </ul>
 *
 * <p>注意：这里的比例只用于「摆放」，卡面尺寸永远取设置里的「图片大小」，不为了塞进安全区而缩小。</p>
 */
public final class Layout {

    /** 卡牌本体安全区（保守通用，适配侧边挖孔/刘海/圆角）。 */
    public static final float BODY_LEFT = 0.08f;
    public static final float BODY_RIGHT = 0.92f;
    public static final float BODY_BOTTOM = 0.08f;
    public static final float BODY_TOP = 0.92f;

    /** 顶部要避让横屏状态栏/刘海的那一条。 */
    public static final float TOP_BAR = 0.06f;
    /** 底部要避让手势条与圆角的那一条。 */
    public static final float BOTTOM_GESTURE = 0.06f;

    private Layout() {
    }

    /** 归一化 X → 像素。 */
    public static float px(float normalized) {
        return Settings.WIDTH * normalized;
    }

    /** 归一化 Y（0 = 屏幕最下，1 = 最上） → 像素。 */
    public static float py(float normalized) {
        return Settings.HEIGHT * normalized;
    }

    /** 卡面左边界（卡牌本体安全区）。 */
    public static float cardLeft() {
        return px(BODY_LEFT);
    }

    /** 卡面右边界。 */
    public static float cardRight() {
        return px(BODY_RIGHT);
    }

    /** 卡面下边界（再往下会碰到手势条）。 */
    public static float cardBottom() {
        return py(BODY_BOTTOM + BOTTOM_GESTURE);
    }

    /** 卡面上边界（再往上会碰到顶栏/状态栏）。 */
    public static float cardTopLimit() {
        return py(BODY_TOP - TOP_BAR);
    }

    /** 卡牌本体可用的总宽度。 */
    public static float bodyWidth() {
        return cardRight() - cardLeft();
    }

    /** 卡牌本体可用的总高度。 */
    public static float bodyHeight() {
        return cardTopLimit() - cardBottom();
    }

    /**
     * 把宽度为 {@code w} 的中心 X 钳制在安全区内。
     *
     * @param cx 期望的中心 X（像素）
     */
    public static float clampCenterX(float cx, float w) {
        float min = cardLeft() + w * 0.5f;
        float max = cardRight() - w * 0.5f;
        return max < min ? (cardLeft() + cardRight()) * 0.5f : Math.max(min, Math.min(max, cx));
    }

    /**
     * 把高度为 {@code h} 的中心 Y 钳制在安全区内。
     *
     * @param cy 期望的中心 Y（像素）
     */
    public static float clampCenterY(float cy, float h) {
        float min = cardBottom() + h * 0.5f;
        float max = cardTopLimit() - h * 0.5f;
        return max < min ? (cardBottom() + cardTopLimit()) * 0.5f : Math.max(min, Math.min(max, cy));
    }

    /**
     * 视觉重心 / 美观中心点的归一化 X。
     *
     * <p>人眼自然注视点不在几何中心 0.5，而是略微偏右（右手持机、阅读从左往右），
     * 取经典的横向黄金分割 0.618。想换成屏幕 3/4 处只要改这一个数。</p>
     */
    public static final float AESTHETIC_X = 0.618f;
    /** 视觉重心的归一化 Y（纵向保持 0.5）。 */
    public static final float AESTHETIC_Y = 0.5f;

    /** 屏幕几何中心的归一化 X（0.5）。 */
    public static float centerX() {
        return Settings.WIDTH * 0.5f;
    }

    /** 屏幕几何中心的归一化 Y（0.5）。 */
    public static float centerY() {
        return Settings.HEIGHT * 0.5f;
    }

    /** 视觉重心（美观中心点）的像素 X。 */
    public static float aestheticX() {
        return Settings.WIDTH * AESTHETIC_X;
    }

    /** 视觉重心的像素 Y。 */
    public static float aestheticY() {
        return Settings.HEIGHT * AESTHETIC_Y;
    }

    /** 某个点离视觉重心（美观中心点）的距离，用于「挑靠中心更近的位置」。 */
    public static float distanceToCenter(float x, float y) {
        float dx = x - aestheticX();
        float dy = y - aestheticY();
        return (float) Math.sqrt(dx * dx + dy * dy);
    }
}
