package energyorbit;

import com.evacipated.cardcrawl.modthespire.lib.SpireConfig;

import java.util.Properties;

/**
 * 模组设置的持久化。
 *
 * <p>用 ModTheSpire 自带的 {@link SpireConfig}（写 {@code prefs/EnergyOrbitMod.properties}）：
 * 这是 StS 模组生态里最通用的存档方式，桌面与 Android 端都由 MTS 直接落盘，
 * 不依赖 libgdx 的 {@code Preferences} 实现（部分运行环境不支持或写不进去，
 * 会导致设置每次启动都回到默认值）。</p>
 *
 * <p>构造时把全部键的默认值塞进 {@link Properties}，因此读取时不会出现“键不存在”的异常，
 * 也保证首次启动即为默认外观。只有“玩家可调项”会被保存，手感参数仍由
 * {@link EnergyOrbitConfig} 的默认值决定。</p>
 */
final class EnergyOrbitSettings {

    /** 模组 ID 目录名（不要与其他模组重名）。 */
    private static final String MOD_ID = "EnergyOrbitMod";
    /** 配置文件名（实际落盘为 prefs/EnergyOrbitMod/settings.properties）。 */
    private static final String FILE_NAME = "settings";

    private static final String K_ENABLED = "enabled";
    private static final String K_DEBUG = "debugOverlay";
    private static final String K_BRIGHTNESS = "brightness";
    private static final String K_SIZE = "particleSize";
    private static final String K_ORBIT_RADIUS = "orbitRadius";
    private static final String K_PALETTE = "palette";
    private static final String K_SHAPE = "shape";
    private static final String K_INTERACTION = "interaction";
    private static final String K_MAX = "maxParticles";
    private static final String K_TRAIL = "trailEnabled";
    private static final String K_TRAIL_WIDTH = "trailWidth";
    private static final String K_TRAIL_LENGTH = "trailLength";

    /** 惰性创建并复用，避免每次改动都读盘。 */
    private static SpireConfig config = null;

    private EnergyOrbitSettings() {
    }

    /** 取得（必要时创建并读取）配置文件；失败返回 null，调用方按默认值处理。 */
    private static SpireConfig config() {
        if (config != null) {
            return config;
        }
        try {
            Properties defaults = new Properties();
            defaults.setProperty(K_ENABLED, String.valueOf(EnergyOrbitConfig.DEFAULT_ENABLED));
            defaults.setProperty(K_DEBUG, String.valueOf(EnergyOrbitConfig.DEFAULT_DEBUG_OVERLAY));
            defaults.setProperty(K_BRIGHTNESS, String.valueOf(EnergyOrbitConfig.DEFAULT_BRIGHTNESS));
            defaults.setProperty(K_SIZE, String.valueOf(EnergyOrbitConfig.DEFAULT_SIZE));
            defaults.setProperty(K_ORBIT_RADIUS, String.valueOf(EnergyOrbitConfig.DEFAULT_ORBIT_RADIUS));
            defaults.setProperty(K_PALETTE, EnergyOrbitConfig.DEFAULT_PALETTE.name());
            defaults.setProperty(K_SHAPE, EnergyOrbitConfig.DEFAULT_SHAPE.name());
            defaults.setProperty(K_INTERACTION, String.valueOf(EnergyOrbitConfig.DEFAULT_INTERACTION));
            defaults.setProperty(K_MAX, String.valueOf(EnergyOrbitConfig.DEFAULT_MAX_PARTICLES));
            defaults.setProperty(K_TRAIL, String.valueOf(EnergyOrbitConfig.DEFAULT_TRAIL));
            defaults.setProperty(K_TRAIL_WIDTH, String.valueOf(EnergyOrbitConfig.DEFAULT_TRAIL_WIDTH));
            defaults.setProperty(K_TRAIL_LENGTH, String.valueOf(EnergyOrbitConfig.DEFAULT_TRAIL_LENGTH));
            config = new SpireConfig(MOD_ID, FILE_NAME, defaults);
            config.load();
            return config;
        } catch (Throwable t) {
            // 配置文件不可用时不影响游戏，静默退回默认值
            return null;
        }
    }

    /** 读取存档并写回 {@link EnergyOrbitConfig}。 */
    static void load() {
        try {
            SpireConfig c = config();
            if (c == null) {
                return;
            }
            EnergyOrbitConfig.enabled = c.getBool(K_ENABLED);
            EnergyOrbitConfig.debugOverlay = c.getBool(K_DEBUG);
            EnergyOrbitConfig.brightness = clamp(c.getFloat(K_BRIGHTNESS),
                    EnergyOrbitConfig.MIN_BRIGHTNESS, EnergyOrbitConfig.MAX_BRIGHTNESS);
            EnergyOrbitConfig.particleSize = clamp(c.getFloat(K_SIZE),
                    EnergyOrbitConfig.MIN_SIZE, EnergyOrbitConfig.MAX_SIZE);
            EnergyOrbitConfig.orbitRadius = clamp(c.getFloat(K_ORBIT_RADIUS),
                    EnergyOrbitConfig.MIN_ORBIT_RADIUS, EnergyOrbitConfig.MAX_ORBIT_RADIUS);
            EnergyOrbitConfig.palette = ParticlePalette.parse(c.getString(K_PALETTE));
            EnergyOrbitConfig.shape = ParticleShape.parse(c.getString(K_SHAPE));
            EnergyOrbitConfig.interactionEnabled = c.getBool(K_INTERACTION);
            EnergyOrbitConfig.maxParticles = clamp(c.getInt(K_MAX), 4, EnergyOrbitSystem.POOL_SIZE);
            EnergyOrbitConfig.trailEnabled = c.getBool(K_TRAIL);
            EnergyOrbitConfig.trailWidth = clamp(c.getFloat(K_TRAIL_WIDTH),
                    EnergyOrbitConfig.MIN_TRAIL_WIDTH, EnergyOrbitConfig.MAX_TRAIL_WIDTH);
            EnergyOrbitConfig.trailLength = clamp(c.getFloat(K_TRAIL_LENGTH),
                    EnergyOrbitConfig.MIN_TRAIL_LENGTH, EnergyOrbitConfig.MAX_TRAIL_LENGTH);
        } catch (Throwable t) {
            // 读档失败不影响游戏，保持默认值
        }
    }

