package energyorbit;

/**
 * 无对象分配的伪 Perlin 噪声工具。
 *
 * <p>只用整数哈希 + 平滑插值实现“值噪声”，输出范围约 -1 ~ 1。
 * 相比 {@link com.badlogic.gdx.math.MathUtils#random()} 之类的随机数，
 * 噪声是时间上的连续函数，能产生自然的漂移感，而且不会在每帧产生新对象。</p>
 */
final class NoiseUtil {

    private NoiseUtil() {
    }

    /**
     * 一维值噪声。
     *
     * @param x    输入坐标（通常传 时间 * 频率 + 逐粒子种子）
     * @param salt 用于区分不同通道的盐值，避免 x/y/z 三轴同步运动
     * @return -1 ~ 1 之间的平滑噪声
     */
    static float noise1D(float x, int salt) {
        int i = (int) Math.floor(x);
        float f = x - i;
        // smoothstep，保证一阶导数连续，运动不会“顿挫”
        float u = f * f * (3.0f - 2.0f * f);
        float a = hash(i, salt);
        float b = hash(i + 1, salt);
        return (a + (b - a) * u) * 2.0f - 1.0f;
    }

    /** 整数哈希 → 0 ~ 1 的伪随机浮点。 */
    private static float hash(int i, int salt) {
        int h = i * 374761393 + salt * 668265263;
        h = (h ^ (h >> 13)) * 1274126177;
        h = h ^ (h >> 16);
        return (h & 0x7FFFFFFF) / (float) 0x7FFFFFFF;
    }
}
