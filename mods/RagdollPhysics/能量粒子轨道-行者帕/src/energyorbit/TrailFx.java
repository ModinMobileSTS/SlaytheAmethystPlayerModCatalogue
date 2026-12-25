package energyorbit;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.rooms.AbstractRoom;

/**
 * 常驻轨道拖尾（按真实运行轨迹）。
 *
 * <p>为什么不是一条直线：{@link ParticleRenderer} 自带的拉丝只在 COLLAPSE / STRIKE /
 * TURN_END 这些高速瞬间出现，而且只是“当帧位移”拉一条直条；悬浮态粒子根本不拉丝，
 * 所以设置里的「拖尾宽度 / 拖尾长度」平时看不出效果。</p>
 *
 * <p>这里为每颗粒子记录一段<b>历史屏幕坐标</b>（环形保存最近 {@link #MAX_POINTS} 个点，
 * 位移超过 {@link #MIN_STEP} 像素才采样），再沿这些点连成一条<b>弯曲的渐隐光带</b>：
 * 越靠近粒子越宽越亮、越靠尾巴越细越淡，因此完全贴合粒子真实走过的轨迹，
 * 不会出现“垂直的直条”。瞬移（重生 / 换场景）时自动清空历史。</p>
 *
 * <p>绘制时机与拖牌爆闪相同：{@code AbstractDungeon.render} 末尾的覆盖层，
 * 位于粒子与怪物之上，位置集中在玩家胸口，不遮挡手牌。</p>
 */
public final class TrailFx {

    /** 每条拖尾最多保留的点数。 */
    private static final int MAX_POINTS = 12;
    /** 相邻采样点的最小间距（像素），太小会让整条尾巴挤成一坨。 */
    private static final float MIN_STEP = 3.0f;
    /** 判定为瞬移的距离（像素）。 */
    private static final float TELEPORT = 110.0f;

    private static final int MAXP = EnergyOrbitSystem.POOL_SIZE;
    private static final float[] hx = new float[MAXP * MAX_POINTS];
    private static final float[] hy = new float[MAXP * MAX_POINTS];
    private static final int[] hcount = new int[MAXP];

    private TrailFx() {
    }

    /** 战斗内调用（最上层）。 */
    public static void render(SpriteBatch sb) {
        if (!usable() || sb == null) {
            return;
        }
        AbstractPlayer p = AbstractDungeon.player;
        if (p == null || p.isDead || p.isDying || AbstractDungeon.isScreenUp) {
            return;
        }
        AbstractRoom room = AbstractDungeon.getCurrRoom();
        if (room == null || room.phase != AbstractRoom.RoomPhase.COMBAT) {
            return;
        }
        if (!EnergyOrbitSystem.get().isActive()) {
            return;
        }
        EnergyParticle[] pool = SystemAccess.pool();
        if (pool == null) {
            return;
        }
        draw(sb, pool, Math.min(SystemAccess.cap(), pool.length));
    }

    /** 预览舞台用（无战斗上下文）。 */
    static void renderRaw(SpriteBatch sb, EnergyParticle[] parts, int count) {
        if (!usable(sb, parts, count)) {
            return;
        }
        draw(sb, parts, Math.min(count, parts.length));
    }

    private static boolean usable() {
        return EnergyOrbitConfig.enabled
                && EnergyOrbitConfig.trailEnabled
                && EnergyOrbitConfig.trailLength > 0.01f;
    }

    private static boolean usable(SpriteBatch sb, EnergyParticle[] parts, int count) {
        return usable() && sb != null && parts != null && count > 0;
    }

    private static void draw(SpriteBatch sb, EnergyParticle[] parts, int cap) {
        // 拖尾长度设置 → 参与绘制的历史点数
        int used = MathUtils.round(3.0f + EnergyOrbitConfig.trailLength * 2.2f);
        if (used < 3) {
            used = 3;
        } else if (used > MAX_POINTS) {
            used = MAX_POINTS;
        }
        float wScale = EnergyOrbitConfig.trailWidth;
        float alphaK = EnergyOrbitConfig.trailAlpha;
        int drawn = 0;

        for (int i = 0; i < cap; i++) {
            EnergyParticle p = parts[i];
            if (p == null || !p.isVisible() || p.salpha <= 0.02f || p.ssize <= 0.6f
                    || p.state != ParticleState.ORBIT) {
                hcount[i] = 0;
                continue;
            }
            push(i, p.sx, p.sy);

            int n = hcount[i];
            if (n < 2) {
                continue;
            }
            int start = n - Math.min(n, used);
            int base = i * MAX_POINTS;
            float wMax = p.ssize * wScale;
            if (wMax < 2.0f) {
                wMax = 2.0f;
            }
            float aMax = p.salpha * alphaK;

            for (int s = start + 1; s < n; s++) {
                float x0 = hx[base + s - 1];
                float y0 = hy[base + s - 1];
                float x1 = hx[base + s];
                float y1 = hy[base + s];
                float dx = x1 - x0;
                float dy = y1 - y0;
                float d = (float) Math.sqrt(dx * dx + dy * dy);
                if (d < 0.4f) {
                    continue;
                }
                // prog: 0 = 尾巴最旧的一段，1 = 贴着粒子的最新一段
                float prog = (s - start) / (float) (n - start);
                float w = wMax * (0.26f + 0.74f * prog);
                float a = aMax * (0.10f + 0.90f * prog * prog);
                float ang = MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees;
                if (drawn == 0) {
                    RippleRenderer.beginAdditive(sb);
                }
                drawn++;
                RippleRenderer.streak(sb, (x0 + x1) * 0.5f, (y0 + y1) * 0.5f, d + 1.8f, w,
                        ang, p.tintR, p.tintG, p.tintB, a);
                if (s == n - 1) {
                    // 紧贴粒子的那一段再加一点白热芯
                    RippleRenderer.streak(sb, (x0 + x1) * 0.5f, (y0 + y1) * 0.5f, d + 1.0f,
                            w * 0.55f, ang, 1.0f, 1.0f, 1.0f, a * 0.45f);
                }
            }
        }

        if (drawn > 0) {
            RippleRenderer.endAdditive(sb);
        }
    }

    /** 记录一个采样点；位移过小就不重复记，瞬移则重开这段历史。 */
    private static void push(int slot, float x, float y) {
        int base = slot * MAX_POINTS;
        int n = hcount[slot];
        if (n > 0) {
            float dx = x - hx[base + n - 1];
            float dy = y - hy[base + n - 1];
            float d2 = dx * dx + dy * dy;
            if (d2 > TELEPORT * TELEPORT) {
                n = 0;
            } else if (d2 < MIN_STEP * MIN_STEP) {
                return;
            }
        }
        if (n >= MAX_POINTS) {
            // 丢弃最旧的一点（12 个点，移动开销可忽略，且零分配）
            System.arraycopy(hx, base + 1, hx, base, MAX_POINTS - 1);
            System.arraycopy(hy, base + 1, hy, base, MAX_POINTS - 1);
            n = MAX_POINTS - 1;
        }
        hx[base + n] = x;
        hy[base + n] = y;
        hcount[slot] = n + 1;
    }
}
