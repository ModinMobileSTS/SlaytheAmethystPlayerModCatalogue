package sts.ryoikitenkai.compat.green;
import com.badlogic.gdx.graphics.Color;
import com.megacrit.cardcrawl.core.AbstractCreature;
final class AccuracyFx {
    static final Color CRIMSON=new Color(1f,.208f,.337f,1f);
    static boolean active(AbstractCreature c){return c!=null && !c.isDeadOrEscaped() && GreenEffectRegistry.isOn(GreenEffectRegistry.ACCURACY_CARD) && GreenEffectRegistry.stacks(c)>0;}
    private AccuracyFx(){}
}
