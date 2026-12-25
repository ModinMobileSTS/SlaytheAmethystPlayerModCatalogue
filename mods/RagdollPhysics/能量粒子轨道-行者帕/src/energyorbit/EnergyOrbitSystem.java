package energyorbit;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.input.InputHelper;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.monsters.MonsterGroup;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;

/**
 * 能量粒子系统（全局单例）。
 *
 * <p>职责：</p>
 * <ol>
 *   <li>与当前能量同步粒子数量（平滑增减，能量增加时从外圈聚合飞入）；</li>
 *   <li>用固定步长推进“弹簧-阻尼 + 短程斥力 + 噪声扰动 + 指针引力”的简化物理；</li>
 *   <li>把伪 3D 坐标投影成屏幕坐标（大小 / 透明度 / 绘制顺序表达深度）；</li>
 *   <li>用状态机驱动反馈：按牌型分流的消耗表现（攻击俯冲砸击、技能螺旋护盾、
 *       能力上升注入、诅咒下坠溃散、0 费脉冲）、能量不足拒绝、回合结束收拢、回合开始爆散；</li>
 *   <li>战斗结束 / 死亡 / 离开战斗时立刻清理。</li>
 * </ol>
 *
 * <p>能量数值说明：原版把“当前可用能量”存在 {@link EnergyPanel#totalCount}（面板显示的数字），
 * 而 {@code AbstractPlayer.energy.energy} 是“本回合能量上限”。所以这里统一用官方只读接口
 * {@link EnergyPanel#getCurrentEnergy()} 读取当前能量，不直接改写任何原版字段，
 * 也不触碰 {@code AbstractPlayer.orbs}（充能球系统），两者完全独立。</p>
 *
 * <p>性能约定：对象池（{@link #POOL_SIZE} 个粒子）在构造时一次性分配，
 * 运行期间不产生任何粒子相关的临时对象；冲击环特效池 {@link RippleFX} 同样是定长数组。</p>
 */
public final class EnergyOrbitSystem {

    /** 对象池容量（运行期固定，不会增长）。 */
    public static final int POOL_SIZE = 64;

    /** 攻击牌最多同时分配的砸点数量（多目标分裂）。 */
    private static final int MAX_TARGETS = 6;

    /** 固定物理步长：60Hz，保证物理表现与帧率无关。 */
    private static final float FIXED_STEP = 1.0f / 60.0f;

    /** 单帧最多推进的物理步数，防止卡顿后的“螺旋死亡”。 */
    private static final int MAX_STEPS_PER_FRAME = 4;

    /** 角色胸口的相对高度（角色绘制原点向上）。 */
    public static final float CHEST_OFFSET = 96.0f;

    private static final EnergyOrbitSystem INSTANCE = new EnergyOrbitSystem();

    public static EnergyOrbitSystem get() {
        return INSTANCE;
    }

    // ---------------- 对象池与运行时状态 ----------------

    private final EnergyParticle[] particles = new EnergyParticle[POOL_SIZE];

    /** 配色计算用的复用数组。 */
    private final float[] rgbTmp = new float[3];

    private FeedbackState state = FeedbackState.INACTIVE;
    private float stateTimer = 0.0f;
    private float burstWindow = 0.0f;
    private float rejectCooldownTimer = 0.0f;
    private float gainRingCooldown = 0.0f;
    private float finishPulseTimer = 0.0f;
    private float time = 0.0f;
    private float accumulator = 0.0f;
    private int collapseCursor = 0;
    private int rngState = 0x2F6E2B1;
    private int lastEnergy = -1;
    private int energyBeforeCard = -1;
    private boolean shutdownLock = false;
    private AbstractPlayer playerRef = null;

    /** 是否处于“回合已结束、等待下回合开始”的空窗。 */
    private boolean awaitingTurnStart = false;
    /** 回合结束时记录的能量值，用于检测“能量已变化”以解除空窗。 */
    private int endTurnEnergy = -1;

    private float chestX = 0.0f;
    private float chestY = 0.0f;

    // ---------------- 出牌快照（类型 + 目标位置） ----------------

    private SpendStyle pendingStyle = SpendStyle.GENERIC;
    private final float[] targetWorldX = new float[MAX_TARGETS];
    private final float[] targetWorldY = new float[MAX_TARGETS];
    private final float[] targetRelX = new float[MAX_TARGETS];
    private final float[] targetRelY = new float[MAX_TARGETS];
    private final boolean[] targetRingDone = new boolean[MAX_TARGETS];
    private int targetCount = 0;

    // ---------------- 指针交互状态 ----------------

    private boolean gravityActive = false;
    private float gravityX = 0.0f;
    private float gravityY = 0.0f;
    private float gravityPulseTimer = 0.0f;

    // ---------------- 调试数据 ----------------

    public float debugSimMs = 0.0f;
    public int debugTargetCount = 0;
    public int debugActiveCount = 0;

    private final StringBuilder debugText = new StringBuilder(320);

    private EnergyOrbitSystem() {
        for (int i = 0; i < POOL_SIZE; i++) {
            particles[i] = new EnergyParticle();
        }
    }

    // ==================================================================
    // 对外事件入口（由各个 @SpirePatch2 与 BaseMod 回调调用）
    // ==================================================================

    /** 出牌前快照：记录能量、牌型（决定表现风格）与目标位置（攻击牌砸点）。 */
    public void beginCardUse(AbstractCard card, AbstractMonster target) {
        energyBeforeCard = EnergyPanel.getCurrentEnergy();
        pendingStyle = SpendStyle.forCard(card);
        targetCount = 0;
        if (card == null) {
            return;
        }
        boolean multi = card.target == AbstractCard.CardTarget.ALL_ENEMY
                || card.target == AbstractCard.CardTarget.ALL
                || card.target == AbstractCard.CardTarget.SELF_AND_ENEMY;
        if (multi) {
            MonsterGroup group = AbstractDungeon.getMonsters();
            if (group != null && group.monsters != null) {
                for (int i = 0; i < group.monsters.size() && targetCount < MAX_TARGETS; i++) {
                    AbstractMonster m = group.monsters.get(i);
                    if (m == null || m.hb == null || m.isDeadOrEscaped()) {
                        continue;
                    }
                    targetWorldX[targetCount] = m.hb.cX;
                    targetWorldY[targetCount] = m.hb.cY;
                    targetCount++;
                }
            }
        }
        if (targetCount == 0 && target != null && target.hb != null && !target.isDeadOrEscaped()) {
            targetWorldX[0] = target.hb.cX;
            targetWorldY[0] = target.hb.cY;
            targetCount = 1;
        }
    }

