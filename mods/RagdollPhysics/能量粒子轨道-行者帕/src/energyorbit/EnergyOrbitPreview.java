package energyorbit;

import basemod.IUIElement;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.input.InputHelper;

/**
 * 设置面板里的实时可交互预览舞台。
 *
 * <p>它是一套真正跑起来的迷你粒子系统：复用 {@link ParticleDynamics} 的弹簧-阻尼、
 * 斥力、噪声与指针引力，以及 {@link ParticleRenderer} 的几何纹理、
 * {@link TrailFx} 的常驻拖尾、{@link RippleRenderer} 的冲击波，
 * 因此面板里看到的亮度、颜色、样式、尺寸、轨道半径、拖尾长度与冲击波都与战斗里一致。</p>
 *
 * <p>交互：舞台内按下 → 炸开冲击波并把粒子推开；按住拖动 → 粒子被吸向指针（同战斗内公式）；松开回弹。</p>
 */
final class EnergyOrbitPreview implements IUIElement {

    /** 演示粒子数（相当于 5 点能量的手感）。 */
    private static final int POOL = 9;

    private final EnergyParticle[] parts = new EnergyParticle[POOL];
    private final float[] rgbTmp = new float[3];

    private float designX;
    private float designY;
    private float designW;
    private float designH;

    /** 屏幕坐标（左下角 + 宽高）与舞台中心。 */
    private float x, y, w, h, cx, cy;

    private float time = 0.0f;
    private int rngState = 0x5DEECE6D;
    private boolean holding = false;
    private float gx = 0.0f;
    private float gy = 0.0f;
    private float tapBoost = 0.0f;

    private final String hint;

    EnergyOrbitPreview(float designX, float designY, float designW, float designH) {
        for (int i = 0; i < POOL; i++) {
            parts[i] = new EnergyParticle();
        }
        this.designX = designX;
        this.designY = designY;
        this.designW = designW;
        this.designH = designH;
        this.hint = EnergyOrbitL10n.t("按住拖动吸引 · 点一下冲击", "Hold & drag · Tap to burst");
        applyGeometry();
        respawnAll();
    }

    private void applyGeometry() {
        x = designX * Settings.scale;
        y = designY * Settings.scale;
        w = designW * Settings.scale;
        h = designH * Settings.scale;
        cx = x + w * 0.5f;
        cy = y + h * 0.5f;
    }

    private float rand() {
        rngState ^= rngState << 13;
        rngState ^= rngState >>> 17;
        rngState ^= rngState << 5;
        return (rngState & 0x7FFFFFFF) / (float) 0x7FFFFFFF;
    }

    /** 重新初始化全部演示粒子。 */
    private void respawnAll() {
        for (int i = 0; i < POOL; i++) {
            EnergyParticle p = parts[i];
            p.hide();
            p.orbitAngle = rand() * MathUtils.PI2;
            p.orbitRadiusScale = 0.62f + rand() * 0.42f;
            p.orbitHeightScale = 0.25f + rand() * 0.85f;
            p.bobPhase = rand() * MathUtils.PI2;
            p.bobSpeed = 0.65f + rand() * 0.85f;
            p.spinScale = 0.60f + rand() * 0.80f;
            p.seed = rand() * 100.0f;
            p.spinVelocity = (rand() - 0.5f) * 2.0f * EnergyOrbitConfig.shapeSpinSpeed;
            p.tintT = rand();
            EnergyOrbitConfig.palette.rgbAt(p.tintT, rgbTmp);
            p.tintR = rgbTmp[0];
            p.tintG = rgbTmp[1];
            p.tintB = rgbTmp[2];
            p.shapeRoll = rand();
            p.shape = EnergyOrbitConfig.shape.resolve(p.shapeRoll);
            p.rotation = rand() * 360.0f;
            p.state = ParticleState.ORBIT;
            p.stateTime = 0.0f;
            ParticleDynamics.computeAnchor(p, time);
            p.x = p.ax;
            p.y = p.ay;
            p.z = p.az;
            p.alpha = 0.9f;
            p.scale = 1.0f;
        }
    }

