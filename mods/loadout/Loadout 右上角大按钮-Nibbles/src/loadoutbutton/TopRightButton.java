package loadoutbutton;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.core.Settings;
import loadout.relics.AllInOneBag;

/**
 * 把 Loadout 模组的游戏内按钮从"左侧边缘竖向标签"改成"右上角中等大小方形按钮"。
 * 这里只负责几何位置和绘制，点击逻辑仍沿用 AllInOneBag 自己的 Hitbox 判定。
 */
public final class TopRightButton {

    /** 按钮可视边长（基准像素，会乘以 Settings.scale） */
    public static final float BUTTON_SIZE = 96.0f;
    /** 触控判定区边长（比可视按钮略大，手机上更好点） */
    public static final float HITBOX_SIZE = 116.0f;

    /** 距屏幕右边缘的留白 */
    private static final float MARGIN_RIGHT = 22.0f;
    /** 距顶栏图标下沿的留白 */
    private static final float MARGIN_TOP = 22.0f;

    private static final int TEX_SIZE = 128;

    private static Texture bgTexture = null;
    private static final Color tint = new Color(1.0f, 1.0f, 1.0f, 1.0f);
    private static float animScale = 1.0f;
    private static float lastDrawSize = 0.0f;

    private TopRightButton() {
    }

    /** 按钮停靠时（右上角）的中心 X */
    public static float cornerX() {
        return (float) Settings.WIDTH - (MARGIN_RIGHT + BUTTON_SIZE * 0.5f) * Settings.scale;
    }

    /** 按钮停靠时（右上角、顶栏图标下方）的中心 Y */
    public static float cornerY() {
        float iconW = 64.0f * Settings.scale;
        float iconBottom = Settings.isMobile
                ? (float) Settings.HEIGHT - iconW - 12.0f * Settings.scale
                : (float) Settings.HEIGHT - iconW;
        return iconBottom - (MARGIN_TOP + BUTTON_SIZE * 0.5f) * Settings.scale;
    }

    /** 隐藏状态：整块滑出屏幕右边缘 */
    public static float hiddenX() {
        return (float) Settings.WIDTH + BUTTON_SIZE * Settings.scale;
    }

    /** 用新的方形触控框替换原版 36x128 的竖长判定框 */
    public static void applyHitbox(AllInOneBag bag) {
        if (bag == null) {
            return;
        }
        float hit = HITBOX_SIZE * Settings.scale;
        com.megacrit.cardcrawl.helpers.Hitbox hb =
                new com.megacrit.cardcrawl.helpers.Hitbox(hit, hit);
        hb.move(cornerX(), cornerY());
        bag.hb = hb;
    }

    /** 绘制按钮底图（替换原版 sb.draw(SIDE_PANEL_TAB, ...) 调用） */
    public static void drawButton(SpriteBatch sb, AllInOneBag bag) {
        if (sb == null || bag == null) {
            return;
        }
        float size = updateSize(bag);
        lastDrawSize = size;
        updateTint();

        Texture tex = getBackgroundTexture();
        if (tex == null) {
            return;
        }
        sb.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sb.setColor(tint);
        sb.draw(tex, bag.currentX - size * 0.5f, bag.currentY - size * 0.5f, size, size);
        sb.setColor(Color.WHITE);
    }

    /** 绘制按钮中间的箭头（替换原版 sb.draw(SIDE_PANEL_ARROW, ...) 调用） */
    public static void drawArrow(SpriteBatch sb, AllInOneBag bag) {
        if (sb == null || bag == null) {
            return;
        }
        Texture arrow = AllInOneBag.SIDE_PANEL_ARROW;
        if (arrow == null) {
            return;
        }
        float size = lastDrawSize > 0.0f ? lastDrawSize : BUTTON_SIZE * Settings.scale;
        float aSize = size * 0.52f;
        float cx = bag.currentX;
        float cy = bag.currentY;

        sb.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sb.setColor(tint);
        // 收起时箭头指向左侧（面板从左侧展开），展开时反向
        sb.draw(arrow,
                cx - aSize * 0.5f, cy - aSize * 0.5f,
                aSize * 0.5f, aSize * 0.5f,
                aSize, aSize,
                1.0f, 1.0f, 0.0f,
                0, 0, arrow.getWidth(), arrow.getHeight(),
                !AllInOneBag.isSelectionScreenUp, false);
        sb.setColor(Color.WHITE);
    }

    private static float updateSize(AllInOneBag bag) {
        float target = 1.0f;
        if (bag.hb != null && bag.hb.hovered) {
            target = 1.08f;
        } else if (AllInOneBag.isSelectionScreenUp) {
            target = 1.04f;
        }
        float dt = Gdx.graphics != null ? Gdx.graphics.getDeltaTime() : 0.016f;
        float k = Math.min(1.0f, Math.max(0.0f, dt) * 14.0f);
        animScale += (target - animScale) * k;
        return BUTTON_SIZE * Settings.scale * animScale;
    }

    /** 沿用原版标签的循环彩色描边效果 */
    private static void updateTint() {
        long now = System.currentTimeMillis();
        tint.r = (MathUtils.cosDeg((float) (now / 10L % 360L)) + 1.25f) / 2.3f;
        tint.g = (MathUtils.cosDeg((float) ((now + 1000L) / 10L % 360L)) + 1.25f) / 2.3f;
        tint.b = (MathUtils.cosDeg((float) ((now + 2000L) / 10L % 360L)) + 1.25f) / 2.3f;
        tint.a = 1.0f;
    }

    private static Texture getBackgroundTexture() {
        if (bgTexture != null) {
            return bgTexture;
        }
        try {
            int size = TEX_SIZE;
            Pixmap pm = new Pixmap(size, size, Pixmap.Format.RGBA8888);
            pm.setBlending(Pixmap.Blending.None);
            pm.setColor(0.0f, 0.0f, 0.0f, 0.0f);
            pm.fill();

            float radius = size * 0.24f;
            float border = size * 0.06f;
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    float d = roundedRectDistance(x + 0.5f, y + 0.5f, size, size, radius);
                    if (d > 0.75f) {
                        continue;
                    }
                    float coverage = clamp(0.5f - d, 0.0f, 1.0f);
                    // 0 = 最外沿（亮色描边），1 = 内部（深色底）
                    float t = clamp((-d) / border, 0.0f, 1.0f);
                    float r = lerp(0.93f, 0.14f, t);
                    float g = lerp(0.94f, 0.15f, t);
                    float b = lerp(0.96f, 0.17f, t);
                    float a = lerp(0.98f, 0.90f, t) * coverage;
                    pm.setColor(r, g, b, a);
                    pm.drawPixel(x, y);
                }
            }
            Texture tex = new Texture(pm);
            tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            pm.dispose();
            bgTexture = tex;
        } catch (Throwable t) {
            bgTexture = null;
        }
        return bgTexture;
    }

    private static float roundedRectDistance(float px, float py, float w, float h, float radius) {
        float dx = Math.abs(px - w * 0.5f) - (w * 0.5f - radius);
        float dy = Math.abs(py - h * 0.5f) - (h * 0.5f - radius);
        float ox = Math.max(dx, 0.0f);
        float oy = Math.max(dy, 0.0f);
        float outside = (float) Math.sqrt(ox * ox + oy * oy);
        float inside = Math.min(Math.max(dx, dy), 0.0f);
        return outside + inside - radius;
    }

    private static float clamp(float v, float min, float max) {
        return v < min ? min : (v > max ? max : v);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }
}
