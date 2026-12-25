package energyorbit;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.rooms.AbstractRoom;

/**
 * 按牌型区分的<b>签名特效</b>层：五种牌型五套形态，互不重复。
 *
 * <table summary="形态">
 * <tr><td>攻击 ATTACK</td><td><b>斜向斩爆</b>：胸口向左右各甩出两条对角光带（斩痕），
 * 中心一次短促白核闪光。无环、无柱、无碎片。</td></tr>
 * <tr><td>技能 SKILL</td><td><b>护盾环</b>：两圈细光弧（12 段拼成的正圆）由小到大扩散，
 * 第二圈延迟出现。纯圆形，与攻击的对角、状态的直角都不同。</td></tr>
 * <tr><td>能力 POWER</td><td><b>竖直灌注</b>：三条金色光柱自胸口向上拔起，
 * 顶端炸开<b>十字光爆</b>（横竖长光带 + 光球），并有一次向外的金环。</td></tr>
 * <tr><td>诅咒 CURSE</td><td><b>血晶碎裂</b>：八片血晶先向胸口收拢，再加速下坠并自转，
 * 拖一层暗紫残影，配合一次向<b>内</b>收束的暗红环。</td></tr>
 * <tr><td>状态 STATUS</td><td><b>沉重虚框</b>：灰色虚线直角方框抖动、加速下坠并淡出，
 * 上方射下一道竖直冷灰光带。没有圆环、没有十字。</td></tr>
 * </table>
 *
 * <p>方向（对角 / 环形 / 向上 / 先收后坠 / 下压抖动）、形状（斩痕 / 正圆 / 光柱十字 /
 * 旋转碎片 / 直角虚框）、颜色（橙红 / 青白 / 金 / 血紫 / 冷灰）三方面都不重复。</p>
 *
 * <p>锚点与粒子系统一致：{@code player.drawX, player.drawY + CHEST_OFFSET * scale}（胸口）。
 * 绘制在最上层（同拖尾与拖牌爆闪），触发点在 {@code CardEnergyUsePatch} 里与能量检测同源。
 * 固定 5 个槽位、无每帧分配。</p>
 */
public final class SpendFlavorFx {

    private static final int SLOTS = 5;
    private static final int NONE = 0;
    private static final int ATTACK = 1;
    private static final int SKILL = 2;
    private static final int POWER = 3;
    private static final int CURSE = 4;
    private static final int STATUS = 5;

    /** 总时长（秒）。 */
    private static final float LIFE = 1.15f;

    private static final int[] kind = new int[SLOTS];
    private static final float[] age = new float[SLOTS];
    private static final float[] ox = new float[SLOTS];
    private static final float[] oy = new float[SLOTS];
    private static final float[] seed = new float[SLOTS];

    private static int cursor = 0;
    private static float time = 0.0f;

    private SpendFlavorFx() {
    }

    /** 由 {@code CardEnergyUsePatch} 在 {@code useCard} 前调用。 */
    public static void onCardPlayed(AbstractCard card) {
        if (card == null || !EnergyOrbitConfig.enabled) {
            return;
        }
        int k = kindOf(card);
        AbstractPlayer p = AbstractDungeon.player;
        if (k == NONE || p == null) {
            return;
        }

        int slot = cursor;
        cursor = (cursor + 1) % SLOTS;
        kind[slot] = k;
        age[slot] = 0.0f;
        ox[slot] = p.drawX;
        oy[slot] = p.drawY + EnergyOrbitSystem.CHEST_OFFSET * Settings.scale;
        seed[slot] = MathUtils.random(0.0f, MathUtils.PI2);

        // 一次性圆环：能力牌向外扩、诅咒牌向内收；其余牌型不给环，避免重复
        if (k == POWER) {
            RippleFX.ring(ox[slot], oy[slot], 1.0f, 0.87f, 0.48f,
                    150.0f * Settings.scale, 40.0f * Settings.scale, 0.30f, 0.55f);
        } else if (k == CURSE) {
            RippleFX.ring(ox[slot], oy[slot], 0.86f, 0.16f, 0.30f,
                    170.0f * Settings.scale, 26.0f * Settings.scale, 0.42f, 0.70f);
        }
    }

