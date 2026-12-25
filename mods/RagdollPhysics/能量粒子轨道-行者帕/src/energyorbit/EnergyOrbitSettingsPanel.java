package energyorbit;

import basemod.BaseMod;
import basemod.IUIElement;
import basemod.ModLabel;
import basemod.ModLabeledToggleButton;
import basemod.ModPanel;
import basemod.ModToggleButton;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.Hitbox;
import com.megacrit.cardcrawl.helpers.input.InputHelper;
import java.util.function.Consumer;

/**
 * BaseMod 模组设置面板。
 *
 * <p>布局按<b>手机端</b>重新排布：面板背景在设计坐标里占 x∈[278,1642]、y∈[132,884]，
 * 左半区放参数、右半区放实时预览。每个可调项都有一整行空间：
 * 名称 → 当前值 → 两个大按钮（96×56 设计像素，手机上约 54×31 实际像素，
 * 比原版 {@code ModLabeledButton}（"-"/"+" 只有 30 像素宽）宽 3 倍），
 * 行间距 62 像素，绝不会互相压住。</p>
 *
 * <p>数值按钮上直接写增量（如 "-12" / "+12"），既能自解释，又顺带把按钮撑宽。</p>
 */
final class EnergyOrbitSettingsPanel {

    // ---------------- 设计坐标常量（未缩放，绘制时统一乘 Settings.scale） ----------------

    private static final float LABEL_X = 300.0f;
    private static final float VALUE_X = 620.0f;
    private static final float BTN_X = 700.0f;
    private static final float BTN_X2 = 830.0f;
    private static final float BTN_W = 96.0f;
    private static final float BTN_H = 56.0f;
    private static final float WIDE_W = 226.0f;

    private static final float ROW_0 = 742.0f;
    private static final float ROW_PITCH = 62.0f;

    private static final float TOGGLE_Y1 = 322.0f;
    private static final float TOGGLE_Y2 = 258.0f;
    private static final float TOGGLE_X2 = 640.0f;

    private static final float FOOTER_Y = 174.0f;

    private static final float PREVIEW_X = 980.0f;
    private static final float PREVIEW_Y = 292.0f;
    private static final float PREVIEW_W = 560.0f;
    private static final float PREVIEW_H = 468.0f;

    private static ModPanel panel = null;
    private static EnergyOrbitPreview preview = null;
    private static boolean registered = false;

    private EnergyOrbitSettingsPanel() {
    }

    /** 注册徽章 + 设置面板（只在 {@code receivePostInitialize} 调用一次）。 */
    static void register() {
        if (registered) {
            return;
        }
        try {
            panel = build();
            Texture badge = createBadge();
            BaseMod.registerModBadge(
                    badge,
                    EnergyOrbitL10n.t("能量粒子轨道", "Energy Orbit"),
                    "amethyst",
                    EnergyOrbitL10n.t("美化你的能量表现形式与交互。",
                            "Beautify how your energy looks and reacts."),
                    panel);
            registered = true;
        } catch (Throwable t) {
            panel = null;
        }
    }

