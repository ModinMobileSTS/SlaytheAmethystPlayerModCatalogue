package sts.ryoikitenkai.compat.green;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.helpers.ImageMaster;

/** All geometry uses the same white texture; strip seams share vertices and vertex colours. */
final class BladesDraw {
    private final float[] v=new float[20];
    private void put(int i,float x,float y,float c) {v[i]=x;v[i+1]=y;v[i+2]=c;v[i+3]=v[i+4]=.5f;}
    private void quad(SpriteBatch b,float ax,float ay,float bx,float by,float cx,float cy,float dx,float dy,float a,float c) {
        put(0,ax,ay,a);put(5,bx,by,a);put(10,cx,cy,c);put(15,dx,dy,c);
        b.draw(ImageMaster.WHITE_SQUARE_IMG,v,0,20);
    }
    static float tint(float r,float g,float b,float a){return Color.toFloatBits(r,g,b,MathUtils.clamp(a,0f,1f));}
    void ribbon(SpriteBatch b,float x,float y,float radius,float phase,float span,float width,float alpha,int pieces){
        float lx=0,ly=0,rx=0,ry=0,last=0;
        for(int i=0;i<=pieces;i++){
            float u=(float)i/pieces,t=phase-span*(1-u);
            float px=x+radius*BladesFx.x(t),py=y+radius*BladesFx.y(t);
            float vx=BladesFx.dx(t),vy=BladesFx.dy(t);
            float k=width*u/(float)Math.sqrt(vx*vx+vy*vy);
            float nx=-vy*k,ny=vx*k;
            float col=tint(.06f+.45f*u,.66f+.32f*u,.64f+.18f*u,alpha*u);
            if(i>0)quad(b,lx,ly,rx,ry,px-nx,py-ny,px+nx,py+ny,last,col);
            lx=px+nx;ly=py+ny;rx=px-nx;ry=py-ny;last=col;
        }
    }
    // A swept double-bevel blade, dark jade spine and a small brass crossguard.
    void knife(SpriteBatch b,float x,float y,float vx,float vy,float len,float a){
        float k=len/(float)Math.sqrt(Math.max(.000001f,vx*vx+vy*vy));
        float ux=vx*k,uy=vy*k,nx=-uy,ny=ux;
        float tx=x+.61f*ux+.09f*nx,ty=y+.61f*uy+.09f*ny;
        float bx=x-.19f*ux,by=y-.19f*uy;
        float hx=x-.49f*ux,hy=y-.49f*uy;
        float dark=tint(.09f,.26f,.27f,a),jade=tint(.16f,.66f,.58f,a),silver=tint(.85f,1f,.96f,a),gold=tint(.93f,.75f,.42f,a);
        quad(b,hx+.045f*nx,hy+.045f*ny,hx-.045f*nx,hy-.045f*ny,bx-.05f*nx,by-.05f*ny,bx+.05f*nx,by+.05f*ny,dark,gold);
        quad(b,bx,by,bx-.10f*nx,by-.10f*ny,x+.11f*ux-.085f*nx,y+.11f*uy-.085f*ny,tx,ty,silver,silver);
        quad(b,bx+.10f*nx,by+.10f*ny,bx,by,tx,ty,x+.10f*ux+.10f*nx,y+.10f*uy+.10f*ny,jade,dark);
        quad(b,bx-.17f*nx,by-.17f*ny,bx-.05f*ux,by-.05f*uy,bx+.17f*nx,by+.17f*ny,bx+.038f*ux,by+.038f*uy,gold,gold);
    }
}