    /** 出牌后比较能量差值并分发消耗表现。 */
    public void reportEnergyAfterCard() {
        int before = energyBeforeCard;
        energyBeforeCard = -1;
        if (before < 0) {
            pendingStyle = SpendStyle.GENERIC;
            targetCount = 0;
            return;
        }
        int after = EnergyPanel.getCurrentEnergy();
        int spent = before - after;

        if (!EnergyOrbitConfig.enabled) {
            pendingStyle = SpendStyle.GENERIC;
            targetCount = 0;
            return;
        }

        if (spent > 0) {
            onCardEnergySpent(spent);
        } else {
            // 0 费 / 免费牌：不消耗粒子，只从胸口推出一圈脉冲（覆盖所有“不花能量”的出牌）
            if (canReact()) {
                EnergyOrbitConfig.palette.rgbAt(0.5f, rgbTmp);
                RippleFX.ring(chestX, chestY, rgbTmp[0], rgbTmp[1], rgbTmp[2],
                        EnergyOrbitConfig.rippleRingStart * Settings.scale * 0.6f,
                        EnergyOrbitConfig.rippleRingEnd * Settings.scale * 0.75f,
                        EnergyOrbitConfig.rippleRingAlpha * 0.8f,
                        EnergyOrbitConfig.rippleRingLife * 0.9f);
                pulseOutward();
            }
            if (!shutdownLock && isCombatContext(playerRef != null ? playerRef : AbstractDungeon.player)) {
                syncEnergy(after);
            }
        }
        pendingStyle = SpendStyle.GENERIC;
        targetCount = 0;
    }

    /** 打牌消耗能量：按牌型让被消耗的粒子分流演出。 */
    private void onCardEnergySpent(int spent) {
        if (!canReact() || spent <= 0) {
            return;
        }
        for (int i = 0; i < targetCount; i++) {
            targetRelX[i] = targetWorldX[i] - chestX;
            targetRelY[i] = targetWorldY[i] - chestY;
            targetRingDone[i] = false;
        }

        int available = countDisplayed();
        int n = Math.min(spent, available);

        int started = 0;
        int scanned = 0;
        int cap = effectiveMax();
        while (started < n && scanned < cap) {
            collapseCursor = (collapseCursor + 1) % cap;
            EnergyParticle p = particles[collapseCursor];
            scanned++;
            if (!p.isDisplayed()) {
                continue;
            }
            configureSpend(p, started);
            started++;
        }

        if (started > 0) {
            state = FeedbackState.COLLAPSING;
            float base = pendingStyle == SpendStyle.STRIKE
                    ? EnergyOrbitConfig.strikeChargedDuration() : EnergyOrbitConfig.collapseCharge + EnergyOrbitConfig.collapseDuration;
            float total = base + Math.min(started * EnergyOrbitConfig.collapseStagger, 0.40f);
            if (total > stateTimer) {
                stateTimer = total;
            }
            // 全部吸完后，从胸口炸出一圈“吸满溢出”的大冲击波（攻击牌在命中点另放）
            if (pendingStyle != SpendStyle.STRIKE) {
                finishPulseTimer = Math.max(finishPulseTimer, EnergyOrbitConfig.collapseCharge + EnergyOrbitConfig.collapseDuration * 0.85f);
            }
            playCollapseSound();
        }
        emitSpendRipple(started);
    }

    /** 按牌型把一个粒子切换成对应的消耗表现。 */
    private void configureSpend(EnergyParticle p, int index) {
        p.stateTime = 0.0f;
        p.rejectTimer = 0.0f;
        p.flashCount = 0;
        p.spendStyle = pendingStyle;

        if (pendingStyle == SpendStyle.STRIKE && targetCount > 0) {
            // 多目标：轮转分配 → 视觉上就是“分裂成多股”砸向不同敌人
            int t = index % targetCount;
            p.state = ParticleState.STRIKE;
            p.strikeTarget = t;
            p.strikeX = targetRelX[t] + jitter(index, 37, 21, 3.0f);
            p.strikeY = targetRelY[t] + jitter(index, 53, 19, 3.0f);
            p.strikeArc = jitter(index, 29, 17, EnergyOrbitConfig.strikeArcBase * 0.55f);
            p.delay = EnergyOrbitConfig.strikeCharge + Math.min(index * EnergyOrbitConfig.strikeStagger, 0.20f);
            p.vx *= 0.10f;
            p.vy *= 0.10f;
            p.vz *= 0.10f;
            p.flashGlow = 0.30f;
            return;
        }

        p.state = ParticleState.COLLAPSE;
        p.strikeTarget = -1;
        p.delay = EnergyOrbitConfig.collapseCharge + Math.min(index * EnergyOrbitConfig.collapseStagger, 0.34f);
        p.vx *= 0.15f;
        p.vy *= 0.15f;
        p.vz *= 0.15f;
        p.flashGlow = pendingStyle == SpendStyle.DECAY ? 0.18f : 0.32f;
    }

    /** 由下标生成稳定的伪随机偏移（无分配、可复现）。 */
    private float jitter(int index, int mul, int mod, float amp) {
        return ((index * mul % mod) - mod / 2) * amp * Settings.scale;
    }

    /** 打牌瞬间的整体视觉反馈（按牌型不同，避免所有牌一个样）。 */
    private void emitSpendRipple(int started) {
        if (started <= 0 && pendingStyle != SpendStyle.PULSE) {
            return;
        }
        EnergyOrbitConfig.palette.rgbAt(0.5f, rgbTmp);
        float ringStart = EnergyOrbitConfig.rippleRingStart * Settings.scale;
        float ringEnd = EnergyOrbitConfig.rippleRingEnd * Settings.scale;
        float flashStart = EnergyOrbitConfig.rippleFlashStart * Settings.scale;
        float flashEnd = EnergyOrbitConfig.rippleFlashEnd * Settings.scale;
        float shockStart = EnergyOrbitConfig.shockStart * Settings.scale;
        float shockEnd = EnergyOrbitConfig.shockEnd * Settings.scale;
        switch (pendingStyle) {
            case GUARD:
                // 技能牌：细环 + 慢速大冲击波，形成“护盾展开”的量感
                RippleFX.ring(chestX, chestY, rgbTmp[0], rgbTmp[1], rgbTmp[2],
                        ringStart, ringEnd * 1.15f,
                        EnergyOrbitConfig.rippleRingAlpha, EnergyOrbitConfig.rippleRingLife);
                RippleFX.ring(chestX, chestY, rgbTmp[0], rgbTmp[1], rgbTmp[2],
                        shockStart, shockEnd, EnergyOrbitConfig.shockAlpha, EnergyOrbitConfig.shockLife);
                break;
            case INVOKE:
                RippleFX.ring(chestX, chestY, rgbTmp[0], rgbTmp[1], rgbTmp[2],
                        ringStart, ringEnd, EnergyOrbitConfig.rippleRingAlpha * 0.9f,
                        EnergyOrbitConfig.rippleRingLife * 1.1f);
                RippleFX.ring(chestX, chestY, rgbTmp[0], rgbTmp[1], rgbTmp[2],
                        shockStart, shockEnd * 0.9f, EnergyOrbitConfig.shockAlpha * 0.9f,
                        EnergyOrbitConfig.shockLife * 1.15f);
                RippleFX.flash(chestX, chestY + 20.0f * Settings.scale,
                        rgbTmp[0], rgbTmp[1], rgbTmp[2],
                        flashStart * 1.2f, flashEnd,
                        EnergyOrbitConfig.rippleFlashAlpha * 0.9f,
                        EnergyOrbitConfig.rippleFlashLife * 1.4f);
                break;
            case DECAY:
                RippleFX.flash(chestX, chestY, 0.62f, 0.24f, 0.42f,
                        flashStart, flashEnd, EnergyOrbitConfig.rippleFlashAlpha * 0.7f,
                        EnergyOrbitConfig.rippleFlashLife * 1.2f);
                RippleFX.ring(chestX, chestY, 0.55f, 0.20f, 0.38f,
                        shockStart * 0.8f, shockEnd * 0.7f,
                        EnergyOrbitConfig.shockAlpha * 0.85f, EnergyOrbitConfig.shockLife);
                break;
            case STRIKE:
                // 攻击牌：胸口“枪口焰”式的小闪光，随后粒子飞出去
                RippleFX.flash(chestX, chestY, rgbTmp[0], rgbTmp[1], rgbTmp[2],
                        flashStart * 1.1f, flashEnd,
                        EnergyOrbitConfig.rippleFlashAlpha * 0.8f,
                        EnergyOrbitConfig.rippleFlashLife);
                break;
            case PULSE:
            case GENERIC:
            default:
                RippleFX.ring(chestX, chestY, rgbTmp[0], rgbTmp[1], rgbTmp[2],
                        ringStart, ringEnd, EnergyOrbitConfig.rippleRingAlpha * 0.85f,
                        EnergyOrbitConfig.rippleRingLife);
                RippleFX.ring(chestX, chestY, rgbTmp[0], rgbTmp[1], rgbTmp[2],
                        shockStart, shockEnd * 0.85f, EnergyOrbitConfig.shockAlpha,
                        EnergyOrbitConfig.shockLife);
                break;
        }
    }

