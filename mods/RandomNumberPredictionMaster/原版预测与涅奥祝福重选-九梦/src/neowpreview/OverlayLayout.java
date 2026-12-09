package neowpreview;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.Settings;

/**
 * 预测卡面与原版关键词提示的互避布局。
 *
 * <p>原版关键词提示（「格挡」这类）只会出现在悬停牌的左右两侧，而且 {@code TipHelper.render}
 * 是整帧最后一个绘制的，压在任何东西上面。所以：</p>
 * <ol>
 *   <li><b>预测卡优先放左右</b>（和原版提示同一个道理），并且<b>顶边与悬停牌顶边齐平</b>——
 *       这样预测卡与悬停牌不会互相压住，看起来是并排的两张牌。左右两侧里挑
 *       「放得下且离视觉重心更近」的那侧；两侧都放不下才退到上/下。</li>
 *   <li><b>提示与预测相互避让</b>：唯一提示时固定形成 {@code [预测卡] / [提示]} 上下叠放；
 *       多条提示时只有提示与预测卡同侧才往下让。搬家只改 Y，X 保持原版「贴着牌」的位置。</li>
 *   <li><b>没有任何提示</b>：预测卡照样按「离视觉重心更近」摆，并且一定夹在安全区内保证可见。</li>
 * </ol>
 *
 * <p>提示搬家不是平移矩阵，而是改 {@code TipHelper.renderKeywords(x, y, ...)} 的锚点，
 * 不缩放、不失真（实现见 {@code TipsLayoutPatch}）。</p>
 */
public final class OverlayLayout {

    /** 候选位。 */
    public enum Slot {
        LEFT,
        RIGHT,
        ABOVE,
        BELOW
    }

    private static final float GAP = 12.0f;
    private static final float TIP_PAD = 8.0f;

    private OverlayLayout() {
    }

    /** 预测卡与悬停牌之间的间距（像素）。 */
    public static float gap() {
        return GAP * Settings.scale;
    }

    /** 提示框与预测卡之间的间距（像素）。 */
    public static float tipPad() {
        return TIP_PAD * Settings.scale;
    }

    /** 悬停牌当前绘制尺寸的一半宽。 */
    public static float halfWidth(AbstractCard card) {
        return AbstractCard.IMG_WIDTH * card.drawScale * 0.5f;
    }

    /** 悬停牌当前绘制尺寸的一半高。 */
    public static float halfHeight(AbstractCard card) {
        return AbstractCard.IMG_HEIGHT * card.drawScale * 0.5f;
    }

    /**
     * 某个候选位的预测卡中心；被安全区挤开太多（放不下）时返回 {@code null}。
     *
     * <p>左右两侧的候选位一律<b>顶边对齐悬停牌顶边</b>，避免两张牌在纵向上互相压住。</p>
     *
     * @param origin 悬停的那张牌
     * @param slot   候选位
     * @param w      预测卡宽（像素，已含「图片大小」缩放）
     * @param h      预测卡高
     * @return {@code {cx, cy}} 或 {@code null}
     */
    public static float[] centerFor(AbstractCard origin, Slot slot, float w, float h) {
        if (origin == null) {
            return null;
        }
        float g = gap();
        float topAlignedY = origin.current_y + halfHeight(origin) - h * 0.5f;
        float cx;
        float cy;
        switch (slot) {
            case LEFT:
                cx = origin.current_x - halfWidth(origin) - g - w * 0.5f;
                cy = topAlignedY;
                break;
            case RIGHT:
                cx = origin.current_x + halfWidth(origin) + g + w * 0.5f;
                cy = topAlignedY;
                break;
            case ABOVE:
                cx = origin.current_x;
                cy = origin.current_y + halfHeight(origin) + g + h * 0.5f;
                break;
            default:
                cx = origin.current_x;
                cy = origin.current_y - halfHeight(origin) - g - h * 0.5f;
                break;
        }
        float safeX = Layout.clampCenterX(cx, w);
        float safeY = Layout.clampCenterY(cy, h);
        boolean fits = Math.abs(safeX - cx) < g && Math.abs(safeY - cy) < g;
        return fits ? new float[] {safeX, safeY} : null;
    }

    /**
     * 选位：先在左右两侧里挑「放得下且离视觉重心更近」的，两侧都不行再挑上/下。
     */
    public static Slot slotFor(AbstractCard origin, float w, float h) {
        Slot best = null;
        float bestDistance = Float.MAX_VALUE;
        for (Slot slot : new Slot[] {Slot.LEFT, Slot.RIGHT}) {
            float[] center = centerFor(origin, slot, w, h);
            if (center == null) {
                continue;
            }
            float distance = Layout.distanceToCenter(center[0], center[1]);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = slot;
            }
        }
        if (best != null) {
            return best;
        }
        for (Slot slot : new Slot[] {Slot.ABOVE, Slot.BELOW}) {
            float[] center = centerFor(origin, slot, w, h);
            if (center == null) {
                continue;
            }
            float distance = Layout.distanceToCenter(center[0], center[1]);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = slot;
            }
        }
        return best != null ? best : Slot.ABOVE;
    }

    /**
     * 四个位置都被安全区挤得放不下时（图片大小设到极端值）的兜底位置：
     * 贴悬停牌上方，再强行夹进安全区，保证一定看得见。
     */
    public static float[] forcedCenter(AbstractCard origin, float w, float h) {
        float cx = origin == null ? Layout.centerX() : origin.current_x;
        float cy = origin == null
                ? Layout.centerY()
                : origin.current_y + halfHeight(origin) + gap() + h * 0.5f;
        return new float[] {Layout.clampCenterX(cx, w), Layout.clampCenterY(cy, h)};
    }

    /** 预测卡应该画在哪（中心坐标）：左右优先、顶边与悬停牌齐平，兜底保证可见。 */
    public static float[] predictionCenter(AbstractCard origin, float w, float h) {
        if (origin == null) {
            return null;
        }
        Slot slot = slotFor(origin, w, h);
        float[] center = centerFor(origin, slot, w, h);
        return center != null ? center : forcedCenter(origin, w, h);
    }

    /**
     * 原版关键词提示的锚点 Y：会与预测卡打架时就往下让。
     *
     * @param origin   悬停的那张牌
     * @param tipX     原版算出的提示框 X（用于判断提示在哪一侧）
     * @param vanillaY 原版算出的提示框 Y
     * @param count    提示条数，0 表示没有提示（原版不动）
     * @param w        预测卡宽
     * @param h        预测卡高
     * @return 实际要用的提示框 Y
     */
    public static float tipY(AbstractCard origin, float tipX, float vanillaY, int count, float w, float h) {
        if (origin == null || count <= 0) {
            return vanillaY;
        }
        Slot slot = slotFor(origin, w, h);
        boolean sameSide = (slot == Slot.RIGHT && tipX > origin.current_x)
                || (slot == Slot.LEFT && tipX <= origin.current_x);
        // 唯一提示固定上下叠放（[预测卡] / [提示]）；多条提示只在同侧时才让开
        if (count > 1 && !sameSide) {
            return vanillaY;
        }
        float[] center = centerFor(origin, slot, w, h);
        if (center == null) {
            return vanillaY;
        }
        return clampTipY(center[1] - h * 0.5f - tipPad());
    }

    /** 提示框锚点夹在安全区内，别跑出手势条/状态栏那一条。 */
    private static float clampTipY(float y) {
        return Math.max(Layout.cardBottom() + tipPad(), Math.min(Layout.cardTopLimit(), y));
    }
}
