package energyorbit;

/**
 * 环形 / 闪光特效池（冲击环、护盾环、消散闪烁）。
 *
 * <p>为了“有史诗感但不光污染”，这里的特效只有两种形态：</p>
 * <ul>
 *   <li>{@link #RING}：细环向外扩张并快速淡出（冲击波 / 护盾环）；</li>
 *   <li>{@link #FLASH}：柔光快速收缩并淡出（命中 / 注入 / 消散的一点亮光）。</li>
 * </ul>
 *
 * <p>全部使用定长数组，不存对象、不分配内存；池满时覆盖最旧的一个。
 * 坐标使用世界坐标（与 drawX / drawY 同一空间），由 {@link ParticleRenderer#renderRipples}
 * 在最上层绘制。</p>
 */
final class RippleFX {

    /** 池容量（超过就复用最旧的槽位）。 */
    static final int SIZE = 24;

    /** 空闲。 */
    static final int FREE = 0;
    /** 扩张细环。 */
    static final int RING = 1;
    /** 柔光闪烁。 */
    static final int FLASH = 2;

    static final int[] TYPE = new int[SIZE];
    static final float[] X = new float[SIZE];
    static final float[] Y = new float[SIZE];
    static final float[] R = new float[SIZE];
    static final float[] G = new float[SIZE];
    static final float[] B = new float[SIZE];
    static final float[] LIFE = new float[SIZE];
    static final float[] MAX_LIFE = new float[SIZE];
    static final float[] RADIUS = new float[SIZE];
    static final float[] RADIUS_END = new float[SIZE];
    static final float[] ALPHA = new float[SIZE];

    /** 当前占用槽位数（0 时渲染器可以直接跳过）。 */
    static int activeCount = 0;

    private static int cursor = 0;

    private RippleFX() {
    }

    /** 在世界坐标 (wx, wy) 处放一个向外扩张的细环。 */
    static void ring(float wx, float wy, float r, float g, float b,
                     float startRadius, float endRadius, float alpha, float life) {
        int i = slot();
        TYPE[i] = RING;
        init(i, wx, wy, r, g, b, startRadius, endRadius, alpha, life);
    }

    /** 在世界坐标 (wx, wy) 处放一个柔光闪烁（从大收缩到小）。 */
    static void flash(float wx, float wy, float r, float g, float b,
                      float startRadius, float endRadius, float alpha, float life) {
        int i = slot();
        TYPE[i] = FLASH;
        init(i, wx, wy, r, g, b, startRadius, endRadius, alpha, life);
    }

    private static void init(int i, float wx, float wy, float r, float g, float b,
                             float startRadius, float endRadius, float alpha, float life) {
        X[i] = wx;
        Y[i] = wy;
        R[i] = r;
        G[i] = g;
        B[i] = b;
        RADIUS[i] = startRadius;
        RADIUS_END[i] = endRadius;
        ALPHA[i] = alpha;
        LIFE[i] = life;
        MAX_LIFE[i] = life;
        if (life <= 0.0001f) {
            LIFE[i] = 0.0001f;
            MAX_LIFE[i] = 0.0001f;
        }
    }

    private static int slot() {
        // 先找空闲槽；没有就覆盖最旧的一个（环形轮转）
        for (int k = 0; k < SIZE; k++) {
            int i = (cursor + k) % SIZE;
            if (TYPE[i] == FREE) {
                cursor = (i + 1) % SIZE;
                activeCount++;
                return i;
            }
        }
        int i = cursor;
        cursor = (cursor + 1) % SIZE;
        return i;
    }

    /** 每帧推进（由 {@link EnergyOrbitSystem} 的模拟循环调用）。 */
    static void update(float dt) {
        if (activeCount <= 0) {
            return;
        }
        int alive = 0;
        for (int i = 0; i < SIZE; i++) {
            if (TYPE[i] == FREE) {
                continue;
            }
            LIFE[i] -= dt;
            if (LIFE[i] <= 0.0f) {
                TYPE[i] = FREE;
                LIFE[i] = 0.0f;
                continue;
            }
            alive++;
        }
        activeCount = alive;
    }

    /** 清空全部特效（战斗结束 / 离开战斗时保证不留残余）。 */
    static void reset() {
        for (int i = 0; i < SIZE; i++) {
            TYPE[i] = FREE;
            LIFE[i] = 0.0f;
        }
        activeCount = 0;
        cursor = 0;
    }
}
