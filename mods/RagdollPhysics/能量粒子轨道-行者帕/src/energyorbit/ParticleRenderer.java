package energyorbit;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;

/**
 * 粒子渲染器（同时被战斗内的 {@link EnergyOrbitSystem} 与设置面板里的
 * {@link EnergyOrbitPreview} 复用）。
 *
 * <p>要点：</p>
 * <ul>
 *   <li>每种几何样式的纹理在首次渲染时用 {@link Pixmap} 现场生成（无图片资源）；</li>
 *   <li><b>亮度只作用于光晕 / 亮核 / 泛光的透明度，绝不乘到颜色通道上</b>，
 *       所以调亮度不会把配色冲成白色；</li>
 *   <li>拉丝拖尾的长度、宽度都由设置项驱动（trailLength / trailWidth）；</li>
 *   <li>按 z 值排序后由远到近绘制，配合尺寸/透明度模拟深度；</li>
 *   <li>加法混合绘制，结束后恢复默认混合模式与白色顶点色，排序使用预分配数组。</li>
 * </ul>
 */
final class ParticleRenderer {

    /** 纹理统一边长（只在生成时使用）。 */
    private static final int TEX_SIZE = 64;

    /** 样式纹理数组，下标与 {@link ParticleShape#CONCRETE} 一致；下标 0 为光晕，兼作通用柔光贴图。 */
    private static final Texture[] TEX = new Texture[ParticleShape.CONCRETE.length];

    /** 1×1 白色贴图（画面板边框 / 底色用）。 */
    private static Texture pixel = null;

    /** 绘制顺序缓存（按 z 从远到近）。 */
    private static final int[] drawOrder = new int[EnergyOrbitSystem.POOL_SIZE];

    /** 纹理是否已生成（必须在 GL 线程内创建，故延迟到首次渲染）。 */
    private static boolean texturesReady = false;

    private ParticleRenderer() {
    }

    /**
     * 绘制全部粒子。
     *
     * @param markerOn 是否绘制指针引力标记环
     * @param markerX  标记环屏幕坐标
     * @param markerY  标记环屏幕坐标
     * @return 实际绘制的粒子数量
     */
    static int render(SpriteBatch sb, EnergyParticle[] arr, int count, float time,
                      boolean markerOn, float markerX, float markerY) {
        int n = 0;
        for (int i = 0; i < count && i < arr.length; i++) {
            EnergyParticle p = arr[i];
            if (p.isVisible() && p.salpha > 0.01f && p.ssize > 0.6f) {
                drawOrder[n++] = i;
            }
        }
        if (n == 0) {
            return 0;
        }

        ensureTextures();

        // 插入排序：z 大（远）的先画，z 小（近）的后画
        for (int i = 1; i < n; i++) {
            int key = drawOrder[i];
            float keyZ = arr[key].z;
            int j = i - 1;
            while (j >= 0 && arr[drawOrder[j]].z < keyZ) {
                drawOrder[j + 1] = drawOrder[j];
                j--;
            }
            drawOrder[j + 1] = key;
        }

        float brightness = EnergyOrbitConfig.brightness;
        // 亮度 < 1 时整体压暗；> 1 时只加光，不改颜色
        float dim = brightness < 1.0f ? brightness : 1.0f;
        float bloom = brightness > 1.0f ? (brightness - 1.0f) * EnergyOrbitConfig.bloomAlpha : 0.0f;
        boolean streaks = EnergyOrbitConfig.trailEnabled && EnergyOrbitConfig.trailLength > 0.01f;
        float trailMax = EnergyOrbitConfig.trailMaxLength * Settings.scale;

        sb.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);

        // ---- 指针引力标记：画在粒子底下 ----
        if (markerOn && EnergyOrbitConfig.gravityMarker) {
            EnergyParticle probe = arr[drawOrder[0]];
            float size = EnergyOrbitConfig.gravityMarkerSize * Settings.scale;
            float pulse = 0.85f + 0.15f * MathUtils.sin(time * 9.0f);
            sb.setColor(probe.tintR, probe.tintG, probe.tintB,
                    clamp01(EnergyOrbitConfig.gravityMarkerAlpha * brightness * pulse));
            drawTex(sb, TEX[ParticleShape.RING.textureIndex()], markerX, markerY, size, time * 26.0f);
        }