    /** 能量不足的拒绝反馈：全部粒子高频低幅抖动 + 红闪 + 极轻屏震。 */
    public void onPlayRejected() {
        if (!canReact() || rejectCooldownTimer > 0.0f) {
            return;
        }
        if (state == FeedbackState.TURN_END || state == FeedbackState.SHUTDOWN) {
            return;
        }

        rejectCooldownTimer = EnergyOrbitConfig.rejectCooldown;
        state = FeedbackState.REJECTING;
        stateTimer = EnergyOrbitConfig.rejectDuration;

        int cap = effectiveMax();
        for (int i = 0; i < cap; i++) {
            EnergyParticle p = particles[i];
            if (p.isDisplayed()) {
                p.rejectTimer = EnergyOrbitConfig.rejectDuration;
            }
        }
        RippleFX.ring(chestX, chestY, 1.00f, 0.28f, 0.22f,
                EnergyOrbitConfig.rippleRingStart * Settings.scale * 1.2f,
                EnergyOrbitConfig.rippleRingEnd * Settings.scale * 0.7f,
                EnergyOrbitConfig.rippleRingAlpha * 0.75f,
                EnergyOrbitConfig.rippleRingLife * 0.8f);
        shakeScreenLightly();
    }

    /** 回合结束：先外扩，再急速收拢隐藏；剩余能量对应的粒子会闪烁两次。 */
    public void onPlayerTurnEnd(int energyLeft) {
        if (!canReact()) {
            return;
        }
        state = FeedbackState.TURN_END;
        stateTimer = EnergyOrbitConfig.turnEndExpandDuration + EnergyOrbitConfig.turnEndCollapseDuration;

        awaitingTurnStart = true;
        endTurnEnergy = energyLeft;

        int wasted = Math.min(Math.max(energyLeft, 0), countDisplayed());
        int assigned = 0;
        int cap = effectiveMax();
        for (int i = 0; i < cap; i++) {
            EnergyParticle p = particles[i];
            if (!p.isDisplayed()) {
                continue;
            }
            p.state = ParticleState.TURN_END_OUT;
            p.stateTime = 0.0f;
            p.rejectTimer = 0.0f;
            p.delay = 0.0f;
            if (assigned < wasted) {
                p.flashCount = EnergyOrbitConfig.turnEndFlashCount;
                p.flashTimer = 0.0f;
                assigned++;
            } else {
                p.flashCount = 0;
                p.flashTimer = 0.0f;
            }
        }

        EnergyOrbitConfig.palette.rgbAt(0.5f, rgbTmp);
        RippleFX.ring(chestX, chestY, rgbTmp[0], rgbTmp[1], rgbTmp[2],
                EnergyOrbitConfig.rippleRingEnd * Settings.scale * 0.9f,
                EnergyOrbitConfig.rippleRingStart * Settings.scale,
                EnergyOrbitConfig.rippleRingAlpha * 0.6f,
                EnergyOrbitConfig.turnEndExpandDuration + 0.18f);
    }

    /** 回合开始：粒子从角色中心爆散，再以低阻尼弹簧弹回悬浮轨道。 */
    public void onPlayerTurnStart() {
        if (!EnergyOrbitConfig.enabled) {
            return;
        }
        AbstractPlayer p = AbstractDungeon.player;
        if (!isCombatContext(p)) {
            return;
        }
        shutdownLock = false;
        awaitingTurnStart = false;
        endTurnEnergy = -1;
        state = FeedbackState.TURN_START;
        stateTimer = EnergyOrbitConfig.turnStartBurstWindow;
        burstWindow = EnergyOrbitConfig.turnStartBurstWindow;

        EnergyOrbitConfig.palette.rgbAt(0.5f, rgbTmp);
        RippleFX.ring(chestX, chestY, rgbTmp[0], rgbTmp[1], rgbTmp[2],
                EnergyOrbitConfig.rippleRingStart * Settings.scale,
                EnergyOrbitConfig.rippleRingEnd * Settings.scale * 1.35f,
                EnergyOrbitConfig.rippleRingAlpha * 0.85f,
                EnergyOrbitConfig.rippleRingLife * 1.2f);
        RippleFX.ring(chestX, chestY, rgbTmp[0], rgbTmp[1], rgbTmp[2],
                EnergyOrbitConfig.shockStart * Settings.scale,
                EnergyOrbitConfig.shockEnd * Settings.scale * 1.2f,
                EnergyOrbitConfig.shockAlpha, EnergyOrbitConfig.shockLife);
    }

    /** 进入战斗：清空历史状态，重新开始。 */
    public void onBattleStart() {
        hardReset();
        shutdownLock = false;
        awaitingTurnStart = false;
        if (isCombatContext(AbstractDungeon.player)) {
            state = FeedbackState.IDLE;
        }
    }

    /** 战斗结束：粒子快速消散，随后彻底清理。 */
    public void onBattleEnd() {
        beginShutdown();
    }

    /** 角色死亡 / 放弃本局：立刻停止渲染并清理状态。 */
    public void onPlayerDeath() {
        hardReset();
    }

