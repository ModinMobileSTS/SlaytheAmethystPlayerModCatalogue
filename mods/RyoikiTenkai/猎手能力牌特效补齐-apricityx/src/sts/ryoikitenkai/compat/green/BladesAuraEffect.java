package sts.ryoikitenkai.compat.green;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.core.AbstractCreature;

/** A continuous figure eight. New stack slots fade in without reseeding the existing orbit. */
final class BladesAuraEffect extends PowerAuraEffect {
    private final BladesDraw pen=new BladesDraw();
    private final float[] weight=new float[BladesFx.PHASE.length];
    private float x,y,phase,splitPhase,splitAt=-10f;
    private static final float SPEED=1.86f, FLIGHT=.54f;
    BladesAuraEffect(AbstractCreature c){
        super(c,GreenEffectRegistry.BLADES_CARD,GreenEffectRegistry.BLADES_ID);
        renderBehind=false;x=BladesFx.cx(c,BladesFx.radius(c));y=BladesFx.cy(c);
    }
    void pulse(){splitAt=time;splitPhase=phase;}
    protected void tick(float dt){
        float r=BladesFx.radius(owner),k=1-(float)Math.exp(-12*dt);
        x+=(BladesFx.cx(owner,r)-x)*k;y+=(BladesFx.cy(owner)-y)*k;
        phase=(phase+dt*SPEED)%MathUtils.PI2;
        int n=2+Math.min(4,GreenEffectRegistry.stacksOf(owner,powerId));
        for(int i=0;i<weight.length;i++)weight[i]+=( (i<n?1f:0f)-weight[i])*k;
    }
    public void render(SpriteBatch b){
        if(!alive() || fade<.004f)return;
        float r=BladesFx.radius(owner)*(1-.78f*GreenDraw.smoothstep(vanish()));
        float open=GreenDraw.smoothstep(time/.56f);
        r*=.66f+.34f*open;
        float since=time-splitAt;
        for(int i=0;i<weight.length;i++){
            float t=phase+BladesFx.PHASE[i];
            float depth=.86f+.14f*MathUtils.cos(t);
            // Briefly thin the leading blade as its reflection leaves the track.
            float echo=(i==0 && since>=0 && since<FLIGHT)?MathUtils.sin(since*MathUtils.PI/FLIGHT):0;
            float a=fade*open*weight[i]*(1-.6f*echo);
            if(a<.005f)continue;
            pen.ribbon(b,x,y,r,t,.98f,r*.041f,a*.48f,12);
            pen.knife(b,x+r*BladesFx.x(t),y+r*BladesFx.y(t),BladesFx.dx(t),BladesFx.dy(t),r*.64f*depth,a*depth);
        }
        if(since>=0 && since<FLIGHT){
            // Cubic Bezier: launch with the same velocity as the orbiting blade, then bank down-right.
            float u=since/FLIGHT,v=1-u,t=splitPhase,ax=BladesFx.x(t),ay=BladesFx.y(t);
            float bx=ax+BladesFx.dx(t)*SPEED*FLIGHT/3,by=ay+BladesFx.dy(t)*SPEED*FLIGHT/3;
            float cx=1.05f,cy=-.47f,ex=1.48f,ey=-1.64f;
            float px=v*v*v*ax+3*v*v*u*bx+3*v*u*u*cx+u*u*u*ex;
            float py=v*v*v*ay+3*v*v*u*by+3*v*u*u*cy+u*u*u*ey;
            float dx=v*v*(bx-ax)+2*u*v*(cx-bx)+u*u*(ex-cx);
            float dy=v*v*(by-ay)+2*u*v*(cy-by)+u*u*(ey-cy);
            float a=fade*(1-GreenDraw.smoothstep((u-.6f)/.4f));
            pen.knife(b,x+r*px,y+r*py,dx,dy,r*(.64f+.18f*MathUtils.sin(MathUtils.PI*u)),a);
        }
    }
}
