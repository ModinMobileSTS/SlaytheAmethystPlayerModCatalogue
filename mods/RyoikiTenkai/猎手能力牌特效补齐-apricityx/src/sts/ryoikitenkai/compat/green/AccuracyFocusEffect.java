package sts.ryoikitenkai.compat.green;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.cards.tempCards.Shiv;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;

/** Target choice drives the direction; visibility has its own reversible timeline. */
final class AccuracyFocusEffect extends AbstractGameEffect {
    private final AbstractCreature owner;
    private final AccuracyDraw pen=new AccuracyDraw();
    private AbstractCreature target;
    private float age, opening, angle;
    boolean isEnd;
    AccuracyFocusEffect(AbstractCreature c){owner=c;renderBehind=false;}
    void aim(AbstractCreature next){target=next;}
    public void update(){
        float dt=Gdx.graphics.getDeltaTime();
        AbstractPlayer p=AbstractDungeon.player;
        if(owner!=p || p==null || p.isDeadOrEscaped()){isDone=true;return;}
        if(!AccuracyFx.active(owner))isEnd=true;
        if(isEnd || AbstractDungeon.isScreenUp || !p.inSingleTargetMode || !(p.hoveredCard instanceof Shiv) || (target!=null && target.isDeadOrEscaped()))target=null;
        if(target!=null){
            float wanted=AccuracyDraw.bearing(AccuracyDraw.shoulderX(p),AccuracyDraw.shoulderY(p),target);
            float delta=(wanted-angle+540f)%360f-180f;
            angle=opening==0?wanted:angle+delta*(1f-(float)Math.exp(-18f*dt));
            if(opening==0)age=0;
            opening=Math.min(1f,opening+dt/.24f);
        }else{
            opening=Math.max(0f,opening-dt/.30f);
            if(isEnd && opening==0)isDone=true;
        }
        age+=dt;
    }
    public void render(SpriteBatch b){
        if(opening<=0 || isDone || AbstractDungeon.isScreenUp)return;
        pen.shoulderAim(b,owner,angle,GreenDraw.smoothstep(opening),age);
    }
    public void dispose(){}
}
