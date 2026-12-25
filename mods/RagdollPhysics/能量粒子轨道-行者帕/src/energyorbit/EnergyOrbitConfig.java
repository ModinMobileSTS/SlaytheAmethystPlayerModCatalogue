package energyorbit;

/**
 * 能量粒子系统的全部可调参数与调试开关。
 *
 * <p>长度类参数使用“未缩放的世界单位”，实际使用时统一乘
 * {@link com.megacrit.cardcrawl.core.Settings#scale} 来适配分辨率；
 * 刚度、阻尼、时长、角速度等参数无量纲，直接使用。</p>
 *
 * <p>玩家可调项（启用 / 亮度 / 尺寸 / 轨道半径 / 颜色 / 样式 / 拖尾宽长 / 指针引力 / 调试）
 * 由 {@link EnergyOrbitSettings} 通过 BaseMod 模组设置面板读写并持久化；
 * 其余手感参数可直接改这里的默认值。</p>
 */
public final class EnergyOrbitConfig {

    private EnergyOrbitConfig() {
        // 纯静态配置类
    }

    // ---------------- 默认值（供设置面板“恢复默认”使用） ----------------

    public static final boolean DEFAULT_ENABLED = true;
    public static final boolean DEFAULT_DEBUG_OVERLAY = false;
    public static final float DEFAULT_BRIGHTNESS = 1.0f;
    public static final float DEFAULT_SIZE = 46.0f;
    public static final float DEFAULT_ORBIT_RADIUS = 118.0f;
    public static final boolean DEFAULT_TRAIL = true;
    public static final float DEFAULT_TRAIL_WIDTH = 0.50f;
    public static final float DEFAULT_TRAIL_LENGTH = 2.60f;
    public static final ParticlePalette DEFAULT_PALETTE = ParticlePalette.CYAN;
    public static final ParticleShape DEFAULT_SHAPE = ParticleShape.MIXED;
    public static final boolean DEFAULT_INTERACTION = true;
    public static final int DEFAULT_MAX_PARTICLES = 50;

    public static final float MIN_BRIGHTNESS = 0.30f;
    public static final float MAX_BRIGHTNESS = 2.20f;
    public static final float MIN_SIZE = 24.0f;
    public static final float MAX_SIZE = 92.0f;
    public static final float MIN_ORBIT_RADIUS = 70.0f;
    public static final float MAX_ORBIT_RADIUS = 240.0f;
    public static final float MIN_TRAIL_WIDTH = 0.15f;
    public static final float MAX_TRAIL_WIDTH = 1.30f;
    public static final float MIN_TRAIL_LENGTH = 0.0f;
    public static final float MAX_TRAIL_LENGTH = 9.0f;

    // ---------------- 总开关 ----------------

    /** 功能总开关：关闭后不更新、不渲染，也不保留任何粒子状态。 */
    public static boolean enabled = DEFAULT_ENABLED;
    /** 调试面板开关：显示粒子数量、状态机状态、FPS 与模拟耗时。 */
    public static boolean debugOverlay = DEFAULT_DEBUG_OVERLAY;
    /** 桌面端 F2 切换调试面板；移动端请用设置面板里的开关。 */
    public static boolean debugKeyToggle = true;
    /** 同时存在的粒子上限（性能保护）。 */
    public static int maxParticles = DEFAULT_MAX_PARTICLES;

    // ---------------- 外观 ----------------

    public static float particleSize = DEFAULT_SIZE;

    /**
     * 整体亮度系数（1.0 为默认）。
     *
     * <p>亮度**只**放大光晕、亮核与额外泛光的透明度，不会乘到颜色通道上，
     * 因此调亮度绝不会把配色冲成白色。</p>
     */
    public static float brightness = DEFAULT_BRIGHTNESS;

    public static ParticlePalette palette = DEFAULT_PALETTE;
    public static ParticleShape shape = DEFAULT_SHAPE;

    public static float haloScale = 1.58f;
    public static float haloAlpha = 0.24f;
    public static float bloomAlpha = 0.16f;
    public static float bloomScale = 2.10f;
    public static boolean coreHighlight = true;
    public static float coreScale = 0.42f;
    public static float coreAlpha = 0.26f;
    public static float shapeSpinSpeed = 26.0f;

    // ---------------- 悬浮轨道与伪 3D 投影 ----------------

    /** 悬浮轨道水平半径（设置面板可调）。 */
    public static float orbitRadius = DEFAULT_ORBIT_RADIUS;
    public static float orbitHeight = 58.0f;
    public static float orbitBobAmplitude = 32.0f;
    public static float orbitSpinSpeed = 0.55f;
    public static float focalLength = 460.0f;
    public static float orbitDepth = 96.0f;

    // ---------------- 物理 ----------------

