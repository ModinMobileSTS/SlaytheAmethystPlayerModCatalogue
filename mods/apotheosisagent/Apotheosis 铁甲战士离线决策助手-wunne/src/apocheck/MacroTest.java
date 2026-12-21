package apocheck;
import java.util.zip.ZipFile;
import apocheck.Encoder.Tok;
final class MacroTest {
 static int count(Board b,int up){int n=0;for(Tok t:b.rows)if(t.type.equals("CARD")&&t.val("upgrades")==up)n+=t.val("count");return n;}
 static void check(ZipFile z,Encoder e)throws Exception{
  Choices q=new Choices(e);q.global=q.add("GLOBAL","scalars").v("decision_kind",6).v("gold",80).v("act",1).v("floor",3);q.add("VALUE",null);q.add("PLAYER","scalars").v("hp",60).v("max_hp",80).cr=1;
  Tok strike=q.add("CARD","card").v("loc",8).v("eligible",0).v("card_id",116).v("count",3).v("base_damage",6).v("cost",1);strike.src=1;e.content(strike);q.option(1,"path").v("o_map_symbol",1);q.seal();LongView view=new LongView(q);
  Tok a=SearchProbe.copy(strike);a.type="ACTION";a.src=2;a.v("verb",4).v("sel_loc",12).v("group",8).v("purpose",4).v("loc",12).v("count",1).v("eligible",1);Board removed=view.result(a);
  Tok up=new Tok("CARD","card").v("loc",8).v("eligible",0).v("card_id",116).v("count",1).v("base_damage",9).v("cost",1).v("upgrades",1);e.content(up);view.upgrades.put(2,up);Board upgraded=view.result(a.v("purpose",3));Board buy=view.result(a.v("sel_loc",10).v("price",55));Board take=view.result(a.v("sel_loc",9));Board skip=view.result(new Tok("ACTION","card").v("verb",7));
  if(count(removed,0)!=2||count(upgraded,1)!=1||count(upgraded,0)!=2||count(buy,0)!=4||buy.rows.get(0).val("gold")!=25||count(take,0)!=4||count(skip,0)!=3||strike.val("count")!=3||q.global.val("gold")!=80)throw new IllegalStateException("macro transitions");
  System.out.println("[Apo] deck snapshots OK");
  Encoder w=new Encoder(z,"w_p3c10");long start=System.nanoTime();float x=w.run(upgraded.rows,()->false)[0],y=w.run(removed.rows,()->false)[0];if(x==y)throw new IllegalStateException("W insensitive");System.out.println("[Apo] W tower pair OK ms="+(System.nanoTime()-start)/1000000);
 }
}
