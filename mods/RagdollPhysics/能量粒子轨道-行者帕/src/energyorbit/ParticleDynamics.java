package energyorbit;

import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.core.Settings;

/**
 * 粒子物理：弹簧-阻尼 + 短程斥力 + 噪声扰动 + 指针引力 + 各类消耗表现。
 *
 * <p>全部使用静态方法 + 直接读写 {@link EnergyParticle} 的字段，
 * 不使用 Vector3 之类的临时对象，保证每帧零分配。</p>
 */
final class ParticleDynamics {

    private ParticleDynamics() {
    }

    /** 把“未缩放长度”转换为当前分辨率的世界长度。 */
    private static float len(float v) {
        return v * Settings.scale;
    }

    /**
     * 计算轨道锚点：粒子被弹簧拉向的目标位置。
     * 由“绕角色旋转 + 上下漂浮 + 前后摆动”叠加而成，产生自然的悬浮轨道。
     */
    static void computeAnchor(EnergyParticle p, float t) {
        float spin = t * EnergyOrbitConfig.orbitSpinSpeed * p.spinScale;
        float angle = p.orbitAngle + spin;
        float radius = len(EnergyOrbitConfig.orbitRadius) * p.orbitRadiusScale;
        p.ax = MathUtils.cos(angle) * radius;
        // 纵深：用同一角度的正弦，让粒子在“椭圆轨道”上前后移动（伪 3D 感）
        p.az = MathUtils.sin(angle) * len(EnergyOrbitConfig.orbitDepth) * 0.75f;
        p.ay = len(EnergyOrbitConfig.orbitHeight) * p.orbitHeightScale
                + MathUtils.sin(t * p.bobSpeed + p.bobPhase) * len(EnergyOrbitConfig.orbitBobAmplitude);
    }

    /** 累加弹簧-阻尼力：F = k * (anchor - pos) - c * v。 */
    static void accumulateSpring(EnergyParticle p, float stiffnessScale, float dampingScale) {
        float k = EnergyOrbitConfig.springStiffness * stiffnessScale;
        float c = EnergyOrbitConfig.springDamping * dampingScale;
        p.fx += (p.ax - p.x) * k - p.vx * c;
        p.fy += (p.ay - p.y) * k - p.vy * c;
        p.fz += (p.az - p.z) * k - p.vz * c;
    }

    /** 累加噪声扰动：三个通道用不同的盐值与频率，形成连续但不重复的漂移。 */
    static void accumulateNoise(EnergyParticle p, float t) {
        float amp = len(EnergyOrbitConfig.noiseStrength);
        p.fx += NoiseUtil.noise1D(t * 0.85f + p.seed, 0x51) * amp;
        p.fy += NoiseUtil.noise1D(t * 1.05f + p.seed * 1.7f, 0x7A) * amp;
        p.fz += NoiseUtil.noise1D(t * 0.70f + p.seed * 2.3f, 0x2C) * amp;
    }

    /** 累加指针引力：径向吸引 + 切向漩涡，让粒子绕着指针打转。 */
    static void accumulatePointerGravity(EnergyParticle p, float gx, float gy, float boost) {
        float range = len(EnergyOrbitConfig.gravityRange);
        float dx = gx - p.x;
        float dy = gy - p.y;
        float dz = -p.z * 0.6f;
        float dSq = dx * dx + dy * dy + dz * dz;
        if (dSq >= range * range) {
            return;
        }
        if (dSq < 1.0f) {
            p.fx += (p.seed - 50.0f) * 2.0f;
            return;
        }
        float d = (float) Math.sqrt(dSq);
        float falloff = 1.0f - d / range;
        float g = len(EnergyOrbitConfig.gravityStrength) * boost;
        float radial = g * falloff * falloff / d;
        p.fx += dx * radial;
        p.fy += dy * radial;
        p.fz += dz * radial;
        float swirl = g * EnergyOrbitConfig.gravitySwirl * falloff / d;
        p.fx += -dy * swirl;
        p.fy += dx * swirl;
    }

    /** 粒子间短程斥力：O(n^2)，n ≤ 50，无对象分配。 */
    static void applyRepulsion(EnergyParticle[] arr, int count) {
        float range = len(EnergyOrbitConfig.repulsionRange);
        float rangeSq = range * range;
        float strength = len(EnergyOrbitConfig.repulsionStrength);
        for (int i = 0; i < count; i++) {
            EnergyParticle a = arr[i];
            if (!a.isDisplayed()) {
                continue;
            }
            for (int j = i + 1; j < count; j++) {
                EnergyParticle b = arr[j];
                if (!b.isDisplayed()) {
                    continue;
                }
                float dx = b.x - a.x;
                float dy = b.y - a.y;
                float dz = b.z - a.z;
                float dSq = dx * dx + dy * dy + dz * dz;
                if (dSq >= rangeSq || dSq < 1.0E-4f) {
                    continue;
                }
                float d = (float) Math.sqrt(dSq);
                float f = strength * (1.0f - d / range) / d;
                float px = dx * f;
                float py = dy * f;
                float pz = dz * f;
                a.fx -= px;
                a.fy -= py;
                a.fz -= pz;
                b.fx += px;
                b.fy += py;
                b.fz += pz;
            }
        }
    }

