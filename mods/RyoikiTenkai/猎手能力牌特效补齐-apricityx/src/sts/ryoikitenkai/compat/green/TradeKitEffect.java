package sts.ryoikitenkai.compat.green;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.helpers.ImageMaster;

/** A folding leather tool case, drawn in local coordinates. No card or action state is changed. */
final class TradeKitEffect extends PowerAuraEffect {
    private static final Color EDGE=Color.valueOf("412832"), HIDE=Color.valueOf("93472e"), SEAM=Color.valueOf("d29354"),
        LINING=Color.valueOf("552e2d"), METAL=Color.valueOf("849ba9"), LIGHT=Color.valueOf("e1f1ed"),
        BLUE=Color.valueOf("58cddc"), GUARD=Color.valueOf("32656a"), GRIP=Color.valueOf("bd8062");
    private final float[] v=new float[20];
    private float birth,cycle=1f, x,y,s,ox,oy,cos,sin,opacity;
    private int activeSlot;
    TradeKitEffect(AbstractCreature owner){super(owner,GreenEffectRegistry.TRADE_CARD,GreenEffectRegistry.TRADE_ID);renderBehind=false;}
    void reopen(){birth=0;}
    @Override void pulse(){activeSlot=(activeSlot+1)%3;cycle=0;}
    @Override protected void tick(float dt){birth=Math.min(2f,birth+dt);cycle=Math.min(1f,cycle+dt/1.05f);}
    private static float step(float t){return GreenDraw.smoothstep(t);}
    private void frame(float a,float b,float angle){ox=a;oy=b;cos=MathUtils.cosDeg(angle);sin=MathUtils.sinDeg(angle);}
    private void point(int i,float a,float b,float col){int j=i*5;v[j]=x+s*(ox+a*cos-b*sin);v[j+1]=y+s*(oy+a*sin+b*cos);v[j+2]=col;v[j+3]=v[j+4]=.5f;}
    private void panel(SpriteBatch sb,Color col,float a,float b,float c,float d,float e,float f,float g,float h){
        float bits=Color.toFloatBits(col.r,col.g,col.b,opacity);point(0,a,b,bits);point(1,c,d,bits);point(2,e,f,bits);point(3,g,h,bits);sb.draw(ImageMaster.WHITE_SQUARE_IMG,v,0,20);
    }
    private void rect(SpriteBatch sb,Color c,float l,float b,float r,float t){panel(sb,c,l,b,l,t,r,t,r,b);}
    private void tack(SpriteBatch sb,float px,float py){panel(sb,SEAM,px-2,py,px,py+2,px+2,py,px,py-2);}
    private void tool(SpriteBatch sb,int i){
        rect(sb,EDGE,-4,-12,4,5);rect(sb,GRIP,-2.7f,-11,2.7f,4);
        for(int j=0;j<3;j++)panel(sb,LINING,-3,-10+4*j,-3,-8+4*j,3,-5+4*j,3,-7+4*j);
        if(i==0){ // Silver crescent hook, with an open inner edge.
            panel(sb,METAL,-3,3,-7,15,-3,23,2,14);panel(sb,LIGHT,-7,15,-9,25,-4,32,-3,23);
            panel(sb,LIGHT,-4,32,4,35,12,32,-1,29);panel(sb,METAL,-4,32,-9,25,-3,23,-1,29);
        }else if(i==1){ // The wavy blue blade from the portrait.
            panel(sb,BLUE,-4,3,-7,12,-1,18,5,12);panel(sb,LIGHT,-1,18,3,23,10,26,5,12);
            panel(sb,BLUE,3,23,4,29,1,36,10,26);panel(sb,LIGHT,4,29,1,36,-2,39,0,29);
        }else{ // Triangular steel awl, split into contrasting facets.
            panel(sb,METAL,-5,3,-4,17,2,33,1,8);panel(sb,LIGHT,1,8,2,33,5,15,4,3);
        }
        panel(sb,GUARD,-8,3,-7,7,7,5,8,2);rect(sb,SEAM,-2,-13,2,-11);
    }
    @Override public void render(SpriteBatch sb){
        if(!alive()||fade<.01f)return;
        float open=step(birth/.48f), fan=step((birth-.10f)/.48f), rest=step((birth-.76f)/.5f);
        float moving=MathUtils.sin(MathUtils.PI*cycle), appear=1-vanish();
        s=sc()*(1.22f-.32f*rest+.19f*moving)*(.76f+.24f*appear);
        x=Math.max(64*s,BodyFx.centerX(owner)-BodyFx.halfWidth(owner)-45*sc());
        y=BodyFx.groundY(owner)+BodyFx.height(owner)*(.49f-.08f*rest)+3*sc()*breath(4f);
        int src=sb.getBlendSrcFunc(),dst=sb.getBlendDstFunc();float saved=sb.getPackedColor();sb.setBlendFunction(770,771);
        opacity=Math.min(1f,fade*(1-.13f*rest));frame(0,0,-7);
        // Hinged lid rises from behind the three sockets; its rim stays visible at rest.
        float lid=(6+24*open-7*rest)*appear;
        panel(sb,EDGE,-47,-8,-42,lid+5,42,lid+5,47,-8);
        panel(sb,HIDE,-44,-7,-40,lid+2,40,lid+2,44,-7);
        panel(sb,LINING,-40,-6,-37,lid-2,37,lid-2,40,-6);
        // During an exchange the newly chosen tool rises first, the previous one settles next.
        float take=step(cycle/.45f),put=step((cycle-.40f)/.52f);
        for(int i=0;i<3;i++){
            int old=(activeSlot+2)%3;
            float high=(i==activeSlot?take:0)+(i==old?1-put:0);
            float slot=(i-1)*23f;
            frame(slot*fan, -10+fan*(7+10*high)+slot*(-.10f)+7*moving*high,
                (1-i)*(18*fan)+5-9*high-18*(1-fan));
            tool(sb,i);
        }
        frame(0,0,-7);panel(sb,EDGE,-48,0,-42,-24,41,-24,48,0);
        panel(sb,HIDE,-45,-2,-40,-21,39,-21,45,-2);
        rect(sb,LINING,-41,-8,41,-3);rect(sb,SEAM,-40,-5,40,-3);
        for(int j=0;j<8;j++)rect(sb,SEAM,-34+j*9,-18,-30+j*9,-16.5f);
        tack(sb,-36,-11);tack(sb,36,-11);
        rect(sb,EDGE,-6,-13,6,-3);rect(sb,SEAM,-4,-11,4,-4);rect(sb,LINING,-2,-9,2,-6);
        if(cycle<1){float gleam=(float)Math.sin(Math.PI*take);float u=x+(activeSlot-1)*23*s,w=y+(25+15*take)*s;
            GreenDraw.glow(sb,u,w,32*s,6*s,20, LIGHT,opacity*gleam);GreenDraw.glow(sb,u,w,5*s,20*s,20,BLUE,opacity*gleam);
        }
        sb.setBlendFunction(src,dst);sb.setColor(saved);
    }
}