    /** 设置改变后刷新配色与样式（保持位置，立刻变化）。 */
    void refreshLook() {
        for (int i = 0; i < POOL; i++) {
            EnergyParticle p = parts[i];
            p.shape = EnergyOrbitConfig.shape.resolve(p.shapeRoll);
            EnergyOrbitConfig.palette.rgbAt(p.tintT, rgbTmp);
            p.tintR = rgbTmp[0];
            p.tintG = rgbTmp[1];
            p.tintB = rgbTmp[2];
        }
    }

    @Override
    public void update() {
        float dt = Gdx.graphics.getDeltaTime();
        if (dt <= 0.0f) {
            return;
        }
        if (dt > 0.05f) {
            dt = 0.05f;
        }
        time += dt;
        if (tapBoost > 0.0f) {
            tapBoost = Math.max(0.0f, tapBoost - dt);
        }

        boolean pressed = InputHelper.isMouseDown || Gdx.input.isTouched();
        boolean inside = InputHelper.mX >= x && InputHelper.mX <= x + w
                && InputHelper.mY >= y && InputHelper.mY <= y + h;
        boolean active = pressed && inside;

        if (active && !holding) {
            tapBurst();
        }
        holding = active;
        if (holding) {
            gx = InputHelper.mX - cx;
            gy = InputHelper.mY - cy;
        }

        float boost = tapBoost > 0.0f ? EnergyOrbitConfig.gravityTapBoost : 1.0f;

        for (int i = 0; i < POOL; i++) {
            EnergyParticle p = parts[i];
            ParticleDynamics.computeAnchor(p, time);
            ParticleDynamics.accumulateSpring(p, 1.0f, 1.0f);
            ParticleDynamics.accumulateNoise(p, time);
            if (holding && EnergyOrbitConfig.interactionEnabled) {
                ParticleDynamics.accumulatePointerGravity(p, gx, gy, boost);
            }
            p.stateTime += dt;
        }

        ParticleDynamics.applyRepulsion(parts, POOL);

        float halfW = Math.max(8.0f, w * 0.5f - 12.0f * Settings.scale);
        float halfH = Math.max(8.0f, h * 0.5f - 14.0f * Settings.scale);
        for (int i = 0; i < POOL; i++) {
            EnergyParticle p = parts[i];
            ParticleDynamics.integrate(p, dt);

            // 舞台边界：轻柔反弹，绝不让粒子跑到面板其它区域
            if (p.x > halfW) {
                p.x = halfW;
                p.vx = -Math.abs(p.vx) * 0.45f;
            } else if (p.x < -halfW) {
                p.x = -halfW;
                p.vx = Math.abs(p.vx) * 0.45f;
            }
            if (p.y > halfH) {
                p.y = halfH;
                p.vy = -Math.abs(p.vy) * 0.45f;
            } else if (p.y < -halfH) {
                p.y = -halfH;
                p.vy = Math.abs(p.vy) * 0.45f;
            }

            p.rotation += p.spinVelocity * dt;
            p.flashGlow *= 0.95f;
            if (p.alpha < 1.0f) {
                p.alpha = Math.min(1.0f, p.alpha + dt * 3.0f);
            }
            if (p.scale < 1.0f) {
                p.scale = Math.min(1.0f, p.scale + dt * 3.0f);
            }
        }

        RippleFX.update(dt);
        project();
    }