        for (int k = 0; k < n; k++) {
            EnergyParticle p = arr[drawOrder[k]];

            // ---- 颜色：底色 → 白色高光 → 能量不足的红色脉冲（不乘亮度）----
            float redMix = 0.0f;
            if (p.rejectTimer > 0.0f) {
                float k2 = Math.min(1.0f, p.rejectTimer / EnergyOrbitConfig.rejectDuration);
                redMix = (0.55f + 0.45f * MathUtils.sin(time * 42.0f)) * k2 * EnergyOrbitConfig.rejectRedPulse;
                redMix = clamp01(redMix);
            }
            float glow = clamp01(p.flashGlow);
            float r = clamp01(p.tintR + (1.0f - p.tintR) * glow * 0.85f);
            float g = clamp01(p.tintG + (1.0f - p.tintG) * glow * 0.85f);
            float b = clamp01(p.tintB + (1.0f - p.tintB) * glow * 0.85f);
            r = clamp01(r * (1.0f - redMix) + 1.00f * redMix);
            g = clamp01(g * (1.0f - redMix) + 0.18f * redMix);
            b = clamp01(b * (1.0f - redMix) + 0.14f * redMix);

            // ---- 0) 拉丝拖尾：长度 / 宽度由设置项控制 ----
            if (streaks && p.prevSsize > 0.6f
                    && (p.state == ParticleState.COLLAPSE || p.state == ParticleState.STRIKE
                    || p.state == ParticleState.TURN_END_IN || p.state == ParticleState.TURN_END_OUT)) {
                float dxs = p.sx - p.prevSx;
                float dys = p.sy - p.prevSy;
                float len = (float) Math.sqrt(dxs * dxs + dys * dys) * EnergyOrbitConfig.trailLength;
                if (len > trailMax) {
                    len = trailMax;
                }
                if (len > 3.0f) {
                    float ang = MathUtils.atan2(dys, dxs) * MathUtils.radiansToDegrees;
                    float w = Math.max(2.0f, p.ssize * EnergyOrbitConfig.trailWidth);
                    float midX = (p.sx + p.prevSx) * 0.5f;
                    float midY = (p.sy + p.prevSy) * 0.5f;
                    sb.setColor(r, g, b, clamp01(p.salpha * EnergyOrbitConfig.trailAlpha * dim));
                    drawTexRect(sb, TEX[0], midX, midY, len + p.ssize * 0.4f, w, ang);
                }
            }

            // ---- 1) 亮度 > 1 时的额外泛光（同色系，只加光不漂白）----
            if (bloom > 0.003f) {
                sb.setColor(r, g, b, clamp01(p.salpha * bloom * (0.6f + 0.4f * glow)));
                drawTex(sb, TEX[0], p.sx, p.sy,
                        p.ssize * EnergyOrbitConfig.bloomScale, p.rotation * 0.35f);
            }

            // ---- 2) 外层光晕（透明度随亮度缩放，颜色不变）----
            sb.setColor(r, g, b, clamp01(p.salpha * EnergyOrbitConfig.haloAlpha * brightness));
            drawTex(sb, TEX[0], p.sx, p.sy,
                    p.ssize * EnergyOrbitConfig.haloScale, p.rotation * 0.5f);

            // ---- 3) 几何主体（颜色以它为准）----
            sb.setColor(r, g, b, clamp01(p.salpha * dim));
            drawTex(sb, TEX[p.shape.textureIndex()], p.sx, p.sy, p.ssize, p.rotation);

            // ---- 4) 内部亮核：只提亮中心一点点，保证体积感但不抢色 ----
            if (EnergyOrbitConfig.coreHighlight) {
                float cr = r * 0.55f + 0.45f;
                float cg = g * 0.55f + 0.45f;
                float cb = b * 0.55f + 0.45f;
                sb.setColor(cr, cg, cb, clamp01(p.salpha * EnergyOrbitConfig.coreAlpha * brightness));
                drawTex(sb, TEX[0], p.sx, p.sy,
                        p.ssize * EnergyOrbitConfig.coreScale, p.rotation);
            }
        }