    private static ModPanel build() {
        ModPanel p = new ModPanel();

        // ---------------- 标题与简介 ----------------
        p.addUIElement(new ModLabel(EnergyOrbitL10n.t("能量粒子轨道 · 设置", "Energy Orbit - Settings"),
                LABEL_X, 830.0f, Settings.GOLD_COLOR, FontHelper.buttonLabelFont, p, l -> {
        }));
        p.addUIElement(new ModLabel(EnergyOrbitL10n.t("美化你的能量表现形式与交互。",
                        "Beautify how your energy looks and reacts."),
                LABEL_X, 792.0f, Settings.CREAM_COLOR, FontHelper.buttonLabelFont, p, l -> {
        }));

        // ---------------- 亮度（只改光晕强度，不改颜色） ----------------
        row(p, 0, EnergyOrbitL10n.t("亮度", "Brightness"));
        final float[] bCache = {-1.0f};
        value(p, 0, l -> {
            if (Math.abs(EnergyOrbitConfig.brightness - bCache[0]) > 0.005f) {
                bCache[0] = EnergyOrbitConfig.brightness;
                l.text = fmt(EnergyOrbitConfig.brightness, 2);
            }
        });
        button(p, "-0.1", BTN_X, rowY(0), BTN_W, () -> {
            EnergyOrbitSettings.addBrightness(-0.1f);
            afterChange();
        });
        button(p, "+0.1", BTN_X2, rowY(0), BTN_W, () -> {
            EnergyOrbitSettings.addBrightness(0.1f);
            afterChange();
        });

        // ---------------- 颜色 ----------------
        row(p, 1, EnergyOrbitL10n.t("颜色", "Color"));
        final int[] paletteCache = {-1};
        value(p, 1, l -> {
            int ord = EnergyOrbitConfig.palette.ordinal();
            if (ord != paletteCache[0]) {
                paletteCache[0] = ord;
                l.text = EnergyOrbitConfig.palette.displayName();
            }
        });
        button(p, EnergyOrbitL10n.t("切换", "Cycle"), BTN_X, rowY(1), WIDE_W, () -> {
            EnergyOrbitConfig.palette = EnergyOrbitConfig.palette.next();
            afterChange();
        });

        // ---------------- 几何样式 ----------------
        row(p, 2, EnergyOrbitL10n.t("样式", "Shape"));
        final int[] shapeCache = {-1};
        value(p, 2, l -> {
            int ord = EnergyOrbitConfig.shape.ordinal();
            if (ord != shapeCache[0]) {
                shapeCache[0] = ord;
                l.text = EnergyOrbitConfig.shape.displayName();
            }
        });
        button(p, EnergyOrbitL10n.t("切换", "Cycle"), BTN_X, rowY(2), WIDE_W, () -> {
            EnergyOrbitConfig.shape = EnergyOrbitConfig.shape.next();
            afterChange();
        });

        // ---------------- 尺寸 ----------------
        row(p, 3, EnergyOrbitL10n.t("尺寸", "Size"));
        final float[] sizeCache = {-1.0f};
        value(p, 3, l -> {
            if (Math.abs(EnergyOrbitConfig.particleSize - sizeCache[0]) > 0.05f) {
                sizeCache[0] = EnergyOrbitConfig.particleSize;
                l.text = fmt(EnergyOrbitConfig.particleSize, 0);
            }
        });
        button(p, "-4", BTN_X, rowY(3), BTN_W, () -> {
            EnergyOrbitSettings.addSize(-4.0f);
            afterChange();
        });
        button(p, "+4", BTN_X2, rowY(3), BTN_W, () -> {
            EnergyOrbitSettings.addSize(4.0f);
            afterChange();
        });

        // ---------------- 轨道半径（粒子绕玩家转的悬浮半径） ----------------
        row(p, 4, EnergyOrbitL10n.t("轨道半径", "Orbit radius"));
        final float[] radiusCache = {-1.0f};
        value(p, 4, l -> {
            if (Math.abs(EnergyOrbitConfig.orbitRadius - radiusCache[0]) > 0.05f) {
                radiusCache[0] = EnergyOrbitConfig.orbitRadius;
                l.text = fmt(EnergyOrbitConfig.orbitRadius, 0);
            }
        });
        button(p, "-12", BTN_X, rowY(4), BTN_W, () -> {
            EnergyOrbitSettings.addOrbitRadius(-12.0f);
            afterChange();
        });
        button(p, "+12", BTN_X2, rowY(4), BTN_W, () -> {
            EnergyOrbitSettings.addOrbitRadius(12.0f);
            afterChange();
        });

        // ---------------- 拖尾宽度 ----------------
        row(p, 5, EnergyOrbitL10n.t("拖尾宽度", "Trail width"));
        final float[] twCache = {-1.0f};
        value(p, 5, l -> {
            if (Math.abs(EnergyOrbitConfig.trailWidth - twCache[0]) > 0.005f) {
                twCache[0] = EnergyOrbitConfig.trailWidth;
                l.text = fmt(EnergyOrbitConfig.trailWidth, 2);
            }
        });
        button(p, "-0.1", BTN_X, rowY(5), BTN_W, () -> {
            EnergyOrbitSettings.addTrailWidth(-0.1f);
            afterChange();
        });
        button(p, "+0.1", BTN_X2, rowY(5), BTN_W, () -> {
            EnergyOrbitSettings.addTrailWidth(0.1f);
            afterChange();
        });

        // ---------------- 拖尾长度 ----------------
        row(p, 6, EnergyOrbitL10n.t("拖尾长度", "Trail length"));
        final float[] tlCache = {-1.0f};
        value(p, 6, l -> {
            if (Math.abs(EnergyOrbitConfig.trailLength - tlCache[0]) > 0.05f) {
                tlCache[0] = EnergyOrbitConfig.trailLength;
                l.text = fmt(EnergyOrbitConfig.trailLength, 1);
            }
        });
        button(p, "-0.5", BTN_X, rowY(6), BTN_W, () -> {
            EnergyOrbitSettings.addTrailLength(-0.5f);
            afterChange();
        });
        button(p, "+0.5", BTN_X2, rowY(6), BTN_W, () -> {
            EnergyOrbitSettings.addTrailLength(0.5f);
            afterChange();
        });

        // ---------------- 两列开关（不再挤成一竖排） ----------------
        final ModLabeledToggleButton[] toggles = new ModLabeledToggleButton[4];

        toggles[0] = toggle(p, EnergyOrbitL10n.t("拖尾 Trails", "Trails"), LABEL_X, TOGGLE_Y1,
                EnergyOrbitConfig.trailEnabled, t -> {
                    EnergyOrbitConfig.trailEnabled = t.enabled;
                    afterChange();
                });
        toggles[1] = toggle(p, EnergyOrbitL10n.t("指针引力 Gravity", "Gravity"), TOGGLE_X2, TOGGLE_Y1,
                EnergyOrbitConfig.interactionEnabled, t -> {
                    EnergyOrbitConfig.interactionEnabled = t.enabled;
                    afterChange();
                });
        toggles[2] = toggle(p, EnergyOrbitL10n.t("启用特效 Enabled", "Enabled"), LABEL_X, TOGGLE_Y2,
                EnergyOrbitConfig.enabled, t -> {
                    EnergyOrbitConfig.enabled = t.enabled;
                    afterChange();
                });
        toggles[3] = toggle(p, EnergyOrbitL10n.t("调试面板 Debug", "Debug"), TOGGLE_X2, TOGGLE_Y2,
                EnergyOrbitConfig.debugOverlay, t -> {
                    EnergyOrbitConfig.debugOverlay = t.enabled;
                    afterChange();
                });

        // ---------------- 实时交互预览 ----------------
        p.addUIElement(new ModLabel(EnergyOrbitL10n.t("实时预览", "Live preview"),
                PREVIEW_X, PREVIEW_Y + PREVIEW_H + 16.0f, Settings.GOLD_COLOR,
                FontHelper.buttonLabelFont, p, l -> {
        }));
        preview = new EnergyOrbitPreview(PREVIEW_X, PREVIEW_Y, PREVIEW_W, PREVIEW_H);
        p.addUIElement(preview);

        // 预览下方的实时参数摘要：随时能看到半径 / 尺寸 / 拖尾的真实数值
        p.addUIElement(new ModLabel("", PREVIEW_X, PREVIEW_Y - 34.0f, Settings.CREAM_COLOR,
                FontHelper.buttonLabelFont, p, new Consumer<ModLabel>() {
            private String cache = "";

            @Override
            public void accept(ModLabel l) {
                String s = EnergyOrbitL10n.t("半径 ", "R ")
                        + fmt(EnergyOrbitConfig.orbitRadius, 0)
                        + EnergyOrbitL10n.t(" · 尺寸 ", " · size ")
                        + fmt(EnergyOrbitConfig.particleSize, 0)
                        + EnergyOrbitL10n.t(" · 拖尾 ", " · trail ")
                        + fmt(EnergyOrbitConfig.trailLength, 1);
                if (!s.equals(cache)) {
                    cache = s;
                    l.text = s;
                }
            }
        }));

        // ---------------- 底部按钮 ----------------
        button(p, EnergyOrbitL10n.t("恢复默认", "Reset"), LABEL_X, FOOTER_Y, 200.0f, () -> {
            EnergyOrbitSettings.resetToDefaults();
            // 开关不会自己读配置，这里把显示状态同步回来
            toggles[0].toggle.enabled = EnergyOrbitConfig.trailEnabled;
            toggles[1].toggle.enabled = EnergyOrbitConfig.interactionEnabled;
            toggles[2].toggle.enabled = EnergyOrbitConfig.enabled;
            toggles[3].toggle.enabled = EnergyOrbitConfig.debugOverlay;
            afterChange();
        });
        button(p, EnergyOrbitL10n.t("完成", "Done"), 760.0f, FOOTER_Y, 200.0f,
                () -> BaseMod.modSettingsUp = false);

        return p;
    }

