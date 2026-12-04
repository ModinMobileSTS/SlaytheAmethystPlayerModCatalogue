package sts.ryoikitenkai.compat.green;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;

/** Snapshot the shot on release, so a dying target or the next touch cannot redirect it. */
final class AccuracyStrikeEffect extends AbstractGameEffect {
    private final AbstractCreature owner;
    private final float x,y,ex,ey,r;
    private final AccuracyDraw pen=new AccuracyDraw();
    AccuracyStrikeEffect(AbstractCreature owner,AbstractCreature target){
        this.owner=owner;x=AccuracyDraw.shoulderX(owner);y=AccuracyDraw.shoulderY(owner);
        ex=target.hb.cX;ey=AccuracyDraw.centerY(target);r=AccuracyDraw.size(owner);
        duration=startingDuration=.46f;renderBehind=false;
    }
    public void update(){duration-=Gdx.graphics.getDeltaTime();isDone=duration<=0 || !AccuracyFx.active(owner);}
    public void render(SpriteBatch b){if(!isDone)pen.strike(b,x,y,ex,ey,r,1-duration/startingDuration);}
    public void dispose(){}
}