        sb.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sb.setColor(Color.WHITE);
        return n;
    }

    /**
     * 绘制冲击环 / 闪光 / 大冲击波。
     * 战斗中由 {@code AbstractDungeon.render} 的 Postfix 在最上层调用，
     * 设置面板里由 {@link EnergyOrbitPreview} 自己调用。
     */
    static void renderRipples(SpriteBatch sb) {
        if (sb == null || RippleFX.activeCount <= 0) {
            return;
        }
        ensureTextures();
        sb.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
        int ringTex = ParticleShape.RING.textureIndex();
        for (int i = 0; i < RippleFX.SIZE; i++) {
            int type = RippleFX.TYPE[i];
            if (type == RippleFX.FREE) {
                continue;
            }
            float maxLife = RippleFX.MAX_LIFE[i];
            float k = maxLife > 0.0f ? RippleFX.LIFE[i] / maxLife : 0.0f;
            if (k <= 0.0f) {
                continue;
            }
            float progress = 1.0f - k;
            float radius = RippleFX.RADIUS[i] + (RippleFX.RADIUS_END[i] - RippleFX.RADIUS[i]) * progress;
            float alpha = RippleFX.ALPHA[i] * k * k;
            if (alpha <= 0.004f || radius <= 1.0f) {
                continue;
            }
            sb.setColor(RippleFX.R[i], RippleFX.G[i], RippleFX.B[i], clamp01(alpha));
            if (type == RippleFX.RING) {
                drawTex(sb, TEX[ringTex], RippleFX.X[i], RippleFX.Y[i], radius * 2.0f, -progress * 40.0f);
            } else {
                drawTex(sb, TEX[0], RippleFX.X[i], RippleFX.Y[i], radius * 2.0f, 0.0f);
            }
        }
        sb.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        sb.setColor(Color.WHITE);
    }

    /** 调试面板文字（ASCII，保证任何语言环境下都有字形）。 */
    static void renderDebugOverlay(SpriteBatch sb, String text) {
        FontHelper.renderFontLeftTopAligned(sb, FontHelper.tipBodyFont, text,
                16.0f * Settings.scale, Settings.HEIGHT - 16.0f * Settings.scale, Color.WHITE);
    }

    /** 画一条细边框（设置面板里的预览舞台用）。 */
    static void drawFrame(SpriteBatch sb, float x, float y, float w, float h,
                          float r, float g, float b, float a) {
        ensureTextures();
        float t = Math.max(1.0f, 2.0f * Settings.scale);
        sb.setColor(r, g, b, a);
        sb.draw(pixel, x, y, w, t);
        sb.draw(pixel, x, y + h - t, w, t);
        sb.draw(pixel, x, y, t, h);
        sb.draw(pixel, x + w - t, y, t, h);
        sb.setColor(Color.WHITE);
    }

    /** 画一块半透明底色。 */
    static void drawRect(SpriteBatch sb, float x, float y, float w, float h,
                         float r, float g, float b, float a) {
        ensureTextures();
        sb.setColor(r, g, b, a);
        sb.draw(pixel, x, y, w, h);
        sb.setColor(Color.WHITE);
    }

    /** 以 (x, y) 为中心绘制一个可旋转的正方形贴图。 */
    private static void drawTex(SpriteBatch sb, Texture tex, float x, float y, float size, float rotation) {
        float half = size * 0.5f;
        sb.draw(tex, x - half, y - half, half, half, size, size,
                1.0f, 1.0f, rotation,
                0, 0, TEX_SIZE, TEX_SIZE, false, false);
    }

    /** 以 (cx, cy) 为中心绘制一个可旋转的矩形贴图（拉丝拖尾用）。 */
    private static void drawTexRect(SpriteBatch sb, Texture tex, float cx, float cy,
                                    float w, float h, float rotation) {
        float halfW = w * 0.5f;
        float halfH = h * 0.5f;
        sb.draw(tex, cx - halfW, cy - halfH, halfW, halfH, w, h,
                1.0f, 1.0f, rotation,
                0, 0, TEX_SIZE, TEX_SIZE, false, false);
    }

    /** 懒加载全部纹理：必须在 GL 线程内（渲染阶段）创建。 */
    private static void ensureTextures() {
        if (texturesReady) {
            return;
        }
        for (int i = 0; i < ParticleShape.CONCRETE.length; i++) {
            TEX[i] = buildTexture(ParticleShape.CONCRETE[i]);
        }
        Pixmap pm = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pm.setColor(1.0f, 1.0f, 1.0f, 1.0f);
        pm.fill();
        pixel = new Texture(pm);
        pm.dispose();
        texturesReady = true;
    }

    /** 用 Pixmap 现场生成一张样式纹理（抗锯齿边缘 + 亮的棱边 + 稍亮的中心）。 */
    private static Texture buildTexture(ParticleShape shape) {
        Pixmap pixmap = new Pixmap(TEX_SIZE, TEX_SIZE, Pixmap.Format.RGBA8888);
        pixmap.setBlending(Pixmap.Blending.None);
        float center = (TEX_SIZE - 1) * 0.5f;
        for (int py = 0; py < TEX_SIZE; py++) {
            // Pixmap 第 0 行对应贴图 v=0（屏幕下方），因此 py 增大即屏幕向上
            float ny = (py - center) / center;
            for (int px = 0; px < TEX_SIZE; px++) {
                float nx = (px - center) / center;
                pixmap.drawPixel(px, py, pixel(shape, nx, ny));
            }
        }
        Texture tex = new Texture(pixmap);
        tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pixmap.dispose();
        return tex;
    }

    /** 计算单个像素的 RGBA8888。 */
    private static int pixel(ParticleShape shape, float nx, float ny) {
        float dist = (float) Math.sqrt(nx * nx + ny * ny);
        if (shape == ParticleShape.GLOW) {
            if (dist > 1.0f) {
                return 0;
            }
            float falloff = 1.0f - dist;
            float halo = falloff * falloff * falloff;
            float core = Math.max(0.0f, 1.0f - dist * 2.2f);
            float alpha = Math.min(1.0f, halo * 0.85f + core * core);
            int a = (int) (alpha * 255.0f);
            int w = (int) (255.0f * (0.55f + 0.45f * core));
            return rgba(w, w, w, a);
        }

        float theta = MathUtils.atan2(ny, nx);
        if (theta < 0.0f) {
            theta += MathUtils.PI2;
        }

        if (shape == ParticleShape.RING) {
            float outer = 0.95f;
            float inner = 0.68f;
            float feather = 2.0f / TEX_SIZE * 1.6f;
            float cover = Math.min(clamp01((outer - dist) / feather), clamp01((dist - inner) / feather));
            if (cover <= 0.0f) {
                return 0;
            }
            int alpha = (int) (cover * 255.0f);
            float body = 0.85f + 0.15f * (1.0f - Math.min(1.0f, (dist - inner) / (outer - inner)));
            int w = (int) (255.0f * body);
            return rgba(w, w, w, alpha);
        }

        float edgeR;
        switch (shape) {
            case HEXAGON:
                edgeR = 0.94f * polygonRadius(theta, 6);
                break;
            case TRIANGLE:
                // 减去 90° 让三角形尖端朝上
                edgeR = 0.94f * polygonRadius(theta - MathUtils.PI / 2.0f, 3);
                break;
            case DIAMOND:
                edgeR = 0.96f * polygonRadius(theta, 4);
                break;
            case STAR:
            default:
                edgeR = starRadius(theta, 5, 0.42f, 0.96f);
                break;
        }
        float signed = edgeR - dist;

        float feather = 2.0f / TEX_SIZE * 1.6f;
        float cover = clamp01(signed / feather + 0.5f);
        if (cover <= 0.0f) {
            return 0;
        }
        // 棱边更亮 + 中心稍亮的体积感（对比度拉开，形状才看得清）
        float rim = clamp01(1.0f - signed / 0.09f);
        float body = 0.62f + 0.20f * (1.0f - dist / Math.max(0.001f, edgeR)) + 0.30f * rim;
        int alpha = (int) (cover * 255.0f);
        int w = (int) (255.0f * clamp01(body));
        return rgba(w, w, w, alpha);
    }

    /** 打包 RGBA8888 像素。 */
    private static int rgba(int r, int g, int b, int a) {
        return (r << 24) | (g << 16) | (b << 8) | a;
    }

    /** 正多边形径向支持函数：返回该角度上“中心到边”的距离（相对外接圆半径为 1）。 */
    private static float polygonRadius(float theta, int sides) {
        float sector = MathUtils.PI2 / sides;
        float phi = theta % sector - sector * 0.5f;
        return MathUtils.cos(MathUtils.PI / sides) / MathUtils.cos(phi);
    }

    /** 五角星径向支持函数：尖角处为 outer，凹谷处为 outer × inner。 */
    private static float starRadius(float theta, int points, float inner, float outer) {
        float sector = MathUtils.PI2 / points;
        float a = (theta % sector) / sector;
        float k = 1.0f - Math.abs(2.0f * a - 1.0f);
        k = (float) Math.pow(k, 1.5);
        return outer * (inner + (1.0f - inner) * k);
    }

    private static float clamp01(float v) {
        if (v < 0.0f) {
            return 0.0f;
        }
        return v > 1.0f ? 1.0f : v;
    }
}