    /** 设置变更后立刻生效：回收超出上限的粒子、重新解析样式与配色。 */
    public void applySettings() {
        if (!EnergyOrbitConfig.enabled) {
            if (hasLiveState()) {
                hardReset();
            }
            gravityActive = false;
            return;
        }
        if (!EnergyOrbitConfig.interactionEnabled) {
            gravityActive = false;
            gravityPulseTimer = 0.0f;
        }

        int cap = effectiveMax();
        for (int i = cap; i < POOL_SIZE; i++) {
            if (particles[i].state != ParticleState.HIDDEN) {
                particles[i].hide();
            }
        }
        for (int i = 0; i < cap; i++) {
            EnergyParticle p = particles[i];
            if (p.state == ParticleState.HIDDEN) {
                continue;
            }
            p.shape = EnergyOrbitConfig.shape.resolve(p.shapeRoll);
            retint(p);
        }
    }

    // ==================================================================
    // 每帧更新
    // ==================================================================

    /** 每帧更新（由 {@code AbstractPlayer.update()} 的 Prefix 调用）。 */
    public void update(AbstractPlayer p) {
        if (p == null) {
            return;
        }

        // ---- 调试面板热键（默认 F2；移动端用设置面板里的开关）----
        if (EnergyOrbitConfig.debugKeyToggle && Gdx.input.isKeyJustPressed(Input.Keys.F2)) {
            EnergyOrbitConfig.debugOverlay = !EnergyOrbitConfig.debugOverlay;
            EnergyOrbitSettings.save();
        }

        if (playerRef != null && playerRef != p) {
            hardReset();
            shutdownLock = false;
        }
        playerRef = p;

        if (!EnergyOrbitConfig.enabled) {
            if (hasLiveState()) {
                hardReset();
            }
            gravityActive = false;
            return;
        }

        if (!isCombatContext(p)) {
            if (hasLiveState()) {
                hardReset();
            }
            shutdownLock = false;
            gravityActive = false;
            return;
        }

        AbstractRoom room = AbstractDungeon.getCurrRoom();
        if (room != null && room.isBattleOver && !shutdownLock) {
            beginShutdown();
        }

        float delta = Gdx.graphics.getDeltaTime();
        if (delta <= 0.0f) {
            return;
        }
        if (delta > 0.1f) {
            delta = 0.1f;
        }

        if (state == FeedbackState.INACTIVE && !shutdownLock) {
            state = FeedbackState.IDLE;
        }

        chestX = p.drawX;
        chestY = p.drawY + CHEST_OFFSET * Settings.scale;

        updatePointerInteraction(p);

        if (!shutdownLock) {
            syncEnergy(EnergyPanel.getCurrentEnergy());
        }

        long startNanos = System.nanoTime();
        accumulator += delta;
        int steps = 0;
        while (accumulator >= FIXED_STEP && steps < MAX_STEPS_PER_FRAME) {
            simulate(FIXED_STEP);
            accumulator -= FIXED_STEP;
            steps++;
        }
        if (steps >= MAX_STEPS_PER_FRAME) {
            accumulator = 0.0f;
        }

        project(p);
        float ms = (System.nanoTime() - startNanos) / 1000000.0f;
        debugSimMs = debugSimMs * 0.9f + ms * 0.1f;

        if (state == FeedbackState.SHUTDOWN && countVisible() == 0 && RippleFX.activeCount == 0) {
            hardReset();
            shutdownLock = true;
        }
    }

    /** 指针交互：按住指针并靠近角色时，粒子被吸向指针。 */
    private void updatePointerInteraction(AbstractPlayer p) {
        boolean wasActive = gravityActive;
        gravityActive = false;

        if (!EnergyOrbitConfig.interactionEnabled
                || state == FeedbackState.INACTIVE
                || state == FeedbackState.SHUTDOWN) {
            return;
        }

        // 桌面端：鼠标左键；移动端：触摸
        boolean pressed = InputHelper.isMouseDown || Gdx.input.isTouched();
        if (!pressed) {
            return;
        }
        if (p.isDraggingCard || p.hoveredCard != null || AbstractDungeon.isScreenUp) {
            return;
        }

        float dx = InputHelper.mX - chestX;
        float dy = InputHelper.mY - chestY;
        float limit = EnergyOrbitConfig.gravityRadius * Settings.scale;
        if (dx * dx + dy * dy > limit * limit) {
            return;
        }

        gravityX = dx;
        gravityY = dy;
        gravityActive = true;
        if (!wasActive) {
            gravityPulseTimer = EnergyOrbitConfig.gravityTapDuration;
        }
    }

    // ==================================================================
    // 能量同步
    // ==================================================================

    /** 把粒子数量同步到当前能量（增加时逐个飞入，减少时收缩淡出）。 */
    private void syncEnergy(int energy) {
        if (shutdownLock) {
            return;
        }
        lastEnergy = energy;

        if (awaitingTurnStart) {
            if (energy != endTurnEnergy) {
                awaitingTurnStart = false;
            } else {
                debugTargetCount = 0;
                return;
            }
        }

        int cap = effectiveMax();
        int target = Math.max(0, Math.min(energy, cap));
        debugTargetCount = target;

        int displayed = countDisplayed();
        if (displayed < target) {
            int toSpawn = target - displayed;
            if (burstWindow > 0.0f) {
                for (int i = 0; i < toSpawn; i++) {
                    spawnBurst();
                }
            } else {
                int budget = Math.min(toSpawn, 2);
                for (int i = 0; i < budget; i++) {
                    spawnInward();
                }
                if (gainRingCooldown <= 0.0f && state != FeedbackState.TURN_START) {
                    gainRingCooldown = EnergyOrbitConfig.gainRingCooldown;
                    EnergyOrbitConfig.palette.rgbAt(0.5f, rgbTmp);
                    RippleFX.ring(chestX, chestY, rgbTmp[0], rgbTmp[1], rgbTmp[2],
                            EnergyOrbitConfig.shockEnd * Settings.scale * 0.9f,
                            EnergyOrbitConfig.shockStart * Settings.scale,
                            EnergyOrbitConfig.shockAlpha * 0.85f,
                            EnergyOrbitConfig.shockLife);
                }
            }
        } else if (displayed > target) {
            retireExcess(displayed - target);
        }
    }

    /** 让多余粒子淡出（非打牌导致的能量损失）。 */
    private void retireExcess(int excess) {
        int cap = effectiveMax();
        for (int i = 0; i < cap && excess > 0; i++) {
            collapseCursor = (collapseCursor + 1) % cap;
            EnergyParticle p = particles[collapseCursor];
            if (!p.isDisplayed()) {
                continue;
            }
            p.state = ParticleState.DESPAWN;
            p.stateTime = 0.0f;
            p.rejectTimer = 0.0f;
            p.flashCount = 1;
            p.fadeTime = 0.0f;
            excess--;
        }
    }

    // ==================================================================
    // 物理推进
    // ==================================================================