    // ---------------- 布局小工具 ----------------

    private static float rowY(int index) {
        return ROW_0 - index * ROW_PITCH;
    }

    private static void row(ModPanel p, int index, String text) {
        float y = rowY(index);
        p.addUIElement(new ModLabel(text, LABEL_X, y, Color.WHITE, FontHelper.buttonLabelFont, p, l -> {
        }));
    }

    private static void value(ModPanel p, int index, Consumer<ModLabel> updater) {
        ModLabel l = new ModLabel("", VALUE_X, rowY(index), Settings.CREAM_COLOR,
                FontHelper.buttonLabelFont, p, updater);
        p.addUIElement(l);
    }

    private static void button(ModPanel p, String label, float x, float y, float w, Runnable action) {
        p.addUIElement(new BigButton(label, x, y - 16.0f, w, BTN_H, action));
    }

    private static ModLabeledToggleButton toggle(ModPanel p, String text, float x, float y,
                                                 boolean initial, Consumer<ModToggleButton> onChange) {
        ModLabeledToggleButton t = new ModLabeledToggleButton(text, x, y, Color.WHITE,
                FontHelper.buttonLabelFont, initial, p, l -> {
        }, onChange);
        p.addUIElement(t);
        return t;
    }

    /** 任何设置改动后：立刻作用到现有粒子 + 刷新预览 + 落盘。 */
    private static void afterChange() {
        EnergyOrbitSystem.get().applySettings();
        if (preview != null) {
            preview.refreshLook();
        }
        EnergyOrbitSettings.save();
    }