    public static float springStiffness = 24.0f;
    public static float springDamping = 4.2f;
    public static float repulsionStrength = 900.0f;
    public static float repulsionRange = 58.0f;
    public static float noiseStrength = 20.0f;
    public static float maxSpeed = 900.0f;
    public static float maxDistance = 330.0f;

    // ---------------- 指针交互 ----------------

    public static boolean interactionEnabled = DEFAULT_INTERACTION;
    public static float gravityRadius = 330.0f;
    public static float gravityRange = 420.0f;
    public static float gravityStrength = 5200.0f;
    public static float gravitySwirl = 0.55f;
    public static float gravityTapBoost = 1.90f;
    public static float gravityTapDuration = 0.22f;
    public static boolean gravityMarker = true;
    public static float gravityMarkerSize = 130.0f;
    public static float gravityMarkerAlpha = 0.30f;

    // ---------------- 反馈一：打牌消耗（按牌型分流） ----------------

    public static float collapseDuration = 0.62f;
    public static float collapseCharge = 0.10f;
    public static float collapseStagger = 0.055f;
    public static float collapseStiffness = 34.0f;
    public static float collapseDrag = 5.6f;

    public static float strikeDuration = 0.62f;
    public static float strikeSpeed = 880.0f;
    public static float strikeCharge = 0.14f;
    public static float strikeStagger = 0.03f;
    public static float strikeHitRadius = 20.0f;
    public static float strikeArcBase = 150.0f;

    /** 技能牌：螺旋卷入角速度（弧度/秒）。 */
    public static float guardSwirl = 7.0f;
    /** 能力牌：上升注入速度（世界单位/秒）。 */
    public static float invokeRise = 150.0f;
    /** 诅咒 / 状态牌：下坠重力（世界单位/秒²）。 */
    public static float decayGravity = 1100.0f;

    /** 攻击牌“蓄力 + 俯冲”的总时长（供系统排期使用）。 */
    public static float strikeChargedDuration() {
        return strikeCharge + strikeDuration;
    }

    public static boolean trailEnabled = DEFAULT_TRAIL;
    public static float trailAlpha = 0.36f;
    /** 拖尾宽度（相对粒子尺寸的倍数，设置面板可调）。 */
    public static float trailWidth = DEFAULT_TRAIL_WIDTH;
    /** 拖尾长度（把一帧位移放大多少倍，设置面板可调；0 = 不拉丝）。 */
    public static float trailLength = DEFAULT_TRAIL_LENGTH;
    public static float trailMaxLength = 240.0f;

    public static String collapseSoundKey = "ATTACK_MAGIC_BEAM_SHORT";
    public static float collapseSoundPitch = 0.28f;
    public static float collapseSoundVolume = 0.45f;

    // ---------------- 冲击环 / 闪光 / 冲击波 ----------------

    /** 细线环：起始 / 结束半径（世界单位）。 */
    public static float rippleRingStart = 20.0f;
    public static float rippleRingEnd = 175.0f;
    public static float rippleRingAlpha = 0.55f;
    public static float rippleRingLife = 0.72f;

    /** 闪光球。 */
    public static float rippleFlashStart = 58.0f;
    public static float rippleFlashEnd = 14.0f;
    public static float rippleFlashAlpha = 0.80f;
    public static float rippleFlashLife = 0.40f;

    /** 大冲击波：更宽更慢，负责“史诗感”的量感（厚能量带 + 能量盘）。 */
    public static float shockStart = 30.0f;
    public static float shockEnd = 320.0f;
    public static float shockAlpha = 0.42f;
    public static float shockLife = 1.10f;

    // ---------------- 反馈二：能量不足 ----------------

    public static float rejectDuration = 0.45f;
    public static float rejectJitter = 5.5f;
    public static float rejectCooldown = 0.35f;
    public static float rejectShakeDuration = 0.12f;
    public static float rejectRedPulse = 0.85f;

    // ---------------- 反馈三：回合结束 / 回合开始 / 能量增减 ----------------

    public static float turnEndExpandDuration = 0.16f;
    public static float turnEndCollapseDuration = 0.48f;
    public static float turnEndExpandSpeed = 190.0f;
    public static int turnEndFlashCount = 2;

    public static float turnStartBurstSpeed = 470.0f;
    public static float turnStartBurstWindow = 0.60f;
    public static float burstStiffnessScale = 0.55f;
    public static float burstDampingScale = 0.35f;
    public static float burstSettleTime = 1.90f;

    public static float inwardSpawnRadius = 250.0f;
    public static float inwardSpawnSpeed = 420.0f;
    public static float gainRingCooldown = 0.80f;

    public static float despawnDuration = 0.38f;
    public static float battleEndFadeDuration = 0.34f;
    public static float fadeInSpeed = 4.5f;
}