    private void simulate(float dt) {
        time += dt;

        // ---- 全局状态机计时 ----
        if (stateTimer > 0.0f) {
            stateTimer -= dt;
            if (stateTimer <= 0.0f) {
                stateTimer = 0.0f;
                if (state == FeedbackState.COLLAPSING || state == FeedbackState.REJECTING
                        || state == FeedbackState.TURN_START) {
                    state = FeedbackState.IDLE;
                }
            }
        }
        if (finishPulseTimer > 0.0f) {
            finishPulseTimer -= dt;
            if (finishPulseTimer <= 0.0f) {
                finishPulseTimer = 0.0f;
                // 吸满后从胸口炸开的收束冲击波
                EnergyOrbitConfig.palette.rgbAt(0.5f, rgbTmp);
                RippleFX.ring(chestX, chestY, rgbTmp[0], rgbTmp[1], rgbTmp[2],
                        EnergyOrbitConfig.shockStart * Settings.scale,
                        EnergyOrbitConfig.shockEnd * Settings.scale * 1.25f,
                        EnergyOrbitConfig.shockAlpha * 1.1f,
                        EnergyOrbitConfig.shockLife);
                RippleFX.flash(chestX, chestY, rgbTmp[0], rgbTmp[1], rgbTmp[2],
                        EnergyOrbitConfig.rippleFlashStart * Settings.scale * 1.3f,
                        EnergyOrbitConfig.rippleFlashEnd * Settings.scale,
                        EnergyOrbitConfig.rippleFlashAlpha * 0.9f,
                        EnergyOrbitConfig.rippleFlashLife * 1.2f);
            }
        }
        if (burstWindow > 0.0f) {
            burstWindow = Math.max(0.0f, burstWindow - dt);
        }
        if (rejectCooldownTimer > 0.0f) {
            rejectCooldownTimer -= dt;
        }
        if (gravityPulseTimer > 0.0f) {
            gravityPulseTimer = Math.max(0.0f, gravityPulseTimer - dt);
        }
        if (gainRingCooldown > 0.0f) {
            gainRingCooldown -= dt;
        }
        RippleFX.update(dt);

        int cap = effectiveMax();
        float boost = gravityPulseTimer > 0.0f ? EnergyOrbitConfig.gravityTapBoost : 1.0f;

        // ---- 1) 悬浮 / 爆散：锚点、弹簧、噪声、指针引力 ----
        for (int i = 0; i < cap; i++) {
            EnergyParticle p = particles[i];
            if (!p.isDisplayed()) {
                continue;
            }
            ParticleDynamics.computeAnchor(p, time);
            float stiff = 1.0f;
            float damp = 1.0f;
            if (p.state == ParticleState.BURST) {
                stiff = EnergyOrbitConfig.burstStiffnessScale;
                damp = EnergyOrbitConfig.burstDampingScale;
            }
            ParticleDynamics.accumulateSpring(p, stiff, damp);
            ParticleDynamics.accumulateNoise(p, time);
            if (gravityActive) {
                ParticleDynamics.accumulatePointerGravity(p, gravityX, gravityY, boost);
            }
            p.stateTime += dt;
            if (p.state == ParticleState.BURST && p.stateTime > EnergyOrbitConfig.burstSettleTime) {
                p.state = ParticleState.ORBIT;
                p.stateTime = 0.0f;
            }
        }

        // ---- 2) 粒子间短程斥力 ----
        ParticleDynamics.applyRepulsion(particles, cap);

        // ---- 3) 积分 + 悬浮类的外观推进 ----
        for (int i = 0; i < cap; i++) {
            EnergyParticle p = particles[i];
            if (!p.isDisplayed()) {
                continue;
            }
            ParticleDynamics.integrate(p, dt);
            if (p.alpha < 1.0f) {
                p.alpha = Math.min(1.0f, p.alpha + EnergyOrbitConfig.fadeInSpeed * dt);
            }
            if (p.scale < 1.0f) {
                p.scale = Math.min(1.0f, p.scale + dt * 3.0f);
            }
            if (p.rejectTimer > 0.0f) {
                p.rejectTimer = Math.max(0.0f, p.rejectTimer - dt);
            }
            p.rotation += p.spinVelocity * dt;
            p.flashGlow *= 0.94f;
        }

        // ---- 4) 反馈状态 ----
        for (int i = 0; i < cap; i++) {
            EnergyParticle p = particles[i];
            switch (p.state) {
                case COLLAPSE:
                    stepCollapse(p, dt);
                    break;
                case STRIKE:
                    stepStrike(p, dt);
                    break;
                case DESPAWN:
                    stepDespawn(p, dt);
                    break;
                case TURN_END_OUT:
                    stepTurnEndOut(p, dt);
                    break;
                case TURN_END_IN:
                    stepTurnEndIn(p, dt);
                    break;
                default:
                    break;
            }
        }
    }

    /** 打牌消耗（技能 / 能力 / 诅咒）：蓄力 → 按风格坍缩。 */
    private void stepCollapse(EnergyParticle p, float dt) {
        if (p.delay > 0.0f) {
            // 蓄力：先被“压住”，同时迅速变亮（有停顿才有重量感）
            p.delay -= dt;
            p.x *= 0.988f;
            p.y *= 0.988f;
            p.z *= 0.988f;
            p.scale = Math.max(0.6f, p.scale * 0.995f);
            p.flashGlow = Math.min(1.0f, p.flashGlow + dt * 4.0f);
            return;
        }
        p.stateTime += dt;

        switch (p.spendStyle) {
            case GUARD:
                ParticleDynamics.collapseGuardStep(p, dt);
                break;
            case INVOKE:
                ParticleDynamics.collapseRiseStep(p, dt);
                break;
            case DECAY:
                ParticleDynamics.collapseDecayStep(p, dt);
                break;
            default:
                ParticleDynamics.collapseStep(p, dt);
                break;
        }

        float progress = p.stateTime / EnergyOrbitConfig.collapseDuration;
        if (progress >= 1.0f) {
            p.hide();
            return;
        }
        if (p.spendStyle == SpendStyle.INVOKE) {
            p.scale = Math.max(0.05f, 1.0f - progress * progress * 0.9f);
            p.alpha = 1.0f - progress * progress * progress;
        } else if (p.spendStyle == SpendStyle.GUARD) {
            p.scale = Math.max(0.05f, 1.0f - progress * 0.85f);
            p.alpha = 1.0f - progress * progress * progress;
        } else if (p.spendStyle == SpendStyle.DECAY) {
            p.scale = Math.max(0.05f, 1.0f - progress * 1.05f);
            p.alpha = 1.0f - progress;
        } else {
            p.scale = Math.max(0.05f, 1.0f - progress * 0.95f);
            p.alpha = 1.0f - progress * progress;
        }
        p.rotation += p.spinVelocity * dt * 2.0f;
        p.flashGlow = Math.max(p.flashGlow * 0.985f, 0.42f * (1.0f - progress));
    }