    /**
     * 手机端友好的大按钮：96×56（可放宽）设计像素的实心块 + 描边 + 居中文字。
     *
     * <p>BaseMod 自带的 {@code ModLabeledButton} 高度固定、宽度由文字决定，
     * "-"/"+" 在手机上只有二十来个像素宽，很难点。这里用 {@link Hitbox} 直接给定
     * 完整矩形命中区，触摸与鼠标都可用。</p>
     */
    private static final class BigButton implements IUIElement {

        private final String label;
        private final float designW;
        private final float designH;
        private final Runnable action;
        private final Hitbox hb;

        private float x;
        private float y;
        private float w;
        private float h;
        private float hover = 0.0f;

        BigButton(String label, float designX, float designY, float designW, float designH, Runnable action) {
            this.label = label;
            this.designW = designW;
            this.designH = designH;
            this.action = action;
            this.x = designX * Settings.scale;
            this.y = designY * Settings.scale;
            this.w = designW * Settings.scale;
            this.h = designH * Settings.scale;
            this.hb = new Hitbox(this.x, this.y, this.w, this.h);
        }

        @Override
        public void update() {
            hb.update();
            float target = hb.hovered ? 1.0f : 0.0f;
            hover += (target - hover) * 0.25f;
            if (hb.hovered && InputHelper.justClickedLeft) {
                hb.clickStarted = true;
            }
            if (hb.clicked) {
                hb.clicked = false;
                CardCrawlGame.sound.playA("UI_CLICK_1", -0.1f);
                action.run();
            }
        }

