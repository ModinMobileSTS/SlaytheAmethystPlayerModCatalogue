package apocheck;
import apocheck.Encoder.Tok;
import static apocheck.SearchProbe.*;
final class PreviewTest {
 static void require(boolean ok,String name){if(!ok)throw new IllegalStateException("preview: "+name);}
 static Tok move(Board b,String id){for(Tok t:b.moves)if(t.val("card_id")==b.e.id("cards",id))return t;throw new IllegalStateException(id);}
 static void check(Encoder e){
  Board b=new Board(e);Tok g=b.add("GLOBAL","scalars").v("turn",1).v("decision_kind",1).v("hand_size",4);b.add("VALUE",null);
  Tok p=b.add("PLAYER","scalars").v("energy",5).v("incoming",9).v("hand_size",4).v("hp",65).v("max_hp",80);p.cr=1;
  Tok m=b.add("MONSTER","monsters").v("hp",50).v("max_hp",50).v("block",3).v("hp_block",53);m.cr=2;
  for(String name:new String[]{"Bash","Twin Strike","Inflame","Iron Wave"}){
   int id=e.id("cards",name);require(id>0,name);boolean buff=name.equals("Inflame"),bash=name.equals("Bash");int damage=buff?-1:bash?8:5,cost=bash?2:1,block=name.equals("Iron Wave")?5:-1;
   Tok t=b.add("CARD","card").v("loc",1).v("card_id",id).v("count",1).v("cost",cost).v("cost_for_turn",cost).v("base_block",block).v("block",block).v("base_damage",damage).v("damage",damage).v("magic",buff||bash?2:-1).v("playable_now",1);t.src=b.moves.size()+1;e.content(t);b.play(t,hits(b,t),name,buff?null:m,damage);
  }b.finish();
  Board bash=after(b,move(b,"Bash"));require(find(bash,"MONSTER",2,0).val("hp")==45&&amount(bash,2,"Vulnerable")==2&&find(bash,"PLAYER",1,0).val("energy")==3,"bash order");
  require(move(bash,"Twin Strike").val("target_left")==31,"round per hit");
  Board buff=after(bash,move(bash,"Inflame"));require(amount(buff,1,"Strength")==2&&buff.rows.get(0).val("discard_size")==1&&move(buff,"Twin Strike").val("hover_dmg")==10,"strength");
  Board twin=after(buff,move(buff,"Twin Strike"));require(find(twin,"MONSTER",2,0).val("hp")==25,"double hit");
  Board iron=after(twin,move(twin,"Iron Wave"));require(find(iron,"MONSTER",2,0).val("hp")==15&&find(iron,"PLAYER",1,0).val("incoming_net")==4&&iron.moves.size()==1,"wave");
  require(g.val("hand_size")==4&&m.val("hp")==50&&p.val("energy")==5&&amount(b,1,"Strength")==0,"input isolation");
  require(e.score(buff.rows).length==buff.moves.size(),"action count");
  require(follow(iron,()->false)==null,"end turn");
  boolean cancelled=false;try{follow(bash,()->true);}catch(java.util.concurrent.CancellationException ok){cancelled=true;}require(cancelled,"cancel");
  Board firstBuff=after(b,move(b,"Inflame"));Board reverse=after(firstBuff,move(firstBuff,"Bash"));require(find(reverse,"MONSTER",2,0).val("hp")==43&&find(buff,"MONSTER",2,0).val("hp")==45,"order");
  for(Board branch:new Board[]{bash,firstBuff}){Tok second=follow(branch,()->false);float[] scores=e.score(branch.rows);int k=0;for(int i=1;i<scores.length;i++)if(scores[i]>scores[k])k=i;Tok predicted=branch.moves.get(k);require(predicted.val("verb")==0?second==null:second==predicted&&after(branch,second)!=null,"policy continuation");}
  Tok sample=new Tok("ACTION","card");sample.label="第3张 打击";require(!sequence(move(b,"Bash"),sample).contains("第3张"),"slot");System.out.println("[Apo] two-step policy, order, cancellation OK");System.out.println("[Apo] Bash > Inflame > Twin Strike > Iron Wave OK");
 }
}