    /** 保存当前配置（每次改动后立即调用，确保退出游戏也不丢）。 */
    static void save() {
        try {
            SpireConfig c = config();
            if (c == null) {
                return;
            }
            c.setBool(K_ENABLED, EnergyOrbitConfig.enabled);
            c.setBool(K_DEBUG, EnergyOrbitConfig.debugOverlay);
            c.setFloat(K_BRIGHTNESS, EnergyOrbitConfig.brightness);
            c.setFloat(K_SIZE, EnergyOrbitConfig.particleSize);
            c.setFloat(K_ORBIT_RADIUS, EnergyOrbitConfig.orbitRadius);
            c.setString(K_PALETTE, EnergyOrbitConfig.palette.name());
            c.setString(K_SHAPE, EnergyOrbitConfig.shape.name());
            c.setBool(K_INTERACTION, EnergyOrbitConfig.interactionEnabled);
            c.setInt(K_MAX, EnergyOrbitConfig.maxParticles);
            c.setBool(K_TRAIL, EnergyOrbitConfig.trailEnabled);
            c.setFloat(K_TRAIL_WIDTH, EnergyOrbitConfig.trailWidth);
            c.setFloat(K_TRAIL_LENGTH, EnergyOrbitConfig.trailLength);
            c.save();
        } catch (Throwable t) {
            // 存档失败也不应打断游戏
        }
    }

    /** 恢复默认外观，并立即落盘。 */
    static void resetToDefaults() {
        EnergyOrbitConfig.enabled = EnergyOrbitConfig.DEFAULT_ENABLED;
        EnergyOrbitConfig.debugOverlay = EnergyOrbitConfig.DEFAULT_DEBUG_OVERLAY;
        EnergyOrbitConfig.brightness = EnergyOrbitConfig.DEFAULT_BRIGHTNESS;
        EnergyOrbitConfig.particleSize = EnergyOrbitConfig.DEFAULT_SIZE;
        EnergyOrbitConfig.orbitRadius = EnergyOrbitConfig.DEFAULT_ORBIT_RADIUS;
        EnergyOrbitConfig.palette = EnergyOrbitConfig.DEFAULT_PALETTE;
        EnergyOrbitConfig.shape = EnergyOrbitConfig.DEFAULT_SHAPE;
        EnergyOrbitConfig.interactionEnabled = EnergyOrbitConfig.DEFAULT_INTERACTION;
        EnergyOrbitConfig.maxParticles = EnergyOrbitConfig.DEFAULT_MAX_PARTICLES;
        EnergyOrbitConfig.trailEnabled = EnergyOrbitConfig.DEFAULT_TRAIL;
        EnergyOrbitConfig.trailWidth = EnergyOrbitConfig.DEFAULT_TRAIL_WIDTH;
        EnergyOrbitConfig.trailLength = EnergyOrbitConfig.DEFAULT_TRAIL_LENGTH;
        EnergyOrbitSystem.get().applySettings();
        save();
    }

    /** 修改亮度并夹紧到合法范围。 */
    static void addBrightness(float delta) {
        EnergyOrbitConfig.brightness = clamp(EnergyOrbitConfig.brightness + delta,
                EnergyOrbitConfig.MIN_BRIGHTNESS, EnergyOrbitConfig.MAX_BRIGHTNESS);
    }

    /** 修改粒子尺寸并夹紧到合法范围。 */
    static void addSize(float delta) {
        EnergyOrbitConfig.particleSize = clamp(EnergyOrbitConfig.particleSize + delta,
                EnergyOrbitConfig.MIN_SIZE, EnergyOrbitConfig.MAX_SIZE);
    }

    /** 修改轨道半径并夹紧到合法范围。 */
    static void addOrbitRadius(float delta) {
        EnergyOrbitConfig.orbitRadius = clamp(EnergyOrbitConfig.orbitRadius + delta,
                EnergyOrbitConfig.MIN_ORBIT_RADIUS, EnergyOrbitConfig.MAX_ORBIT_RADIUS);
    }

    /** 修改拖尾宽度并夹紧到合法范围。 */
    static void addTrailWidth(float delta) {
        EnergyOrbitConfig.trailWidth = clamp(EnergyOrbitConfig.trailWidth + delta,
                EnergyOrbitConfig.MIN_TRAIL_WIDTH, EnergyOrbitConfig.MAX_TRAIL_WIDTH);
    }

    /** 修改拖尾长度并夹紧到合法范围。 */
    static void addTrailLength(float delta) {
        EnergyOrbitConfig.trailLength = clamp(EnergyOrbitConfig.trailLength + delta,
                EnergyOrbitConfig.MIN_TRAIL_LENGTH, EnergyOrbitConfig.MAX_TRAIL_LENGTH);
    }

    private static float clamp(float v, float min, float max) {
        if (v < min) {
            return min;
        }
        return v > max ? max : v;
    }

    private static int clamp(int v, int min, int max) {
        if (v < min) {
            return min;
        }
        return v > max ? max : v;
    }
}