        @Override
        public void render(SpriteBatch sb) {
            ParticleRenderer.drawRect(sb, x, y, w, h,
                    0.05f + 0.05f * hover, 0.14f + 0.12f * hover, 0.24f + 0.18f * hover, 0.92f);
            ParticleRenderer.drawFrame(sb, x, y, w, h,
                    0.42f, 0.82f + 0.18f * hover, 1.0f, 0.45f + 0.45f * hover);
            FontHelper.renderFontCentered(sb, FontHelper.buttonLabelFont, label,
                    x + w * 0.5f, y + h * 0.5f + 2.0f,
                    hb.hovered ? Color.WHITE : Settings.CREAM_COLOR);
        }

        @Override
        public int renderLayer() {
            return 1;
        }

        @Override
        public int updateOrder() {
            return 1;
        }

        @Override
        public void set(float xPos, float yPos) {
            x = xPos * Settings.scale;
            y = yPos * Settings.scale;
            hb.move(x + w * 0.5f, y + h * 0.5f);
            hb.resize(w, h);
        }

        @Override
        public void setX(float xPos) {
            x = xPos * Settings.scale;
            hb.move(x + w * 0.5f, y + h * 0.5f);
        }

        @Override
        public void setY(float yPos) {
            y = yPos * Settings.scale;
            hb.move(x + w * 0.5f, y + h * 0.5f);
        }

        @Override
        public float getX() {
            return x / Settings.scale;
        }

        @Override
        public float getY() {
            return y / Settings.scale;
        }
    }

    /** 轻量小数格式化（只在数值变化时调用）。 */
    private static String fmt(float v, int decimals) {
        int scale = 1;
        for (int i = 0; i < decimals; i++) {
            scale *= 10;
        }
        int q = MathUtils.round(v * scale);
        if (decimals <= 0) {
            return Integer.toString(q);
        }
        StringBuilder sb = new StringBuilder(8);
        if (q < 0) {
            sb.append('-');
            q = -q;
        }
        sb.append(q / scale).append('.');
        int frac = q % scale;
        int divisor = scale / 10;
        while (divisor > 0) {
            sb.append((char) ('0' + (frac / divisor) % 10));
            divisor /= 10;
        }
        return sb.toString();
    }

    /** 运行时生成模组徽章（64×64，青色六边形 + 柔和光晕）。 */
    private static Texture createBadge() {
        int size = 64;
        Pixmap pm = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        pm.setBlending(Pixmap.Blending.None);
        float c = (size - 1) * 0.5f;
        float sector = MathUtils.PI2 / 6.0f;
        for (int y = 0; y < size; y++) {
            float ny = (y - c) / c;
            for (int x = 0; x < size; x++) {
                float nx = (x - c) / c;
                float d = (float) Math.sqrt(nx * nx + ny * ny);
                float theta = MathUtils.atan2(ny, nx);
                if (theta < 0.0f) {
                    theta += MathUtils.PI2;
                }
                float phi = theta % sector - sector * 0.5f;
                float edge = 0.84f * (MathUtils.cos(MathUtils.PI / 6.0f) / MathUtils.cos(phi));
                float hex = clamp01((edge - d) / 0.10f + 0.5f);
                float glow = Math.max(0.0f, 1.0f - d);
                glow = glow * glow * 0.45f;
                float a = Math.min(1.0f, hex + glow);
                if (a <= 0.0f) {
                    pm.drawPixel(x, y, 0);
                    continue;
                }
                float core = Math.max(0.0f, 1.0f - d * 1.8f);
                int r = (int) (110 + 145 * core);
                int g = (int) (200 + 55 * core);
                int b = 255;
                int alpha = (int) (a * 255.0f);
                pm.drawPixel(x, y, (r << 24) | (g << 16) | (b << 8) | alpha);
            }
        }
        Texture tex = new Texture(pm);
        tex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pm.dispose();
        return tex;
    }

    private static float clamp01(float v) {
        if (v < 0.0f) {
            return 0.0f;
        }
        return v > 1.0f ? 1.0f : v;
    }
}
