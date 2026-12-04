package sts.ryoikitenkai.compat.green;

import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.Settings;

/** 回锋：轨道稍微上扬。位置和切向都从同一条双纽线求出。 */
final class BladesFx {
    static final float[] PHASE = {0f, 2.0944f, 4.1888f, 1.0472f, 3.1416f, 5.236f};
    static float radius(AbstractCreature c) {
        return MathUtils.clamp(BodyFx.halfWidth(c)*.96f, 53*Settings.scale, 81*Settings.scale);
    }
    static float cx(AbstractCreature c, float r) { return BodyFx.centerX(c)+BodyFx.halfWidth(c)*.75f+r; }
    static float cy(AbstractCreature c) { return BodyFx.groundY(c)+BodyFx.height(c)*.67f; }
    static float x(float t) { return MathUtils.sin(t); }
    static float y(float t) { return .42f*MathUtils.sin(2*t)+.18f*MathUtils.sin(t); }
    static float dx(float t) { return MathUtils.cos(t); }
    static float dy(float t) { return .84f*MathUtils.cos(2*t)+.18f*MathUtils.cos(t); }
    private BladesFx() {}
}
