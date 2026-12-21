package apocheck;
import java.util.*;
import apocheck.Encoder.Tok;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.helpers.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
final class Details {
 volatile int reviewed=-1;volatile boolean checking;volatile String preview;final float[] logits;final Board board;final int best;final Map<Integer,Double> probs=new LinkedHashMap<>();final String header,sub;final String mode;
 static String pct(double d){return d>0&&d<.0005?"<0.1%":String.format(Locale.ROOT,"%.1f%%",100*d);}
 Details(Board b,String mode){this(b,mode,b.e.score(b.rows));}
 private Details(Board b,String mode,float[] y){board=b;this.mode=mode;logits=y;int checked=0;for(Tok t:b.rows)if(t.label!=null){if(checked>=b.moves.size()||b.moves.get(checked++)!=t)throw new IllegalStateException("action alignment");}if(checked!=b.moves.size()||checked!=y.length||checked==0)throw new IllegalStateException("missing scores");int top=0;for(int i=1;i<y.length;i++)if(y[i]>y[top])top=i;best=top;double sum=0;for(float v:y)sum+=Math.exp(v-y[top]);StringBuilder line=new StringBuilder();
 for(int i=0;i<y.length;i++){Tok a=b.moves.get(i);double p=Math.exp(y[i]-y[top])/sum;double prior=probs.getOrDefault(a.src,0d);probs.put(a.src,"FIGHT".equals(mode)?Math.max(prior,p):prior+p);if(a.src==0)line.append(a.label+" "+pct(p)+"   ");else if((mode.equals("REST")||mode.equals("EVENT"))&&y.length<=6)line.append((mode.equals("REST")?a.label:a.label.split(" ")[0])+" "+pct(p)+"   ");}
 Tok a=b.moves.get(top);double total=probs.get(a.src);header="AI 建议："+a.label+"   "+(total>1/sum+1e-6?"合计 "+pct(total)+" · 此目标 ":"")+pct(1/sum);sub=line.toString();if(mode.equals("GRID")&&!b.rows.isEmpty()&&b.rows.get(0).val("decision_kind")==14)checkDeck(b);}
 void checkDeck(Board b){Tok g=b.rows.get(0);boolean shop=g.val("select_source_kind")==6&&g.val("select_purpose")==4;StringBuilder line=new StringBuilder("[Apo] shop purge kind=14");for(int i=0;i<b.moves.size();i++){Tok a=b.moves.get(i);if(a.val("verb")!=4)continue;AbstractCard c=b.cards.get(a.src);if(c==null||a.val("card_id")!=b.e.id("cards",c.cardID)||a.val("upgrades")!=c.timesUpgraded||a.val("base_damage")!=c.baseDamage||!a.label.endsWith(c.name))throw new IllegalStateException("deck label mismatch src="+a.src);if(shop&&(a.val("card_id")==116||i==best))line.append(" src=").append(a.src).append(" label=").append(a.label).append(" up=").append(a.val("upgrades")).append(" damage=").append(a.val("base_damage")).append(" count=").append(a.val("count")).append(" group=").append(a.val("group")).append(" score=").append(logits[i]).append(" display=").append(pct(probs.get(a.src)));}if(shop){System.out.println(line);if(b.moves.get(best).val("card_id")==116&&b.moves.get(best).val("upgrades")>0)try{snapshot(b);}catch(Exception ex){System.out.println("[Apo] purge snapshot skipped");}}}
 static void snapshot(Board b)throws java.io.IOException{
  java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();try(java.io.DataOutputStream d=new java.io.DataOutputStream(new java.util.zip.DeflaterOutputStream(out))){d.writeInt(b.rows.size());for(Tok t:b.rows){d.writeUTF(t.type);d.writeUTF(t.table==null?"":t.table);d.writeInt(t.src);d.writeInt(t.cr);d.writeBoolean(t.label!=null);d.writeInt(t.size());for(Map.Entry<String,Integer> v:t.entrySet()){d.writeUTF(v.getKey());d.writeInt(v.getValue());}d.writeInt(t.bags==null?-1:t.bags.length);if(t.bags!=null)for(int v:t.bags)d.writeInt(v);}}
  String s=java.util.Base64.getEncoder().encodeToString(out.toByteArray());for(int i=0;i<s.length();i+=700)System.out.println("[Apo] purgeInput "+i+"/"+s.length()+" "+s.substring(i,Math.min(i+700,s.length())));
 }
 static void deckTest(Encoder e){Choices b=new Choices(e);b.global=b.add("GLOBAL","scalars").v("decision_kind",14).v("select_purpose",4);AbstractCard first=new com.megacrit.cardcrawl.cards.red.Strike_Red(),second=first.makeCopy(),plus=first.makeCopy();plus.upgrade();for(AbstractCard c:new AbstractCard[]{first,second,plus})b.card(c,8,null);Audit.merge(b);for(AbstractCard c:new AbstractCard[]{plus,first,second})b.card(c,12,"删掉 ");b.seal();Audit.merge(b);Details d=new Details(b,"GRID",new float[]{-1,2});if(b.moves.size()!=2||b.cards.get(b.moves.get(d.best).src)!=first||b.cards.get(b.moves.get(0).src)!=plus||b.moves.get(0).val("base_damage")!=9||b.moves.get(1).val("base_damage")!=6||b.moves.get(1).val("count")!=2||!d.header.contains(first.name+"   95.3%"))throw new IllegalStateException("strike grid mapping");System.out.println("[Apo] strike deck grouping and reversed grid display OK");}
 static void verifyDisplay(){
  Board b=new Board(null);int[] src={2,2,4,97,97,0};double[] p={.23,.23,.259,.12,.13,.031};float[] y=new float[p.length];
  for(int i=0;i<p.length;i++){Tok t=b.add("ACTION","card");t.src=src[i];t.label="test"+i;b.moves.add(t);y[i]=(float)Math.log(p[i]);}
  Details d=new Details(b,"FIGHT",y);if(d.best!=2||Math.abs(d.probs.get(2)-.23)>1e-6||Math.abs(d.probs.get(97)-.13)>1e-6||!d.header.endsWith("25.9%"))throw new IllegalStateException("action display");
  y[1]=0;d=new Details(b,"FIGHT",y);if(d.best!=1||d.header.contains("合计")||!d.header.endsWith(pct(d.probs.get(2))))throw new IllegalStateException("target display");System.out.println("[Apo] best target card, potion and header OK");
 }
 boolean currentFight(){
  if(AbstractDungeon.player==null||AbstractDungeon.player.hand.size()!=board.cards.size())return false;
  for(Map.Entry<Integer,AbstractCard> c:board.cards.entrySet()){int i=c.getKey()-1;if(i<0||i>=AbstractDungeon.player.hand.size()||AbstractDungeon.player.hand.group.get(i)!=c.getValue())return false;}
  for(Integer id:board.bottles.keySet()){int i=id-97;if(i<0||i>=AbstractDungeon.player.potions.size()||AbstractDungeon.player.potions.get(i)!=board.bottles.get(id))return false;}
  for(com.megacrit.cardcrawl.monsters.AbstractMonster m:board.enemies.values())if(m.isDeadOrEscaped()||m.halfDead||m.isDying)return false;
  return true;
 }
 int displayed(){int i=reviewed;return i<0?best:i;}
 String title(){int i=reviewed;if(i>=0)return "牌组复核："+board.moves.get(i).label+"  ·  百分比为原策略";return checking?"牌组复核中…  ·  百分比为原策略":header;}
 void tag(SpriteBatch sb,int id,float x,float y,float scale){Double p=probs.get(id);Color col=p==null?Color.LIGHT_GRAY:board.moves.get(displayed()).src==id?Settings.GREEN_TEXT_COLOR:p>=.1?Settings.GOLD_COLOR:Settings.CREAM_COLOR;
 if(x<0||x>Settings.WIDTH||y<0||y>Settings.HEIGHT*.93f)return;float s=Settings.scale*scale;Color saved=new Color(sb.getColor());sb.setColor(.035f,.06f,.085f,.89f);sb.draw(ImageMaster.WHITE_SQUARE_IMG,x-56*s,y-18*s,112*s,36*s);sb.setColor(saved);FontHelper.renderFontCentered(sb,FontHelper.tipHeaderFont,p==null?"—":pct(p),x,y,col,scale);}
 void draw(SpriteBatch sb){boolean fight=mode.equals("FIGHT");if(fight&&!currentFight())return;float s=Settings.scale,w=Settings.WIDTH,h=Settings.HEIGHT;float y=h*(fight?.79f:.865f);FontHelper.renderFontCentered(sb,FontHelper.tipHeaderFont,title(),w*.5f,y,Settings.GOLD_COLOR);if(!sub.isEmpty())FontHelper.renderFontCentered(sb,FontHelper.tipHeaderFont,sub,w*.5f,y-34*s,Settings.CREAM_COLOR,.85f);
 String extra=preview;if(extra!=null)FontHelper.renderFontCentered(sb,FontHelper.tipHeaderFont,extra,w*.5f,y-(mode.equals("SHOP_SCREEN")?98:66)*s,Settings.CREAM_COLOR,.8f);
  if(fight||mode.equals("CARD_REWARD")||mode.equals("GRID"))for(Map.Entry<Integer,AbstractCard> pair:board.cards.entrySet()){AbstractCard c=pair.getValue();if(c==null||c.drawScale<.15f)continue;float cy=c.current_y+AbstractCard.IMG_HEIGHT*c.drawScale*.51f+16*s;if(fight)cy=Math.max(cy,h*.19f);tag(sb,pair.getKey(),c.current_x,cy,fight&&board.cards.size()>7?.78f:.96f);}
 if(fight){for(Integer id:board.bottles.keySet()){Hitbox hb=board.bottles.get(id).hb;tag(sb,id,hb.cX,hb.cY-61*s,.72f);}Tok a=board.moves.get(best);if(a.cr>1&&board.enemies.get(a.cr)!=null){Hitbox hb=board.enemies.get(a.cr).hb;FontHelper.renderFontCentered(sb,FontHelper.tipHeaderFont,"◆ 目标",hb.cX,hb.cY,Settings.GREEN_TEXT_COLOR);}}
 if(mode.equals("MAP")){Choices b=(Choices)board;for(Integer id:b.nodes.keySet()){Hitbox hb=b.nodes.get(id).hb;tag(sb,id,hb.cX,hb.cY+47*s,.8f);}}
 }
}