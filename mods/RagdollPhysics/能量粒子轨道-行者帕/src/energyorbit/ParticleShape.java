package energyorbit;

/**
 * 粒子的几何样式。
 *
 * <p>每种样式都对应一张运行时用 {@link com.badlogic.gdx.graphics.Pixmap} 现场生成的纹理
 * （见 {@link ParticleRenderer}），因此模组不携带任何图片资源。</p>
 *
 * <p>{@link #MIXED} 表示“混合”：每个粒子在生成时按自己的随机数挑一个具体样式，
 * 让能量团看起来像不同形状的能量结晶，而不是清一色的光点。</p>
 */
public enum ParticleShape {
    /** 柔和光晕（最轻，性能最好）。 */
    GLOW,
    /** 六边形晶体。 */
    HEXAGON,
    /** 三角形。 */
    TRIANGLE,
    /** 菱形。 */
    DIAMOND,
    /** 五角星芒。 */
    STAR,
    /** 空心圆环。 */
    RING,
    /** 以上具体样式的混合。 */
    MIXED;

    /** 缓存的枚举数组，避免 values() 每次都克隆数组。 */
    private static final ParticleShape[] ALL = values();

    /** 除 MIXED 之外的具体样式，顺序与渲染器的纹理数组下标一一对应。 */
    static final ParticleShape[] CONCRETE = {GLOW, HEXAGON, TRIANGLE, DIAMOND, STAR, RING};

    /**
     * 求出粒子真正要绘制的具体样式。
     *
     * @param roll 0~1 的随机数（MIXED 时用来挑选具体样式）
     */
    ParticleShape resolve(float roll) {
        if (this != MIXED) {
            return this;
        }
        int i = (int) (roll * CONCRETE.length);
        if (i < 0) {
            i = 0;
        } else if (i >= CONCRETE.length) {
            i = CONCRETE.length - 1;
        }
        return CONCRETE[i];
    }

    /** 具体样式在纹理数组中的下标（MIXED 按 GLOW 处理）。 */
    int textureIndex() {
        if (this == MIXED) {
            return 0;
        }
        for (int i = 0; i < CONCRETE.length; i++) {
            if (CONCRETE[i] == this) {
                return i;
            }
        }
        return 0;
    }

    /** 循环切换到下一个样式（设置面板的按钮用）。 */
    ParticleShape next() {
        return ALL[(ordinal() + 1) % ALL.length];
    }

    /** 设置面板显示名（随游戏语言切换）。 */
    String displayName() {
        switch (this) {
            case GLOW:
                return EnergyOrbitL10n.t("光晕", "Glow");
            case HEXAGON:
                return EnergyOrbitL10n.t("六边形", "Hexagon");
            case TRIANGLE:
                return EnergyOrbitL10n.t("三角形", "Triangle");
            case DIAMOND:
                return EnergyOrbitL10n.t("菱形", "Diamond");
            case STAR:
                return EnergyOrbitL10n.t("星芒", "Star");
            case RING:
                return EnergyOrbitL10n.t("圆环", "Ring");
            case MIXED:
            default:
                return EnergyOrbitL10n.t("混合", "Mixed");
        }
    }

    /** 从存档字符串解析，非法值回退到 {@link #MIXED}。 */
    static ParticleShape parse(String name) {
        for (ParticleShape s : ALL) {
            if (s.name().equals(name)) {
                return s;
            }
        }
        return MIXED;
    }
}