    /** 攻击牌：蓄力 → 加速俯冲（带弧线）→ 命中放出闪光与冲击环。 */
    private void stepStrike(EnergyParticle p, float dt) {
        if (p.delay > 0.0f) {
            p.delay -= dt;
            // 起飞前先向胸口收一下并变亮，蓄力感更强
            p.x *= 0.986f;
            p.y *= 0.986f;
            p.scale = Math.max(0.7f, p.scale * 0.995f);
            p.flashGlow = Math.min(1.0f, p.flashGlow + dt * 4.5f);
            return;
        }
        p.stateTime += dt;
        ParticleDynamics.strikeStep(p, dt);

        float progress = Math.min(1.0f, p.stateTime / EnergyOrbitConfig.strikeDuration);
        p.scale = Math.max(0.42f, 1.0f - progress * 0.5f);
        p.alpha = 1.0f;
        p.rotation += p.spinVelocity * dt * 3.0f;
        p.flashGlow = Math.max(p.flashGlow * 0.99f, 0.5f * progress * progress);

        float dx = p.strikeX - p.x;
        float dy = p.strikeY - p.y;
        float dSq = dx * dx + dy * dy;
        float hit = EnergyOrbitConfig.strikeHitRadius * Settings.scale;
        if (dSq <= hit * hit || p.stateTime > EnergyOrbitConfig.strikeDuration * 1.3f) {
            hitEffect(p);
            p.hide();
        }
    }

    /** 攻击牌命中目标时的效果：闪光 + 每个目标一次冲击环 + 一次大冲击波。 */
    private void hitEffect(EnergyParticle p) {
        float wx = chestX + p.strikeX;
        float wy = chestY + p.strikeY;
        RippleFX.flash(wx, wy, p.tintR, p.tintG, p.tintB,
                EnergyOrbitConfig.rippleFlashStart * Settings.scale,
                EnergyOrbitConfig.rippleFlashEnd * Settings.scale,
                EnergyOrbitConfig.rippleFlashAlpha,
                EnergyOrbitConfig.rippleFlashLife);
        if (p.strikeTarget >= 0 && p.strikeTarget < MAX_TARGETS && !targetRingDone[p.strikeTarget]) {
            targetRingDone[p.strikeTarget] = true;
            RippleFX.ring(wx, wy, p.tintR, p.tintG, p.tintB,
                    EnergyOrbitConfig.rippleRingStart * Settings.scale,
                    EnergyOrbitConfig.rippleRingEnd * Settings.scale * 1.1f,
                    EnergyOrbitConfig.rippleRingAlpha,
                    EnergyOrbitConfig.rippleRingLife);
            RippleFX.ring(wx, wy, p.tintR, p.tintG, p.tintB,
                    EnergyOrbitConfig.shockStart * Settings.scale,
                    EnergyOrbitConfig.shockEnd * Settings.scale,
                    EnergyOrbitConfig.shockAlpha,
                    EnergyOrbitConfig.shockLife);
        }
    }

    /** 能量减少 / 战斗结束：收缩并最后闪一下。 */
    private void stepDespawn(EnergyParticle p, float dt) {
        float duration = p.fadeTime > 0.0f ? p.fadeTime : EnergyOrbitConfig.despawnDuration;
        p.stateTime += dt;
        float progress = p.stateTime / duration;
        if (progress >= 1.0f) {
            if (p.flashCount > 0) {
                p.flashCount = 0;
                RippleFX.flash(chestX + p.x, chestY + p.y, p.tintR, p.tintG, p.tintB,
                        EnergyOrbitConfig.rippleFlashStart * Settings.scale * 0.55f,
                        EnergyOrbitConfig.rippleFlashEnd * Settings.scale,
                        EnergyOrbitConfig.rippleFlashAlpha * 0.7f,
                        EnergyOrbitConfig.rippleFlashLife * 0.8f);
            }
            p.hide();
            return;
        }
        float e = 1.0f - progress;
        p.scale = Math.max(0.05f, e * e * 0.7f + 0.3f * e);
        p.alpha = e * e;
        p.flashGlow = Math.min(1.0f, p.flashGlow + dt * 2.4f);
        p.rotation += p.spinVelocity * dt * 3.0f;
        p.y -= 30.0f * Settings.scale * dt;
    }

    /** 回合结束：外扩。 */
    private void stepTurnEndOut(EnergyParticle p, float dt) {
        p.stateTime += dt;
        ParticleDynamics.expandStep(p, dt);
        updateFlash(p, dt);
        if (p.stateTime >= EnergyOrbitConfig.turnEndExpandDuration) {
            p.state = ParticleState.TURN_END_IN;
            p.stateTime = 0.0f;
        }
    }

    /** 回合结束：急速收拢并淡出隐藏。 */
    private void stepTurnEndIn(EnergyParticle p, float dt) {
        p.stateTime += dt;
        ParticleDynamics.collapseStep(p, dt);
        float progress = p.stateTime / EnergyOrbitConfig.turnEndCollapseDuration;
        if (progress >= 1.0f) {
            p.hide();
            return;
        }
        p.scale = Math.max(0.05f, 1.0f - progress * 0.9f);
        p.alpha = 1.0f - progress;
        updateFlash(p, dt);
    }

    /** 剩余能量的闪烁暗示（两次短闪）。 */
    private void updateFlash(EnergyParticle p, float dt) {
        if (p.flashCount <= 0) {
            return;
        }
        p.flashTimer += dt;
        float period = 0.16f;
        if (p.flashTimer >= period * p.flashCount) {
            p.flashCount = 0;
            p.flashGlow = 0.0f;
            return;
        }
        float phase = (p.flashTimer % period) / period;
        p.flashGlow = (float) Math.sin(phase * MathUtils.PI);
    }

    // ==================================================================
    // 伪 3D 投影
    // ==================================================================

    /** 把伪 3D 坐标投影到屏幕坐标，并缓存尺寸 / 透明度。 */
    private void project(AbstractPlayer p) {
        chestX = p.drawX;
        chestY = p.drawY + CHEST_OFFSET * Settings.scale;

        int cap = effectiveMax();
        int active = 0;
        for (int i = 0; i < cap; i++) {
            EnergyParticle q = particles[i];
            if (q.state == ParticleState.HIDDEN) {
                continue;
            }
            active++;

            q.prevSx = q.sx;
            q.prevSy = q.sy;
            q.prevSsize = q.ssize;

            float depth = EnergyOrbitConfig.focalLength / (EnergyOrbitConfig.focalLength + q.z);
            if (depth < 0.15f) {
                depth = 0.15f;
            } else if (depth > 3.0f) {
                depth = 3.0f;
            }

            float px = chestX + q.x * depth;
            float py = chestY + q.y * depth;

            // 能量不足：高频低幅抖动直接叠加在投影上
            if (q.rejectTimer > 0.0f) {
                float k = Math.min(1.0f, q.rejectTimer / EnergyOrbitConfig.rejectDuration);
                float amp = EnergyOrbitConfig.rejectJitter * Settings.scale * k;
                px += MathUtils.sin(time * 96.0f + q.seed * 7.3f) * amp;
                py += MathUtils.cos(time * 113.0f + q.seed * 5.1f) * amp;
            }

            q.sx = px;
            q.sy = py;
            q.ssize = EnergyOrbitConfig.particleSize * Settings.scale * depth * q.scale;
            q.salpha = q.alpha * (0.55f + 0.45f * Math.min(1.0f, depth));
        }
        debugActiveCount = active;
    }

