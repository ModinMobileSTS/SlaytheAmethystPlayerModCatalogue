package sts.ryoikitenkai.compat.green;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.core.AbstractCreature;

/** Two swept brass jaws on an open sight. All facets share one texture and vertex buffer. */
final class AccuracyDraw {
    private final float[] verts=new float[20];
    private static final int INK=0x381125, BRASS=0xB1264C, GOLD=0xFF3556, LIGHT=0xF0F7FF;
    private static float color(int rgb,float a){return Color.toFloatBits(rgb>>16,(rgb>>8)&255,rgb&255,(int)(255*MathUtils.clamp(a,0f,1f)));}
    private void pt(int i,float x,float y,float c){verts[i]=x;verts[i+1]=y;verts[i+2]=c;verts[i+3]=verts[i+4]=.5f;}
    private void quad(SpriteBatch b,float ax,float ay,float bx,float by,float cx,float cy,float dx,float dy,float c,float d){
        pt(0,ax,ay,c);pt(5,bx,by,c);pt(10,cx,cy,d);pt(15,dx,dy,d);b.draw(ImageMaster.WHITE_SQUARE_IMG,verts,0,20);
    }
    static float size(AbstractCreature m){float s=Settings.scale;return MathUtils.clamp(Math.min(m.hb.width,m.hb.height)*.35f,36*s,67*s);}
    static float centerY(AbstractCreature m){return m.hb.cY+Math.min(24*Settings.scale,m.hb.height*.10f);}
    static float shoulderX(AbstractCreature p){float r=size(p);return Math.max(1.94f*r,p.hb.cX-BodyFx.halfWidth(p)-.45f*r);}
    static float shoulderY(AbstractCreature p){return p.hb.y+p.hb.height*.84f;}
    static float bearing(float x,float y,AbstractCreature target){return (float)Math.toDegrees(Math.atan2(centerY(target)-y,target.hb.cX-x));}
    void shoulderAim(SpriteBatch b,AbstractCreature owner,float deg,float q,float age){
        float radius=size(owner),x=shoulderX(owner)+radius*.24f*(1-q),y=shoulderY(owner)-radius*.18f*(1-q);
        float r=radius*(.16f+.84f*q),a=q;
        float ux=MathUtils.cosDeg(deg),uy=MathUtils.sinDeg(deg);
        sight(b,x,y,r,q,age,a,deg);
        lance(b,x,y,ux,uy,r*.38f,r*(.58f+.26f*q),r*.11f,color(BRASS,a),color(LIGHT,a));
    }
    // Diamond with an asymmetric metal bevel. The axis vector is unit length.
    void lance(SpriteBatch b,float x,float y,float ux,float uy,float back,float front,float w,float c,float d){
        float tx=x-ux*back,ty=y-uy*back,hx=x+ux*front,hy=y+uy*front;
        quad(b,tx,ty,x-uy*w,y+ux*w,hx,hy,hx,hy,c,d);
        quad(b,tx,ty,x+uy*w,y-ux*w,hx,hy,hx,hy,d,c);
    }
    private void arc(SpriteBatch b,float x,float y,float radius,float deg,float sweep,float w,float a,int col){
        float lx=0,ly=0,rx=0,ry=0,last=0;
        for(int i=0;i<=14;i++){
            float u=i/14f,t=deg+sweep*u,ux=MathUtils.cosDeg(t),uy=MathUtils.sinDeg(t),h=w*(.15f+.85f*u);
            float ax=x+(radius-h)*ux,ay=y+(radius-h)*uy,bx=x+(radius+h)*ux,by=y+(radius+h)*uy;
            float c=color(col,a*(.30f+.70f*u));
            if(i!=0)quad(b,lx,ly,rx,ry,bx,by,ax,ay,last,c);
            lx=ax;ly=ay;rx=bx;ry=by;last=c;
        }
    }
    void sight(SpriteBatch b,float x,float y,float r,float lock,float age,float a,float deg){
        float spread=1-lock,rot=deg-76*spread+5*MathUtils.sin(age*2.1f),rad=r*(1+spread*.50f);
        float dark=color(INK,a),gold=color(GOLD,a),light=color(LIGHT,a);
        for(int side=0;side<2;side++){
            float t=rot+side*180,ux=MathUtils.cosDeg(t),uy=MathUtils.sinDeg(t);
            arc(b,x,y,rad,t-66,100,r*.085f,a,INK);
            arc(b,x,y,rad,t-66,100,r*.047f,a,GOLD);
            arc(b,x,y,rad*.82f,t+51,-37,r*.030f,a,BRASS);
            float ax=x+ux*rad,ay=y+uy*rad;
            lance(b,ax,ay,-ux,-uy,r*.34f,r*.46f,r*.19f,dark,dark);
            lance(b,ax,ay,-ux,-uy,r*.28f,r*.39f,r*.13f,gold,light);
        }
        float f=r*(.11f+.045f*lock);
        lance(b,x,y,0,1,f*1.35f,f*1.35f,f*.60f,dark,dark);
        lance(b,x,y,0,1,f,f,f*.38f,gold,light);
    }
    void strike(SpriteBatch b,float x,float y,float endX,float endY,float r,float t){
        float vx=endX-x,vy=endY-y,len=(float)Math.sqrt(vx*vx+vy*vy);
        if(len<1)return;
        float ux=vx/len,uy=vy/len,deg=(float)Math.toDegrees(Math.atan2(vy,vx));
        float kick=GreenDraw.easeOut(t/.18f)*(1-GreenDraw.smoothstep((t-.18f)/.82f));
        float born=GreenDraw.easeOut(t/.13f),fold=GreenDraw.smoothstep((t-.44f)/.56f);
        float a=born*(1-fold);
        sight(b,x-ux*r*.28f*kick,y-uy*r*.28f*kick,r*(.5f+.5f*born)*(1+.22f*kick)*(1-.73f*fold),1-fold,t,a,deg);
        lance(b,x,y,ux,uy,r*.38f,r*(.65f+1.35f*kick),r*(.08f+.09f*kick),color(GOLD,a),color(LIGHT,a));
        float f=GreenDraw.smoothstep((t-.11f)/.70f),head=len*f;
        float trail=Math.min(head,r*2.6f),mid=head-trail*.28f;
        if(trail>0)lance(b,x+ux*mid,y+uy*mid,ux,uy,trail*.72f,trail*.28f,r*.115f,color(GOLD,a*.88f),color(LIGHT,a));
    }
}
