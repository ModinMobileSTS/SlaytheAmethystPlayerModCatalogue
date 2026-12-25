package energyorbit;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;

/**
 * “拖牌待支付”提示：手牌被拖起来但还没打出去时，
 * <b>这次会消耗的那几颗粒子会持续爆闪</b>，让玩家提前看到费用代价。
 *
 * <p>结算规则与游戏实际扣费一致：</p>
 * <ul>
 *   <li>X 费牌（{@code cost == -2}）：吃光当前能量 → 点亮等于当前能量的粒子数；</li>
 *   <li>免费 / 本回合免费（{@code freeToPlayOnce} / {@code freeToPlay()}）：不扣费 → 不点亮；</li>
 *   <li>其它：点亮 {@code costForTurn} 个（被改费后以回合费用为准）；</li>
 *   <li>费用不足（{@code hasEnoughEnergy()} 为假）时不点亮，交给已有的“能量不足”反馈。</li>
 * </ul>
 *
 * <p><b>挑哪几颗</b>：游戏在能量下降时由 {@code EnergyOrbitSystem.retireExcess} 按
 * 一个轮转游标 {@code collapseCursor} 从前往后挑粒子回收，<b>不是</b>固定回收最后几颗。
 * 所以这里完全复刻那段游标走位（步进、跳过非显示态、不消耗步数），
 * 点亮的必然就是真正会被回收的那几颗，打出去时能一一对上。</p>
 *
 * <p>表现：粒子屏幕上叠加脉动的加色光斑 + 白热核，并按固定间隔炸出小火花，读起来就是爆闪。
 * 循环内零对象分配；内部数据由 {@link SystemAccess} 只读桥接，取不到就安静跳过。</p>
 *
 * <p>绘制时机：由 {@code PlayerOverlayPatch} 挂在 {@code AbstractDungeon.render} 末尾，
 * 位于整帧最上层，保证一定可见；位置在玩家胸口附近，不会遮挡手牌与费用。</p>
 */
public final class DragChargeFx {

    /** 脉动角速度（弧度/秒）。 */
    private static final float PULSE_SPEED = 8.5f;
    /** 火花间隔（秒）。 */
    private static final float SPARK_INTERVAL = 0.26f;
    /** 火花存活时间（秒）。 */
    private static final float SPARK_LIFE = 0.30f;

    /** 已点亮的粒子槽位（预分配，零每帧分配）。 */
    private static final int[] marked = new int[EnergyOrbitSystem.POOL_SIZE];

    private static float time = 0.0f;
    private static float sparkTimer = 0.0f;

    private DragChargeFx() {
    }

    /** 每帧调用一次（战斗内、最上层）。 */
    public static void render(SpriteBatch sb) {
        if (sb == null || !EnergyOrbitConfig.enabled) {
            return;
        }
        AbstractPlayer p = AbstractDungeon.player;
        if (p == null || p.isDead || p.isDying || AbstractDungeon.isScreenUp) {
            return;
        }
        AbstractRoom room = AbstractDungeon.getCurrRoom();
        if (room == null || room.phase != AbstractRoom.RoomPhase.COMBAT || room.isBattleOver) {
            return;
        }
        if (!EnergyOrbitSystem.get().isActive()) {
            return;
        }

        // 手牌被拖起（尚未打出）时才有 hoveredCard
        AbstractCard dragged = p.hoveredCard;
        if (dragged == null) {
            sparkTimer = 0.0f;
            return;
        }

        int cost = expectedCost(dragged, EnergyPanel.getCurrentEnergy());
        if (cost <= 0 || !dragged.hasEnoughEnergy()) {
            sparkTimer = 0.0f;
            return;
        }

        EnergyParticle[] pool = SystemAccess.pool();
        if (pool == null) {
            return;
        }
        int cap = Math.min(SystemAccess.cap(), pool.length);
        if (cap <= 0) {
            return;
        }
        int count = collect(pool, cap, cost);
        if (count == 0) {
            sparkTimer = 0.0f;
            return;
        }

        float dt = Gdx.graphics.getDeltaTime();
        if (dt < 0.0f) {
            dt = 0.0f;
        } else if (dt > 0.1f) {
            dt = 0.1f;
        }
        time += dt;
        float pulse = 0.5f + 0.5f * MathUtils.sin(time * PULSE_SPEED);

        // ---- 脉动光斑 + 白热核 ----
        RippleRenderer.beginAdditive(sb);
        for (int i = 0; i < count; i++) {
            EnergyParticle part = pool[marked[i]];
            if (part == null || !part.isVisible() || part.salpha <= 0.01f || part.ssize <= 0.6f) {
                continue;
            }
            RippleRenderer.glow(sb, part.sx, part.sy, part.ssize * (1.9f + 1.5f * pulse),
                    part.tintR, part.tintG, part.tintB, (0.22f + 0.58f * pulse) * part.salpha);
            RippleRenderer.glow(sb, part.sx, part.sy, part.ssize * 1.05f,
                    1.0f, 1.0f, 1.0f, 0.16f + 0.34f * pulse);
        }
        RippleRenderer.endAdditive(sb);

        // ---- 周期性小火花，强化“爆闪”节奏 ----
        sparkTimer -= dt;
        if (sparkTimer <= 0.0f) {
            sparkTimer = SPARK_INTERVAL;
            float s = Settings.scale;
            for (int i = 0; i < count; i++) {
                EnergyParticle part = pool[marked[i]];
                if (part == null || !part.isVisible() || part.salpha <= 0.01f) {
                    continue;
                }
                RippleFX.flash(part.sx, part.sy, part.tintR, part.tintG, part.tintB,
                        EnergyOrbitConfig.rippleFlashStart * 0.42f * s,
                        4.0f * s,
                        0.55f,
                        SPARK_LIFE);
            }
        }
    }

    /**
     * 复刻 {@code retireExcess} 的游标走位，挑出“接下来会被回收”的粒子槽位。
     *
     * @return 实际挑中的数量（可能少于 cost，例如显示的粒子本来就不够）
     */
    private static int collect(EnergyParticle[] pool, int cap, int cost) {
        int cur = SystemAccess.collapseCursor();
        int n = 0;
        for (int i = 0; i < cap && n < cost && n < marked.length; i++) {
            cur = (cur + 1) % cap;
            EnergyParticle part = pool[cur];
            if (part == null || !part.isDisplayed()) {
                continue;
            }
            marked[n++] = cur;
        }
        return n;
    }

    /** 这张牌打出去会消耗多少能量。 */
    private static int expectedCost(AbstractCard card, int energy) {
        if (card.cost == -1) {
            // 不可打出的诅咒 / 状态牌
            return 0;
        }
        if (card.cost == -2) {
            // X 费：吃光当前能量
            return Math.max(0, energy);
        }
        if (card.freeToPlayOnce || card.freeToPlay()) {
            return 0;
        }
        int c = card.costForTurn;
        if (c < 0) {
            c = card.cost;
        }
        return Math.max(0, c);
    }
}