    /** 投影到屏幕坐标（与战斗内同一套公式，只是中心换成舞台中心）。 */
    private void project() {
        for (int i = 0; i < POOL; i++) {
            EnergyParticle p = parts[i];
            p.prevSx = p.sx;
            p.prevSy = p.sy;
            p.prevSsize = p.ssize;

            float depth = EnergyOrbitConfig.focalLength / (EnergyOrbitConfig.focalLength + p.z);
            if (depth < 0.2f) {
                depth = 0.2f;
            } else if (depth > 2.6f) {
                depth = 2.6f;
            }
            p.sx = cx + p.x * depth;
            p.sy = cy + p.y * depth;
            p.ssize = EnergyOrbitConfig.particleSize * Settings.scale * depth * p.scale;
            p.salpha = p.alpha * (0.55f + 0.45f * Math.min(1.0f, depth));
        }
    }

    /** 点击/按下：冲击波 + 把粒子从指针位置推开。 */
    private void tapBurst() {
        tapBoost = EnergyOrbitConfig.gravityTapDuration;
        EnergyOrbitConfig.palette.rgbAt(0.5f, rgbTmp);
        float px = InputHelper.mX;
        float py = InputHelper.mY;

        RippleFX.flash(px, py, rgbTmp[0], rgbTmp[1], rgbTmp[2],
                EnergyOrbitConfig.rippleFlashStart * Settings.scale,
                EnergyOrbitConfig.rippleFlashEnd * Settings.scale,
                EnergyOrbitConfig.rippleFlashAlpha,
                EnergyOrbitConfig.rippleFlashLife);
        RippleFX.ring(px, py, rgbTmp[0], rgbTmp[1], rgbTmp[2],
                EnergyOrbitConfig.shockStart * Settings.scale,
                EnergyOrbitConfig.shockEnd * Settings.scale * 0.8f,
                EnergyOrbitConfig.shockAlpha * 1.1f,
                EnergyOrbitConfig.shockLife * 0.8f);

        for (int i = 0; i < POOL; i++) {
            EnergyParticle p = parts[i];
            float dx = (cx + p.x) - px;
            float dy = (cy + p.y) - py;
            float d = (float) Math.sqrt(dx * dx + dy * dy) + 0.001f;
            float push = 620.0f * Settings.scale * Math.max(0.0f, 1.0f - d / (w * 0.9f));
            p.vx += dx / d * push;
            p.vy += dy / d * push;
            p.flashGlow = 1.0f;
        }
    }

    @Override
    public void render(SpriteBatch sb) {
        // 舞台：暗色底 + 细边框（读起来像“模型窗口”）
        ParticleRenderer.drawRect(sb, x, y, w, h, 0.02f, 0.05f, 0.09f, 0.55f);
        ParticleRenderer.drawFrame(sb, x, y, w, h, 0.40f, 0.80f, 1.00f, 0.55f);

        if (EnergyOrbitConfig.enabled) {
            // 拖尾画在粒子底下，读起来是“运动的速度感”
            TrailFx.renderRaw(sb, parts, POOL);
            ParticleRenderer.render(sb, parts, POOL, time, false, 0, 0);
            ParticleRenderer.renderRipples(sb);
            RippleRenderer.renderRaw(sb);
            FontHelper.renderFontCentered(sb, FontHelper.buttonLabelFont, hint,
                    cx, y + 16.0f * Settings.scale, Settings.CREAM_COLOR);
        } else {
            FontHelper.renderFontCentered(sb, FontHelper.buttonLabelFont,
                    EnergyOrbitL10n.t("特效已关闭", "Effect disabled"),
                    cx, cy, Settings.CREAM_COLOR);
        }
    }

    @Override
    public int renderLayer() {
        return 0;
    }

    @Override
    public int updateOrder() {
        return 0;
    }

    @Override
    public void set(float xPos, float yPos) {
        designX = xPos;
        designY = yPos;
        applyGeometry();
    }

    @Override
    public void setX(float xPos) {
        set(xPos, designY);
    }

    @Override
    public void setY(float yPos) {
        set(designX, yPos);
    }

    @Override
    public float getX() {
        return designX;
    }

    @Override
    public float getY() {
        return designY;
    }
}
