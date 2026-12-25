package energyorbit;

/**
 * 粒子配色方案。
 *
 * <p>每种方案给出两个端点色，粒子按自己的随机系数 {@code tintT} 在两端之间插值，
 * 因此同屏粒子会有自然的色彩层次；{@link #RAINBOW} 则按色相环取色。</p>
 *
 * <p>所有取色方法都写入调用方传入的 {@code float[3]}，运行期不产生任何临时对象。</p>
 */
public enum ParticlePalette {
    /** 青蓝（默认，最接近原版能量数字的颜色）。 */
    CYAN(0.22f, 0.62f, 1.00f, 0.64f, 0.97f, 1.00f),
    /** 蓝紫。 */
    AZURE_VIOLET(0.36f, 0.50f, 1.00f, 0.80f, 0.44f, 1.00f),
    /** 金色。 */
    GOLD(1.00f, 0.88f, 0.38f, 1.00f, 0.56f, 0.14f),
    /** 翠绿青。 */
    EMERALD(0.34f, 1.00f, 0.62f, 0.12f, 0.86f, 0.96f),
    /** 绯红。 */
    CRIMSON(1.00f, 0.34f, 0.44f, 1.00f, 0.70f, 0.34f),
    /** 彩虹（按色相环，会随粒子随机系数取不同色相）。 */
    RAINBOW(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f);

    private static final ParticlePalette[] ALL = values();

    /** 端点色 A。 */
    private final float ar;
    private final float ag;
    private final float ab;
    /** 端点色 B。 */
    private final float br;
    private final float bg;
    private final float bb;

    ParticlePalette(float ar, float ag, float ab, float br, float bg, float bb) {
        this.ar = ar;
        this.ag = ag;
        this.ab = ab;
        this.br = br;
        this.bg = bg;
        this.bb = bb;
    }

    /**
     * 取一个粒子的底色。
     *
     * @param t   0~1 的逐粒子随机系数
     * @param out 长度至少 3 的输出数组（复用，避免分配）
     */
    void rgbAt(float t, float[] out) {
        if (t < 0.0f) {
            t = 0.0f;
        } else if (t > 1.0f) {
            t = 1.0f;
        }
        if (this == RAINBOW) {
            hsvToRgb(t, 0.55f, 1.0f, out);
            return;
        }
        out[0] = ar + (br - ar) * t;
        out[1] = ag + (bg - ag) * t;
        out[2] = ab + (bb - ab) * t;
    }

    /** 循环切换到下一个配色（设置面板的按钮用）。 */
    ParticlePalette next() {
        return ALL[(ordinal() + 1) % ALL.length];
    }

    /** 设置面板显示名（随游戏语言切换）。 */
    String displayName() {
        switch (this) {
            case CYAN:
                return EnergyOrbitL10n.t("青蓝", "Cyan");
            case AZURE_VIOLET:
                return EnergyOrbitL10n.t("蓝紫", "Violet");
            case GOLD:
                return EnergyOrbitL10n.t("金色", "Gold");
            case EMERALD:
                return EnergyOrbitL10n.t("翠绿", "Emerald");
            case CRIMSON:
                return EnergyOrbitL10n.t("绯红", "Crimson");
            case RAINBOW:
            default:
                return EnergyOrbitL10n.t("彩虹", "Rainbow");
        }
    }

    /** 从存档字符串解析，非法值回退到 {@link #CYAN}。 */
    static ParticlePalette parse(String name) {
        for (ParticlePalette p : ALL) {
            if (p.name().equals(name)) {
                return p;
            }
        }
        return CYAN;
    }

    /** 无分配的 HSV → RGB 转换。 */
    private static void hsvToRgb(float h, float s, float v, float[] out) {
        float hue = (h - (float) Math.floor(h)) * 6.0f;
        int i = (int) hue;
        float f = hue - i;
        float p = v * (1.0f - s);
        float q = v * (1.0f - s * f);
        float t = v * (1.0f - s * (1.0f - f));
        switch (i % 6) {
            case 0:
                out[0] = v;
                out[1] = t;
                out[2] = p;
                break;
            case 1:
                out[0] = q;
                out[1] = v;
                out[2] = p;
                break;
            case 2:
                out[0] = p;
                out[1] = v;
                out[2] = t;
                break;
            case 3:
                out[0] = p;
                out[1] = q;
                out[2] = v;
                break;
            case 4:
                out[0] = t;
                out[1] = p;
                out[2] = v;
                break;
            default:
                out[0] = v;
                out[1] = p;
                out[2] = q;
                break;
        }
    }
}
