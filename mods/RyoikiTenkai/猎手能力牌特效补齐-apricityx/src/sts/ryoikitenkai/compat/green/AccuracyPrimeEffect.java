package sts.ryoikitenkai.compat.green;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;

/** Brief calibration beside the player, not a persistent player-side target. */
final class AccuracyPrimeEffect extends AbstractGameEffect {
    private final AccuracyDraw pen=new AccuracyDraw();
    private final AbstractCreature owner;
    AccuracyPrimeEffect(AbstractCreature owner){this.owner=owner;duration=startingDuration=.58f;renderBehind=false;}
    public void update(){duration-=Gdx.graphics.getDeltaTime();isDone=duration<=0 || owner.isDeadOrEscaped() || !GreenEffectRegistry.isOn(GreenEffectRegistry.ACCURACY_CARD);}
    public void render(SpriteBatch b){if(isDone)return;
        float t=1-duration/startingDuration, close=GreenDraw.smoothstep((t-.53f)/.47f),r=AccuracyDraw.size(owner);
        pen.sight(b,AccuracyDraw.shoulderX(owner),AccuracyDraw.shoulderY(owner),r*(1-.78f*close),GreenDraw.easeOut(t/.54f),0,(1-close)*GreenDraw.easeOut(t/.10f),0);
    }
    public void dispose(){}
}
