package sts.ryoikitenkai.compat.green;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;

/** A single calligraphic stroke opens the track. The aura alone owns the knives. */
final class BladesSummonEffect extends AbstractGameEffect {
    private final AbstractCreature owner;
    private final BladesDraw pen=new BladesDraw();
    BladesSummonEffect(AbstractCreature c){owner=c;duration=startingDuration=.88f;renderBehind=false;}
    public void update(){duration-=Gdx.graphics.getDeltaTime();isDone=duration<=0 || owner.isDeadOrEscaped() || !GreenEffectRegistry.isOn(GreenEffectRegistry.BLADES_CARD);}
    public void render(SpriteBatch b){
        float p=1-duration/startingDuration;
        float ink=GreenDraw.smoothstep(p/.10f)*(1-GreenDraw.smoothstep((p-.56f)/.44f));
        if(ink<=.001f)return;
        float end=MathUtils.PI2*GreenDraw.smoothstep(p/.83f),r=BladesFx.radius(owner);
        float x=BladesFx.cx(owner,r),y=BladesFx.cy(owner);
        pen.ribbon(b,x,y,r,end,end,r*.077f,ink*.27f,48);
        pen.ribbon(b,x,y,r,end,end,r*.026f,ink,48);
    }
    public void dispose(){}
}
