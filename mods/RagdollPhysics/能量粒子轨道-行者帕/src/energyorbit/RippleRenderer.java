package energyorbit;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 冲击波 + 通用加色光效层。
 *
 * <p>与 {@link ParticleRenderer#renderRipples} 的“细线环”互补：这里画的是
 * 有厚度的能量带 + 半透明能量盘 + 白热前缘，负责“砸出去 / 炸开”的量感。</p>
 *
 * <p>绘制位置：{@code MonsterGroup.render} 的 Postfix（怪物已画完、手牌与费用还没画），
 * 既不会被怪物贴图挡住，也不会压住关键 UI；设置面板的预览舞台调用 {@link #renderRaw}。</p>
 *
 * <p>同时向同模组内的其它特效层（{@link TrailFx}、{@link DragChargeFx}、{@link SpendFlavorFx}）
 * 开放 {@link #beginAdditive} / {@link #glow} / {@link #streak} / {@link #endAdditive}，
 * 共用同一份运行时生成的柔光纹理。</p>
 */
public final class RippleRenderer {

    private static final int TEX_SIZE = 64;

    private static Texture glowTex = null;
    private static Texture ringTex = null;
    private static boolean ready = false;

    private RippleRenderer() {
    }

    /** 战斗内调用：只在系统运行且没有打开界面时绘制。 */
    public static void render(SpriteBatch sb) {
        if (sb == null || RippleFX.activeCount <= 0) {
            return;
        }
        if (AbstractDungeon.isScreenUp || !EnergyOrbitSystem.get().isActive()) {
            return;
        }
        renderRaw(sb);
    }

    /** 无守卫绘制（预览舞台用，那里没有战斗上下文）。 */
    static void renderRaw(SpriteBatch sb) {
        if (sb == null || RippleFX.activeCount <= 0) {
            return;
        }
        ensureTextures();

        sb.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
        for (int i = 0; i < RippleFX.SIZE; i++) {
            int type = RippleFX.TYPE[i];
            if (type == RippleFX.FREE) {
                continue;
            }
            float maxLife = RippleFX.MAX_LIFE[i];
            if (maxLife <= 0.0f) {
                continue;
            }
            float k = RippleFX.LIFE[i] / maxLife;
            if (k <= 0.0f) {
                continue;
            }
            float progress = 1.0f - k;
            // 扩张曲线：起步快、后段慢，像真正的爆炸冲击波
            float e = 1.0f - (1.0f - progress) * (1.0f - progress);
            float radius = RippleFX.RADIUS[i] + (RippleFX.RADIUS_END[i] - RippleFX.RADIUS[i]) * e;
            // 透明度：极短淡入 + 缓慢淡出
            float fadeIn = Math.min(1.0f, progress / 0.08f);
            float alpha = RippleFX.ALPHA[i] * fadeIn * (0.55f * k + 0.45f * k * k);
            if (alpha <= 0.004f || radius <= 2.0f) {
                continue;
            }

            float r = RippleFX.R[i];
            float g = RippleFX.G[i];
            float b = RippleFX.B[i];
            float x = RippleFX.X[i];
            float y = RippleFX.Y[i];

            if (type == RippleFX.RING) {
                // 能量盘 + 厚能量带 + 白热前缘
                sb.setColor(r, g, b, clamp01(alpha * 0.55f));
                draw(sb, glowTex, x, y, radius * 2.9f);
                sb.setColor(r, g, b, clamp01(alpha * 0.85f));
                draw(sb, ringTex, x, y, radius * 2.0f);
                sb.setColor(1.0f, 1.0f, 1.0f, clamp01(alpha * 0.45f));
                draw(sb, ringTex, x, y, radius * 1.86f);
            } else {
                sb.setColor(r, g, b, clamp01(alpha));
                draw(sb, glowTex, x, y, radius * 2.0f);
                sb.setColor(1.0f, 1.0f, 1.0f, clamp01(alpha * 0.75f));
                draw(sb, glowTex, x, y, radius * 1.15f);
            }
        }
        sb.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sb.setColor(Color.WHITE);
    }

    /** 切换到加色混合（连续画多个光斑 / 光带前调用一次）。 */
    static void beginAdditive(SpriteBatch sb) {
        ensureTextures();
        sb.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
    }

    /** 恢复普通混合。 */
    static void endAdditive(SpriteBatch sb) {
        sb.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sb.setColor(Color.WHITE);
    }

    /** 画一个柔光斑（调用前需 {@link #beginAdditive}）。 */
    static void glow(SpriteBatch sb, float x, float y, float size, float r, float g, float b, float a) {
        sb.setColor(r, g, b, clamp01(a));
        draw(sb, glowTex, x, y, size);
    }

    /**
     * 画一条拉丝光带（调用前需 {@link #beginAdditive}）。
     *
     * <p>长边严格沿 {@code angDeg} 方向（四边形的长轴本来是 +X，直接整体旋转 {@code angDeg}），
     * 中心在 {@code (cx, cy)}。</p>
     *
     * @param len 沿 {@code angDeg} 方向的长度
     * @param w   垂直方向的宽度
     */
    static void streak(SpriteBatch sb, float cx, float cy, float len, float w, float angDeg,
                       float r, float g, float b, float a) {
        if (len <= 0.1f || w <= 0.1f) {
            return;
        }
        sb.setColor(r, g, b, clamp01(a));
        float hl = len * 0.5f;
        float hw = w * 0.5f;
        sb.draw(glowTex, cx - hl, cy - hw, hl, hw, len, w, 1.0f, 1.0f, angDeg,
                0, 0, TEX_SIZE, TEX_SIZE, false, false);
    }

    private static void ensureTextures() {
        if (ready) {
            return;
        }
        glowTex = buildSoftDisc();
        ringTex = buildRing();
        ready = true;
    }

    /** 柔和圆盘：中心亮、边缘透明。 */
    private static Texture buildSoftDisc() {
        Pixmap pm = new Pixmap(TEX_SIZE, TEX_SIZE, Pixmap.Format.RGBA8888);
        pm.setBlending(Pixmap.Blending.None);
        float c = (TEX_SIZE - 1) * 0.5f;
        for (int py = 0; py < TEX_SIZE; py++) {
            float ny = (py - c) / c;
            for (int px = 0; px < TEX_SIZE; px++) {
                float nx = (px - c) / c;
                float d = (float) Math.sqrt(nx * nx + ny * ny);
                if (d > 1.0f) {
                    pm.drawPixel(px, py, 0);
                    continue;
                }
                float f = 1.0f - d;
                pm.drawPixel(px, py, pack(255, 255, 255, (int) (clamp01(f * f * 0.85f) * 255.0f)));
            }
        }
        return finish(pm);
    }

    /** 有厚度的圆环带（内边缘更亮，向外淡出）。 */
    private static Texture buildRing() {
        Pixmap pm = new Pixmap(TEX_SIZE, TEX_SIZE, Pixmap.Format.RGBA8888);
        pm.setBlending(Pixmap.Blending.None);
        float c = (TEX_SIZE - 1) * 0.5f;
        float inner = 0.70f;
        float outer = 0.97f;
        float feather = 2.0f / TEX_SIZE * 2.0f;
        for (int py = 0; py < TEX_SIZE; py++) {
            float ny = (py - c) / c;
            for (int px = 0; px < TEX_SIZE; px++) {
                float nx = (px - c) / c;
                float d = (float) Math.sqrt(nx * nx + ny * ny);
                float cover = Math.min(clamp01((outer - d) / feather), clamp01((d - inner) / feather));
                if (cover <= 0.0f) {
                    pm.drawPixel(px, py, 0);
                    continue;
                }
                float t = clamp01((d - inner) / (outer - inner));
                int alpha = (int) (cover * (0.55f + 0.45f * (1.0f - t)) * 255.0f);
                int w = (int) (255.0f * (1.0f - t * 0.55f));
                pm.drawPixel(px, py, pack(w, w, w, alpha));
            }
        }
        return finish(pm);
    }

    private static Texture finish(Pixmap pm) {
        Texture tex = new Texture(pm);
        tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pm.dispose();
        return tex;
    }

    private static int pack(int r, int g, int b, int a) {
        return (r << 24) | (g << 16) | (b << 8) | a;
    }

    private static void draw(SpriteBatch sb, Texture tex, float x, float y, float size) {
        float half = size * 0.5f;
        sb.draw(tex, x - half, y - half, size, size);
    }

    private static float clamp01(float v) {
        if (v < 0.0f) {
            return 0.0f;
        }
        return v > 1.0f ? 1.0f : v;
    }
}