    /** 每帧绘制（战斗内、最上层）。 */
    public static void render(SpriteBatch sb) {
        if (sb == null || !EnergyOrbitConfig.enabled) {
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

        float dt = Gdx.graphics.getDeltaTime();
        if (dt < 0.0f) {
            dt = 0.0f;
        } else if (dt > 0.1f) {
            dt = 0.1f;
        }
        time += dt;

        boolean additive = false;
        for (int i = 0; i < SLOTS; i++) {
            if (kind[i] == NONE) {
                continue;
            }
            age[i] += dt;
            if (age[i] >= LIFE) {
                kind[i] = NONE;
                continue;
            }
            if (!additive) {
                RippleRenderer.beginAdditive(sb);
                additive = true;
            }
            float k = age[i] / LIFE;
            switch (kind[i]) {
                case ATTACK:
                    drawAttack(sb, i, k);
                    break;
                case SKILL:
                    drawSkill(sb, i, k);
                    break;
                case POWER:
                    drawPower(sb, i, k);
                    break;
                case CURSE:
                    drawCurse(sb, i, k);
                    break;
                default:
                    drawStatus(sb, i, k);
                    break;
            }
        }
        if (additive) {
            RippleRenderer.endAdditive(sb);
        }
    }

    // ---------------- 攻击牌：斜向斩痕 ----------------

    private static void drawAttack(SpriteBatch sb, int s, float k) {
        float e = 1.0f - (1.0f - k) * (1.0f - k);
        float a = 1.0f - k * k;
        float len = 150.0f * Settings.scale * (0.30f + 0.70f * e);
        for (int i = 0; i < 4; i++) {
            float ang = 24.0f + i * 44.0f;
            RippleRenderer.streak(sb, ox[s], oy[s], len, 9.0f * Settings.scale, ang,
                    1.0f, 0.62f, 0.28f, a * 0.8f);
        }
        // 中心斩爆白核
        RippleRenderer.glow(sb, ox[s], oy[s], 58.0f * Settings.scale * (0.5f + e),
                1.0f, 0.92f, 0.78f, a * 0.85f);
    }

    // ---------------- 技能牌：两圈细光弧 ----------------

    private static void drawSkill(SpriteBatch sb, int s, float k) {
        float a = 1.0f - k * k;
        float r1 = 40.0f * Settings.scale + 120.0f * Settings.scale * k;
        ring(sb, ox[s], oy[s], r1, 4.0f * Settings.scale, 0.55f, 0.90f, 1.0f, a * 0.8f);
        if (k > 0.22f) {
            float k2 = (k - 0.22f) / 0.78f;
            float r2 = 30.0f * Settings.scale + 150.0f * Settings.scale * k2;
            ring(sb, ox[s], oy[s], r2, 3.0f * Settings.scale, 0.80f, 0.98f, 1.0f,
                    (1.0f - k2) * 0.65f);
        }
    }

    /** 由 12 段短光带拼成的正圆。 */
    private static void ring(SpriteBatch sb, float cx, float cy, float radius, float w,
                             float r, float g, float b, float a) {
        int segs = 12;
        float step = 360.0f / segs;
        for (int i = 0; i < segs; i++) {
            float t0 = i * step;
            float t1 = (i + 1) * step;
            float x0 = cx + MathUtils.cosDeg(t0) * radius;
            float y0 = cy + MathUtils.sinDeg(t0) * radius;
            float x1 = cx + MathUtils.cosDeg(t1) * radius;
            float y1 = cy + MathUtils.sinDeg(t1) * radius;
            float dx = x1 - x0;
            float dy = y1 - y0;
            float d = (float) Math.sqrt(dx * dx + dy * dy);
            RippleRenderer.streak(sb, (x0 + x1) * 0.5f, (y0 + y1) * 0.5f, d * 0.88f, w,
                    MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees, r, g, b, a);
        }
    }

    // ---------------- 能力牌：竖直灌注 + 顶端十字光爆 ----------------

    private static void drawPower(SpriteBatch sb, int s, float k) {
        float e = 1.0f - (1.0f - k) * (1.0f - k);
        float a = 1.0f - k * k;
        float wobble = 1.0f + MathUtils.sin(time * 16.0f + seed[s]) * 0.12f;

        for (int i = -1; i <= 1; i++) {
            float dx = i * 26.0f * Settings.scale;
            float len = 120.0f * Settings.scale * (1.0f - 0.20f * k);
            float w = (14.0f - 3.0f * Math.abs(i)) * Settings.scale * (1.0f - 0.40f * k);
            float bottom = oy[s] + 150.0f * Settings.scale * e;
            RippleRenderer.streak(sb, ox[s] + dx, bottom + len * 0.5f, len, w * wobble, 90.0f,
                    1.0f, 0.86f + 0.10f * Math.abs(i), 0.46f, a * 0.9f);
        }

        if (k > 0.28f) {
            float kk = (k - 0.28f) / 0.72f;
            float y = oy[s] + 258.0f * Settings.scale * (1.0f - 0.10f * kk);
            float wl = 180.0f * Settings.scale * (0.28f + 0.72f * kk);
            float al = (1.0f - kk * kk) * 0.9f;
            // 横 + 竖 = 十字
            RippleRenderer.streak(sb, ox[s], y, wl, 12.0f * Settings.scale, 0.0f,
                    1.0f, 0.90f, 0.55f, al);
            RippleRenderer.streak(sb, ox[s], y, wl * 0.52f, 10.0f * Settings.scale, 90.0f,
                    1.0f, 0.96f, 0.72f, al);
            RippleRenderer.glow(sb, ox[s], y, 76.0f * Settings.scale * (0.35f + kk),
                    1.0f, 0.92f, 0.62f, al * 0.75f);
        }
    }

    // ---------------- 诅咒牌：血晶收拢后加速下坠并自转 ----------------

    private static void drawCurse(SpriteBatch sb, int s, float k) {
        float gather = Math.min(1.0f, k / 0.32f);
        float fall = Math.max(0.0f, (k - 0.32f) / 0.68f);
        float fallDist = 215.0f * Settings.scale * fall * fall;
        float a = 1.0f - fall * 0.55f;

        for (int i = 0; i < 8; i++) {
            float ang = MathUtils.PI2 * i / 8.0f + seed[s];
            float dist = 104.0f * Settings.scale * (1.0f - 0.76f * gather);
            float x = ox[s] + MathUtils.cos(ang) * dist;
            float y = oy[s] + MathUtils.sin(ang) * dist * 0.78f - fallDist;
            float seg = 24.0f * Settings.scale * (1.0f - 0.30f * k);
            float w = 8.0f * Settings.scale;
            float rot = ang * MathUtils.radiansToDegrees + 45.0f + 240.0f * fall;
            RippleRenderer.streak(sb, x, y, seg, w, rot, 0.90f, 0.18f, 0.31f, a);
            // 暗紫残影
            RippleRenderer.streak(sb, x, y + fallDist * 0.16f, seg * 0.75f, w * 1.5f, rot,
                    0.42f, 0.10f, 0.55f, a * 0.45f);
        }
        float vortex = 32.0f * Settings.scale * (1.0f - 0.4f * k);
        RippleRenderer.glow(sb, ox[s], oy[s] - fallDist * 0.25f, vortex * 1.6f,
                0.55f, 0.10f, 0.35f, a * 0.55f);
    }

    // ---------------- 状态牌：灰色虚线方框抖动下坠 ----------------

    private static void drawStatus(SpriteBatch sb, int s, float k) {
        float fallDist = 225.0f * Settings.scale * k * k;
        float jitter = MathUtils.sin(time * 33.0f + seed[s] * 5.0f) * 3.4f * Settings.scale;
        float size = 84.0f * Settings.scale * (1.0f - 0.18f * k);
        float a = (1.0f - k * 0.55f) * 0.9f;
        float cx = ox[s] + jitter;
        float cy = oy[s] - fallDist;
        float half = size * 0.5f;

        dashed(sb, cx - half, cy + half, cx + half, cy + half, 4, 5.5f * Settings.scale, a);
        dashed(sb, cx + half, cy + half, cx + half, cy - half, 4, 5.5f * Settings.scale, a);
        dashed(sb, cx + half, cy - half, cx - half, cy - half, 4, 5.5f * Settings.scale, a);
        dashed(sb, cx - half, cy - half, cx - half, cy + half, 4, 5.5f * Settings.scale, a);

        float len = 100.0f * Settings.scale * (1.0f - 0.35f * k);
        RippleRenderer.streak(sb, cx, cy + half + len * 0.5f, len, 6.5f * Settings.scale, 90.0f,
                0.78f, 0.84f, 0.92f, a * 0.85f);
    }

    /** 一段虚线（直角框架用）。 */
    private static void dashed(SpriteBatch sb, float x0, float y0, float x1, float y1,
                               int dashes, float w, float a) {
        float dx = x1 - x0;
        float dy = y1 - y0;
        float d = (float) Math.sqrt(dx * dx + dy * dy);
        if (d < 1.0f) {
            return;
        }
        float ang = MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees;
        float segLen = d / dashes * 0.55f;
        for (int i = 0; i < dashes; i++) {
            float f = (i + 0.5f) / dashes;
            RippleRenderer.streak(sb, x0 + dx * f, y0 + dy * f, segLen, w, ang,
                    0.74f, 0.80f, 0.90f, a);
        }
    }

    private static int kindOf(AbstractCard card) {
        switch (card.type) {
            case ATTACK:
                return ATTACK;
            case SKILL:
                return SKILL;
            case POWER:
                return POWER;
            case CURSE:
                return CURSE;
            case STATUS:
                return STATUS;
            default:
                return NONE;
        }
    }
}