    /** 半隐式欧拉积分：v += a*dt; x += v*dt，并限制速度与世界边界。 */
    static void integrate(EnergyParticle p, float dt) {
        p.vx += p.fx * dt;
        p.vy += p.fy * dt;
        p.vz += p.fz * dt;

        float maxSpeed = len(EnergyOrbitConfig.maxSpeed);
        float speedSq = p.vx * p.vx + p.vy * p.vy + p.vz * p.vz;
        if (speedSq > maxSpeed * maxSpeed) {
            float scale = maxSpeed / (float) Math.sqrt(speedSq);
            p.vx *= scale;
            p.vy *= scale;
            p.vz *= scale;
        }

        p.x += p.vx * dt;
        p.y += p.vy * dt;
        p.z += p.vz * dt;

        p.fx = 0.0f;
        p.fy = 0.0f;
        p.fz = 0.0f;

        // 柔性边界：跑太远就拉回来，避免被斥力或指针引力甩飞
        float limit = len(EnergyOrbitConfig.maxDistance);
        float dSq = p.x * p.x + p.y * p.y + p.z * p.z;
        if (dSq > limit * limit) {
            float d = (float) Math.sqrt(dSq);
            float pull = (d - limit) * 6.0f * dt;
            p.x -= p.x / d * pull;
            p.y -= p.y / d * pull;
            p.z -= p.z / d * pull;
            p.vx *= 0.86f;
            p.vy *= 0.86f;
            p.vz *= 0.86f;
        }
    }

    // ==================================================================
    // 消耗表现：通用坍缩 / 技能螺旋 / 能力上升 / 诅咒下坠 / 攻击俯冲
    // ==================================================================

    /** 通用坍缩：指向胸口（原点）的强向心力 + 速度阻尼。 */
    static void collapseStep(EnergyParticle p, float dt) {
        float k = EnergyOrbitConfig.collapseStiffness;
        float c = EnergyOrbitConfig.collapseDrag;
        p.vx += (-p.x * k - p.vx * c) * dt;
        p.vy += (-p.y * k - p.vy * c) * dt;
        p.vz += (-p.z * k - p.vz * c) * dt;
        p.x += p.vx * dt;
        p.y += p.vy * dt;
        p.z += p.vz * dt;
    }

    /**
     * 技能牌：位置向量绕胸口旋转（螺旋），再叠加向心坍缩。
     * 视觉上像被“卷”进身体里，配合护盾环更像在蓄力。
     */
    static void collapseGuardStep(EnergyParticle p, float dt) {
        float ang = EnergyOrbitConfig.guardSwirl * dt;
        float c = MathUtils.cos(ang);
        float s = MathUtils.sin(ang);
        float nx = p.x * c - p.y * s;
        float ny = p.x * s + p.y * c;
        p.x = nx;
        p.y = ny;
        collapseStep(p, dt);
    }

    /** 能力牌：坍缩的同时沿 y 轴向上抬升，形成“注入”感。 */
    static void collapseRiseStep(EnergyParticle p, float dt) {
        collapseStep(p, dt);
        p.y += len(EnergyOrbitConfig.invokeRise) * dt;
        p.vy += len(EnergyOrbitConfig.invokeRise) * 0.6f * dt;
        p.z *= 0.985f;
    }

    /** 诅咒 / 状态牌：向心力减弱，粒子被重力拽着往下坠。 */
    static void collapseDecayStep(EnergyParticle p, float dt) {
        float k = EnergyOrbitConfig.collapseStiffness * 0.45f;
        float c = EnergyOrbitConfig.collapseDrag;
        p.vx += (-p.x * k - p.vx * c) * dt;
        p.vy += (-p.y * k - p.vy * c) * dt - len(EnergyOrbitConfig.decayGravity) * dt;
        p.vz += (-p.z * k - p.vz * c) * dt;
        p.x += p.vx * dt;
        p.y += p.vy * dt;
        p.z += p.vz * dt;
    }

    /**
     * 攻击牌：朝目标加速俯冲，并且带一条逐渐收拢的弧线。
     *
     * <p>速度按 progress² 加速（起步慢、末段快，形成“砸”的重量感）；
     * 垂直方向的横向分量随 progress 衰减，于是轨迹是一道轻微弯曲的弧，而不是死板直线。</p>
     */
    static void strikeStep(EnergyParticle p, float dt) {
        float dx = p.strikeX - p.x;
        float dy = p.strikeY - p.y;
        float dz = -p.z;
        float d = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (d < 0.001f) {
            return;
        }
        float progress = Math.min(1.0f, p.stateTime / EnergyOrbitConfig.strikeDuration);
        float speed = len(EnergyOrbitConfig.strikeSpeed) * (0.22f + 2.20f * progress * progress);
        float inv = speed / d;
        p.vx = dx * inv;
        p.vy = dy * inv;
        p.vz = dz * inv;

        // 弧线：与目标方向垂直的偏移，越接近目标越小
        float remain = (1.0f - progress) * (1.0f - progress);
        float arc = p.strikeArc * remain / d;
        p.vx += -dy * arc;
        p.vy += dx * arc;

        p.x += p.vx * dt;
        p.y += p.vy * dt;
        p.z += p.vz * dt;
    }

    /** 回合结束的外扩步进：沿当前位置方向给一个冲量，然后迅速衰减。 */
    static void expandStep(EnergyParticle p, float dt) {
        float speed = len(EnergyOrbitConfig.turnEndExpandSpeed);
        float d = (float) Math.sqrt(p.x * p.x + p.y * p.y + p.z * p.z);
        if (d > 1.0E-3f) {
            p.x += p.x / d * speed * dt;
            p.y += p.y / d * speed * dt;
            p.z += p.z / d * speed * dt;
        } else {
            p.y += speed * dt;
        }
        p.vx *= 0.55f;
        p.vy *= 0.55f;
        p.vz *= 0.55f;
    }
}