    // ==================================================================
    // 渲染
    // ==================================================================

    /** 绘制粒子层（由 {@code AbstractPlayer.render()} 的 Postfix 调用）。 */
    public void render(SpriteBatch sb, AbstractPlayer p) {
        if (sb == null || p == null) {
            return;
        }
        if (!EnergyOrbitConfig.enabled || state == FeedbackState.INACTIVE) {
            return;
        }
        if (!isCombatContext(p)) {
            return;
        }
        ParticleRenderer.render(sb, particles, effectiveMax(), time,
                gravityActive, chestX + gravityX, chestY + gravityY);
    }

    /** 绘制冲击环 / 闪光 / 冲击波（由 {@code AbstractDungeon.render()} 的 Postfix 调用）。 */
    public void renderOverlayEffects(SpriteBatch sb) {
        if (sb == null || !EnergyOrbitConfig.enabled || state == FeedbackState.INACTIVE) {
            return;
        }
        if (AbstractDungeon.isScreenUp || !isCombatContext(AbstractDungeon.player)) {
            return;
        }
        ParticleRenderer.renderRipples(sb);
    }

    /** 调试面板（同样在最上层）。 */
    public void renderDebugOverlay(SpriteBatch sb) {
        if (!EnergyOrbitConfig.debugOverlay || state == FeedbackState.INACTIVE || sb == null) {
            return;
        }
        debugText.setLength(0);
        debugText.append("ENERGY ORBIT DEBUG  (F2 / mod settings)\n");
        debugText.append("energy=").append(lastEnergy)
                .append("  target=").append(debugTargetCount)
                .append("  active=").append(debugActiveCount)
                .append("  cap=").append(effectiveMax())
                .append("  fx=").append(RippleFX.activeCount).append('\n');
        debugText.append("state=").append(state.name())
                .append("  style=").append(pendingStyle.name())
                .append("  timer=").append(round3(stateTimer)).append('\n');
        debugText.append("shape=").append(EnergyOrbitConfig.shape.name())
                .append("  palette=").append(EnergyOrbitConfig.palette.name())
                .append("  bright=").append(round3(EnergyOrbitConfig.brightness))
                .append("  size=").append((int) EnergyOrbitConfig.particleSize)
                .append("  orbitR=").append((int) EnergyOrbitConfig.orbitRadius).append('\n');
        debugText.append("trail=").append(EnergyOrbitConfig.trailEnabled ? round3(EnergyOrbitConfig.trailLength) : "off")
                .append("  gravity=").append(gravityActive ? "ON" : "off")
                .append("  fps=").append(Gdx.graphics.getFramesPerSecond())
                .append("  sim=").append(round3(debugSimMs)).append(" ms");
        ParticleRenderer.renderDebugOverlay(sb, debugText.toString());
    }

    private float round3(float v) {
        return (float) ((int) (v * 1000.0f)) / 1000.0f;
    }

    // ==================================================================
    // 内部工具
    // ==================================================================

    /** 当前有效粒子上限（受配置与对象池容量双重限制）。 */
    public int effectiveMax() {
        int cap = EnergyOrbitConfig.maxParticles;
        if (cap < 0) {
            cap = 0;
        }
        return Math.min(cap, POOL_SIZE);
    }

    private int countDisplayed() {
        int cap = effectiveMax();
        int n = 0;
        for (int i = 0; i < cap; i++) {
            if (particles[i].isDisplayed()) {
                n++;
            }
        }
        return n;
    }

    private int countVisible() {
        int cap = effectiveMax();
        int n = 0;
        for (int i = 0; i < cap; i++) {
            if (particles[i].isVisible()) {
                n++;
            }
        }
        return n;
    }

    private boolean hasLiveState() {
        return state != FeedbackState.INACTIVE || countVisible() > 0 || RippleFX.activeCount > 0;
    }

    /** 是否可以响应反馈事件（战斗内、未收尾、玩家存活）。 */
    private boolean canReact() {
        if (!EnergyOrbitConfig.enabled || shutdownLock) {
            return false;
        }
        return isCombatContext(playerRef != null ? playerRef : AbstractDungeon.player);
    }

    /** 是否处于“应该显示能量粒子”的战斗上下文。 */
    private boolean isCombatContext(AbstractPlayer p) {
        if (p == null || AbstractDungeon.player != p) {
            return false;
        }
        if (p.isDead || p.isDying) {
            return false;
        }
        AbstractRoom room = AbstractDungeon.getCurrRoom();
        if (room == null || room.phase != AbstractRoom.RoomPhase.COMBAT) {
            return false;
        }
        return AbstractDungeon.screen != AbstractDungeon.CurrentScreen.DEATH;
    }

    /** 开始收尾：粒子快速消散，随后由 update() 清理成 INACTIVE。 */
    private void beginShutdown() {
        if (shutdownLock) {
            return;
        }
        shutdownLock = true;
        state = FeedbackState.SHUTDOWN;
        stateTimer = 0.0f;
        burstWindow = 0.0f;
        finishPulseTimer = 0.0f;
        gravityActive = false;
        gravityPulseTimer = 0.0f;
        int cap = effectiveMax();
        for (int i = 0; i < cap; i++) {
            EnergyParticle p = particles[i];
            if (p.state == ParticleState.HIDDEN) {
                continue;
            }
            // 正在俯冲的攻击粒子让它飞完（击杀一击的命中冲击不会被砍掉）
            if (p.state == ParticleState.STRIKE) {
                continue;
            }
            p.state = ParticleState.DESPAWN;
            p.stateTime = 0.0f;
            p.rejectTimer = 0.0f;
            p.flashCount = 0;
            p.fadeTime = EnergyOrbitConfig.battleEndFadeDuration;
        }
    }

    /** 无条件彻底重置：清空全部粒子、特效与状态机。 */
    private void hardReset() {
        for (int i = 0; i < POOL_SIZE; i++) {
            particles[i].hide();
        }
        RippleFX.reset();
        state = FeedbackState.INACTIVE;
        stateTimer = 0.0f;
        burstWindow = 0.0f;
        rejectCooldownTimer = 0.0f;
        gainRingCooldown = 0.0f;
        finishPulseTimer = 0.0f;
        accumulator = 0.0f;
        lastEnergy = -1;
        energyBeforeCard = -1;
        collapseCursor = 0;
        awaitingTurnStart = false;
        endTurnEnergy = -1;
        gravityActive = false;
        gravityPulseTimer = 0.0f;
        pendingStyle = SpendStyle.GENERIC;
        targetCount = 0;
        debugTargetCount = 0;
        debugActiveCount = 0;
    }

    // ---------------- 生成 / 回收 ----------------

