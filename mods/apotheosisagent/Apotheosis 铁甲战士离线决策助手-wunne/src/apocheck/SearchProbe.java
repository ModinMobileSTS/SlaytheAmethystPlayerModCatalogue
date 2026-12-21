package apocheck;
import java.util.*;
import java.util.zip.ZipFile;
import java.util.function.BooleanSupplier;
import apocheck.Encoder.Tok;

// Only compare the two highest distinct plays. Never invoke game actions on the worker.
final class SearchProbe {
 java.io.File archive; Encoder value,macro; boolean disabled,macroDisabled;
 static long free(){Runtime r=Runtime.getRuntime();return r.maxMemory()-r.totalMemory()+r.freeMemory();}
 static Tok copy(Tok t){Tok x=new Tok(t.type,t.table);x.putAll(t);x.cr=t.cr;x.src=t.src;x.label=t.label;x.bags=t.bags;return x;}
 static Tok find(Board b,String type,int cr,int power){for(Tok t:b.rows)if(t.type.equals(type)&&t.cr==cr&&t.val("power_id")==power)return t;return null;}
 static int amount(Board b,int cr,String name){Tok t=find(b,"POWER",cr,b.e.id("powers",name));return t==null?0:t.val("amount");}
 static boolean apply(Board b,int cr,String name,int plus){
  int id=b.e.id("powers",name);if(id<=0||plus<1)return false;
  Tok t=find(b,"POWER",cr,id);if(t==null){t=b.add("POWER","powers").v("power_id",id).v("owner",cr-1).v("side",cr==1?0:1).v("amount2_neg",0).v("just_applied",0).v("power_type",b.e.code("power_type",cr==1?"BUFF":"DEBUFF"));t.cr=cr;}
  int n=t.val("amount")+plus;if(cr==1)n=Math.min(n,999);t.v("amount",n).v("amount_neg",-n);return true;
 }
 static int hits(Board b,Tok t){return t.val("card_id")==b.e.id("cards","Twin Strike")?2:1;}
 static void refresh(Tok t,int strength){if(t.val("base_damage")>0){int d=t.val("base_damage")+strength;t.v("damage",d).v("dmg_live",d);}}
 static Board after(Board b,Tok a){
  int id=a.val("card_id"),cost=a.val("cost_for_turn");boolean bash=id==7,wave=id==b.e.id("cards","Iron Wave"),buff=id==b.e.id("cards","Inflame");
  boolean attack=id==116||bash||wave||hits(b,a)==2;
  if(id<=0||a.val("verb")!=1||(!attack&&id!=33&&!buff)||cost!=(bash?2:1)||a.val("lethal")!=0)return null;
  Board next=new Board(b.e);Tok player=null,monster=null,discard=null;
  for(Tok old:b.rows){if(old.label!=null)continue;Tok t=copy(old);next.rows.add(t);
   if(t.type.equals("PLAYER")||t.type.equals("GLOBAL")){
    t.v("hand_size",t.val("hand_size")-1).v("discard_size",t.val("discard_size")+(buff?0:1)).v("cards_played_this_turn",t.val("cards_played_this_turn")+1);
    if(attack)t.v("attacks_played_this_turn",t.val("attacks_played_this_turn")+1);
    if(t.type.equals("PLAYER")){player=t;if(t.val("energy")<cost)return null;t.v("energy",t.val("energy")-cost);}
   }else if(t.type.equals("MONSTER")&&t.cr==a.cr)monster=t;
   else if(t.type.equals("CARD")&&t.val("loc")==1){
    if(t.src==a.src){discard=t;t.v("loc",3);t.remove("playable_now");t.remove("dmg_live");t.remove("blk_live");}
    else if(player!=null&&player.val("energy")<t.val("cost_for_turn"))t.remove("playable_now");
   }
  }
  if(player==null||discard==null)return null;
  if(buff){next.rows.removeIf(t->t.type.equals("CARD")&&t.src==a.src);if(!apply(next,1,"Strength",a.val("magic")))return null;
   for(Tok t:next.rows)if(t.type.equals("CARD")&&t.val("loc")==1)refresh(t,amount(next,1,"Strength"));}
  if(attack){int d=a.val("hover_dmg")*hits(b,a);if(monster==null||d<=0||d>=monster.val("hp_block"))return null;int block=monster.val("block");monster.v("block",Math.max(0,block-d)).v("hp",monster.val("hp")-Math.max(0,d-block)).v("hp_block",monster.val("hp_block")-d);}
  if(bash&&!apply(next,a.cr,"Vulnerable",a.val("magic")))return null;
  if(id==33||wave){if(a.val("block")<=0)return null;player.v("block",Math.min(999,player.val("block")+a.val("block")));player.v("incoming_net",Math.max(0,player.val("incoming")-player.val("block")));}
  for(Tok m:b.moves){if(m.val("verb")!=1||m.src==a.src||m.val("cost_for_turn")>player.val("energy"))continue;Tok t=copy(m);if(buff)refresh(t,amount(next,1,"Strength"));
   if(m.cr>1&&(buff||attack&&m.cr==a.cr)){
    Tok target=find(next,"MONSTER",m.cr,0);if(target==null)return null;
    int dmg=m.val("hover_dmg");if(buff||bash){if(t.val("base_damage")<=0)return null;dmg=t.val("base_damage")+amount(next,1,"Strength");if(amount(next,m.cr,"Vulnerable")>0)dmg=dmg*3/2;}
    int left=Math.max(0,target.val("hp_block")-dmg*hits(next,t));t.v("hover_dmg",dmg).v("target_left",left).v("lethal",left==0?1:0);
   }next.moves.add(t);}
  next.finish();Audit.merge(next);return next;
 }
 static int other(Details d){Board b=d.board;Tok a=b.moves.get(d.best);if(a.val("verb")!=1)return -1;int j=-1;
  for(int i=0;i<b.moves.size();i++){Tok m=b.moves.get(i);if(m.val("card_id")==a.val("card_id")&&m.cr==a.cr&&m.val("upgrades")==a.val("upgrades"))continue;if(j<0||d.logits[i]>d.logits[j])j=i;}return j;
 }
 static Tok follow(Board b,BooleanSupplier stop){
  if(b.moves.size()<2)return null;
  float[] y=b.e.evaluate(b.rows,stop,false);
  if(y.length!=b.moves.size())return null;
  int best=0;for(int i=1;i<y.length;i++)if(y[i]>y[best])best=i;
  Tok t=b.moves.get(best);return t.val("verb")==1&&t.val("lethal")==0?t:null;
 }
 static String sequence(Tok first,Tok second){return "两步预演："+first.label+"  再  "+second.label.replaceFirst("^第[0-9]+张 +","");}
 static void display(ModelCheck o,Details d,BooleanSupplier stop,String line){synchronized(o){if(!stop.getAsBoolean()&&o.answer==d)d.preview=line;}}
 void compare(ModelCheck owner,Details d,int stamp){if(disabled||!d.mode.equals("FIGHT")||!d.board.simple||owner.epoch!=stamp)return;
  Board b=d.board;int j=other(d);if(j<0)return;Tok a=b.moves.get(d.best),c=b.moves.get(j);Board left=after(b,a),right=after(b,c);if(left==null||right==null)return;
  long end=System.nanoTime()+1000000000L;BooleanSupplier stop=()->owner.epoch!=stamp||System.nanoTime()>=end;
  try{if(value==null){if(free()<100L<<20)return;try(ZipFile z=new ZipFile(archive)){value=new Encoder(z,"v_c10");}}
   if(stop.getAsBoolean()||free()<32L<<20)return;
   long start=System.nanoTime();float x=value.run(left.rows,stop)[0],y=value.run(right.rows,stop)[0];
   if(Math.abs(x-y)>=1e-5)display(owner,d,stop,"一步预演："+(x>y?a:c).label+"   （仅比较两种出牌）");
   long now=System.nanoTime();if(stop.getAsBoolean()||end-now<(now-start)*3/2||left.moves.size()<2||right.moves.size()<2||free()<32L<<20)return;
   Tok u=follow(left,stop);if(u==null)return;Board l2=after(left,u);if(l2==null)return;
   Tok v=follow(right,stop);if(v==null)return;Board r2=after(right,v);if(r2==null||stop.getAsBoolean())return;
   float lx=value.run(l2.rows,stop)[0],ry=value.run(r2.rows,stop)[0];
   if(Math.abs(lx-ry)>=1e-5)display(owner,d,stop,lx>ry?sequence(a,u):sequence(c,v));
  }catch(java.util.concurrent.CancellationException ignored){}catch(Exception|OutOfMemoryError ex){disabled=true;value=null;owner.log(ex);}
 }
 static void check(Encoder e){Board b=new Board(e);b.add("GLOBAL","scalars").v("turn",1).v("decision_kind",1).v("hand_size",2);b.add("VALUE",null);Tok p=b.add("PLAYER","scalars").v("energy",1).v("incoming",8).v("hand_size",2);p.cr=1;Tok m=b.add("MONSTER","monsters").v("hp",20).v("max_hp",20).v("block",2).v("hp_block",22);m.cr=2;
  for(int id:new int[]{116,33}){Tok t=b.add("CARD","card").v("loc",1).v("card_id",id).v("count",1).v("cost_for_turn",1).v("block",id==33?5:-1);t.src=b.moves.size()+1;b.play(t,1,"test",id==116?m:null,6);}b.finish();Board x=after(b,b.moves.get(0)),y=after(b,b.moves.get(1));if(x.rows.get(3).val("hp")!=16||y.rows.get(2).val("incoming_net")!=3||x.moves.size()!=1||p.val("energy")!=1||m.val("hp")!=20)throw new IllegalStateException("preview");PreviewTest.check(e);System.out.println("[Apo] preview checks OK");}
}
