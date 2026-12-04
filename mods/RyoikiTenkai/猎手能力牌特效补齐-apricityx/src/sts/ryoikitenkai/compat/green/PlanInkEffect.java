package sts.ryoikitenkai.compat.green;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.helpers.ImageMaster;

/** One quill per owner. The tip and the revealed ink share the same path. */
final class PlanInkEffect extends PowerAuraEffect {
    static final Color INK = color(.22f,.86f,1f);
    private static final Color ICE = color(.82f,.98f,1f), GOLD=color(.94f,.82f,.53f), SHADE=color(.57f,.43f,.25f);
    private final float[] verts = new float[20];
    private float clock, seal=1f;
    PlanInkEffect(AbstractCreature owner) { super(owner,GreenEffectRegistry.RETAIN_CARD,GreenEffectRegistry.RETAIN_ID); renderBehind=false; }
    void rewrite() { clock=0; }
    @Override void pulse() { seal=0; }
    @Override protected void tick(float dt) { clock=Math.min(2f,clock+dt); seal=Math.min(1f,seal+dt/.72f); }
    private static float unit(float t) { return MathUtils.clamp(t,0f,1f); }
    private static float mix(float a,float b,float t) { return a+(b-a)*t; }
    private void tri(SpriteBatch sb,float x,float y,float u,float v,float m,float n,Color c,float a) {
        float bits=Color.toFloatBits(c.r,c.g,c.b,unit(a));
        for(int i=0;i<4;i++){int k=i*5;verts[k]=i==0?x:i==1?u:m;verts[k+1]=i==0?y:i==1?v:n;verts[k+2]=bits;verts[k+3]=.5f;verts[k+4]=.5f;}
        sb.draw(ImageMaster.WHITE_SQUARE_IMG,verts,0,20);
    }
    private void stroke(SpriteBatch sb,float x,float y,float u,float v,float w,Color c,float a){
        float dx=u-x,dy=v-y,len=(float)Math.sqrt(dx*dx+dy*dy); if(len<.1f)return;
        float ox=-dy*w/len,oy=dx*w/len;
        tri(sb,x+ox,y+oy,x-ox,y-oy,u-ox,v-oy,c,a);
        tri(sb,u-ox,v-oy,u+ox,v+oy,x+ox,y+oy,c,a);
    }
    private void feather(SpriteBatch sb,float x,float y,float k,float a){
        // Two vanes, alternating notches and a bare nib. Local shaft points up-left.
        for(int i=0;i<7;i++){
            float t=i/7f,e=(i+1)/7f;
            float ax=x-(6+27*t)*k,ay=y+(10+52*t)*k;
            float bx=x-(6+27*e)*k,by=y+(10+52*e)*k;
            float w=(2+9*MathUtils.sin(MathUtils.PI*(t+.09f)))*(1-t*.45f)*k;
            tri(sb,ax,ay,bx,by,bx-w,by+w*.8f,SHADE,a);
            tri(sb,ax,ay,bx+w*.9f,by+w*1.3f,bx,by,GOLD,a);
        }
        stroke(sb,x,y,x-33*k,y+62*k,1.25f*k,GOLD,a);
    }
    @Override public void render(SpriteBatch sb){
        if(!alive() || fade<=.005f)return;
        float settle=GreenDraw.smoothstep((clock-.98f)/.6f);
        float beat=MathUtils.sin(seal*MathUtils.PI);
        float k=sc()*(1-.42f*settle+.15f*beat)*(1-.35f*vanish());
        float x=BodyFx.centerX(owner)+BodyFx.halfWidth(owner)+38*sc();
        float y=BodyFx.groundY(owner)+BodyFx.height(owner)*.74f+4*sc()*breath(3f);
        float a=fade*(1-.48f*settle+.42f*beat), r=31*k;
        float ring=unit(clock/.46f), cut=unit((clock-.53f)/.19f), cross=unit((clock-.80f)/.18f);
        float px=x+r,py=y,tipX=px,tipY=py;
        int src=sb.getBlendSrcFunc(),dst=sb.getBlendDstFunc(); float saved=sb.getPackedColor();
        sb.setBlendFunction(770,771);
        for(int i=1;i<=32 && (i-1)<ring*32;i++){
            float t=Math.min(i/32f,ring)*MathUtils.PI2;
            float qx=x+r*MathUtils.cos(t),qy=y+.93f*r*MathUtils.sin(t);
            stroke(sb,px,py,qx,qy,k*(1.9f+.65f*MathUtils.sin(t)),INK,a);px=qx;py=qy;
        }
        tipX=px;tipY=py;
        float ax=x-.99f*r,ay=y+1.25f*r,bx=x+1.1f*r,by=y-1.12f*r;
        if(clock>=.46f){float lift=unit((clock-.46f)/.07f);tipX=mix(px,ax,lift);tipY=mix(py,ay,lift);}
        if(clock>=.53f){tipX=mix(ax,bx,cut);tipY=mix(ay,by,cut);stroke(sb,ax,ay,tipX,tipY,3*k,INK,a);}
        ax=x+.40f*r;ay=y+1.50f*r;
        if(clock>=.72f){float lift=unit((clock-.72f)/.08f);tipX=mix(bx,ax,lift);tipY=mix(by,ay,lift);}
        if(clock>=.80f){tipX=mix(ax,x-.43f*r,cross);tipY=mix(ay,y-1.53f*r,cross);stroke(sb,ax,ay,tipX,tipY,3.6f*k,INK,a);}
        float tap=unit(seal/.38f)*(1-GreenDraw.smoothstep((seal-.38f)/.62f));
        float penY=tipY+(1-tap)*9*k*settle;
        feather(sb,tipX,penY,k,fade*(1-.32f*settle+.24f*beat));
        sb.setBlendFunction(770,1);
        GreenDraw.glow(sb,tipX,penY,(17+34*beat)*k,(17+34*beat)*k,0,ICE,a);
        for(int i=0;i<3;i++){
            float p=unit((seal-i*.11f)/.68f), shine=MathUtils.sin(MathUtils.PI*p);
            float sx=tipX+k*(13+19*i+8*p),sy=tipY+k*(5+(i%2)*18+9*p);
            GreenDraw.glow(sb,sx,sy,20*k,5*k,-20,INK,fade*shine);
            GreenDraw.glow(sb,sx,sy,4*k,21*k,-20,ICE,fade*shine);
        }
        sb.setBlendFunction(src,dst);sb.setColor(saved);
    }
}