    private EnergyParticle freeParticle() {
        int cap = effectiveMax();
        for (int i = 0; i < cap; i++) {
            if (particles[i].state == ParticleState.HIDDEN) {
                return particles[i];
            }
        }
        return null;
    }

    /** 按当前配色方案给粒子重新上色（改设置时立即生效）。 */
    private void retint(EnergyParticle p) {
        EnergyOrbitConfig.palette.rgbAt(p.tintT, rgbTmp);
        p.tintR = rgbTmp[0];
        p.tintG = rgbTmp[1];
        p.tintB = rgbTmp[2];
    }

    /** 初始化逐粒子的轨道/外观随机参数（不使用 Random，避免分配）。 */
    private void initOrbitParams(EnergyParticle p) {
        p.orbitAngle = nextFloat() * MathUtils.PI2;
        p.orbitRadiusScale = 0.72f + nextFloat() * 0.50f;
        p.orbitHeightScale = 0.30f + nextFloat() * 0.95f;
        p.bobPhase = nextFloat() * MathUtils.PI2;
        p.bobSpeed = 0.65f + nextFloat() * 0.85f;
        p.spinScale = 0.60f + nextFloat() * 0.80f;
        p.seed = nextFloat() * 100.0f;
        p.spinVelocity = (nextFloat() - 0.5f) * 2.0f * EnergyOrbitConfig.shapeSpinSpeed;
        p.tintT = nextFloat();
        retint(p);
        p.shapeRoll = nextFloat();
        p.shape = EnergyOrbitConfig.shape.resolve(p.shapeRoll);
        p.spendStyle = SpendStyle.GENERIC;
        p.strikeTarget = -1;
        p.strikeArc = 0.0f;
        p.rejectTimer = 0.0f;
        p.flashCount = 0;
        p.flashTimer = 0.0f;
        p.flashGlow = 0.0f;
        p.delay = 0.0f;
        p.stateTime = 0.0f;
        p.rotation = nextFloat() * 360.0f;
        p.fadeTime = 0.0f;
        p.sx = 0.0f;
        p.sy = 0.0f;
        p.ssize = 0.0f;
        p.salpha = 0.0f;
        p.prevSx = 0.0f;
        p.prevSy = 0.0f;
        p.prevSsize = 0.0f;
    }

    /** 常规生成：出现在轨道锚点上并淡入。 */
    private void spawnOrbit() {
        EnergyParticle p = freeParticle();
        if (p == null) {
            return;
        }
        initOrbitParams(p);
        ParticleDynamics.computeAnchor(p, time);
        p.state = ParticleState.ORBIT;
        p.x = p.ax;
        p.y = p.ay;
        p.z = p.az;
        p.vx = (nextFloat() - 0.5f) * 40.0f;
        p.vy = (nextFloat() - 0.5f) * 40.0f;
        p.vz = (nextFloat() - 0.5f) * 40.0f;
        p.alpha = 0.0f;
        p.scale = 0.55f;
    }

    /** 能量增加：从外圈生成并向内飞入。 */
    private void spawnInward() {
        EnergyParticle p = freeParticle();
        if (p == null) {
            return;
        }
        initOrbitParams(p);
        p.state = ParticleState.ORBIT;
        float angle = nextFloat() * MathUtils.PI2;
        float radius = EnergyOrbitConfig.inwardSpawnRadius * Settings.scale * (0.8f + nextFloat() * 0.5f);
        p.x = MathUtils.cos(angle) * radius;
        p.y = MathUtils.sin(angle) * radius * 0.75f + 40.0f * Settings.scale;
        p.z = (nextFloat() - 0.5f) * 60.0f * Settings.scale;
        float speed = EnergyOrbitConfig.inwardSpawnSpeed * Settings.scale * (0.75f + nextFloat() * 0.5f);
        p.vx = -MathUtils.cos(angle) * speed;
        p.vy = -MathUtils.sin(angle) * speed * 0.75f;
        p.vz = (nextFloat() - 0.5f) * speed * 0.3f;
        p.alpha = 0.15f;
        p.scale = 0.5f;
    }

    /** 回合开始爆散：从角色中心向外抛出，再被弹簧拉回轨道。 */
    private void spawnBurst() {
        EnergyParticle p = freeParticle();
        if (p == null) {
            return;
        }
        initOrbitParams(p);
        p.state = ParticleState.BURST;
        float s = Settings.scale;
        p.x = (nextFloat() - 0.5f) * 14.0f * s;
        p.y = (nextFloat() - 0.5f) * 14.0f * s;
        p.z = (nextFloat() - 0.5f) * 14.0f * s;
        float angle = nextFloat() * MathUtils.PI2;
        float speed = EnergyOrbitConfig.turnStartBurstSpeed * s * (0.55f + nextFloat() * 0.80f);
        p.vx = MathUtils.cos(angle) * speed;
        p.vz = MathUtils.sin(angle) * speed * 0.8f;
        p.vy = (nextFloat() - 0.35f) * speed * 0.75f;
        p.alpha = 0.15f;
        p.scale = 0.35f;
    }

    /** 0 费出牌：把现存粒子轻轻推开一下（配合脉冲环）。 */
    private void pulseOutward() {
        int cap = effectiveMax();
        float push = 130.0f * Settings.scale;
        for (int i = 0; i < cap; i++) {
            EnergyParticle p = particles[i];
            if (!p.isDisplayed()) {
                continue;
            }
            float d = (float) Math.sqrt(p.x * p.x + p.y * p.y) + 0.001f;
            p.vx += p.x / d * push;
            p.vy += p.y / d * push;
            p.flashGlow = Math.max(p.flashGlow, 0.5f);
        }
    }

    // ---------------- 音效 / 屏震 ----------------

    /** 短促“吮吸”音效：与消耗启动同帧触发。 */
    private void playCollapseSound() {
        if (CardCrawlGame.sound == null) {
            return;
        }
        CardCrawlGame.sound.playAV(EnergyOrbitConfig.collapseSoundKey,
                EnergyOrbitConfig.collapseSoundPitch, EnergyOrbitConfig.collapseSoundVolume);
    }

    /** 极轻量屏幕震动（原版 ScreenShake 的 mildRumble）。 */
    private void shakeScreenLightly() {
        if (CardCrawlGame.screenShake == null) {
            return;
        }
        CardCrawlGame.screenShake.mildRumble(EnergyOrbitConfig.rejectShakeDuration);
    }

    // ---------------- 无分配随机 ----------------

    /** xorshift32：避免使用 java.util.Random 造成的状态与分配开销。 */
    private float nextFloat() {
        rngState ^= rngState << 13;
        rngState ^= rngState >>> 17;
        rngState ^= rngState << 5;
        return (rngState & 0x7FFFFFFF) / (float) 0x7FFFFFFF;
    }

    // ---------------- 只读查询 ----------------

    public FeedbackState getState() {
        return state;
    }

    public boolean isActive() {
        return state != FeedbackState.INACTIVE;
    }

    public boolean isGravityActive() {
        return gravityActive;
    }
}
