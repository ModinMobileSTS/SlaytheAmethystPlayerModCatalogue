package apocheck;
import java.util.*;import apocheck.Encoder.Tok;
final class OutlookTest {
 static Map<String,Object> fight(Number f,String name){Map<String,Object> m=new HashMap<>();m.put("floor",f);m.put("enemies",name);return m;}
 static void test(boolean ok,String what){if(!ok)throw new IllegalStateException("outlook "+what);}
 static void check(Encoder e){
  List<Map<String,Object>> log=Arrays.asList(fight(1.0,"Cultist"),fight(2,"Jaw Worm"),fight(3,"Lagavulin Event"),fight(4,"Gremlin Nob"),fight(5,"Small Slimes"));
  Map<Integer,Integer> m=EncounterPools.history(e,log,1,1,5,"Small Slimes",false),elite=EncounterPools.history(e,log,1,1,5,null,true);
  test(m.size()==8&&!m.containsKey(40)&&!m.containsKey(42)&&elite.size()==2&&elite.get(9)==5000&&elite.get(38)==5000,"pools");
  test(m.equals(EncounterPools.history(e,log.subList(0,4),1,1,5,"Small Slimes",false))&&EncounterPools.history(e,log,2,18,18,"Chosen",false).size()==4&&EncounterPools.history(e,log,1,1,5,"unknown",false).isEmpty(),"history");
  test(!Outlook.complete(log.subList(0,1),Arrays.asList("M","M"),1,2,null),"missing");
  Map<Integer,Integer> q=RoomOdds.roll(.1f,.03f,.02f,false,false,-1);test(q.get(6)==8500&&RoomOdds.roll(.1f,.03f,.02f,true,true,0).get(6)==9800&&RoomOdds.roll(.1f,.03f,.02f,true,false,3).get(5)==10000,"question");
  Map<Integer,Integer> ev=RoomOdds.events(e,1,5,5,24,70,80,1,4,Arrays.asList("The Cleric","Dead Adventurer"),Arrays.asList("Golden Shrine"),Arrays.asList("Fountain of Cleansing"));
  test(ev.size()==2&&ev.get(40)==7500&&ev.get(19)==2500&&RoomOdds.allowed(16,1,6,5,0,0,0,0,1),"event");
  Choices b=new Choices(e);b.global=b.add("GLOBAL","scalars").v("decision_kind",8+1);b.add("VALUE",null);Tok room=b.add("ROOM","paths").v("row",5).v("room_symbol",1);b.option(4,"a").v("o_reward_type",2).v("o_gold",17);b.skip(2,"b");b.seal();float[] base=e.score(b.rows);List<Integer> d=new ArrayList<>();Outlook.pack(d,1,m);Outlook.pack(d,2,elite);Outlook.pack(d,3,q);Outlook.pack(d,4,ev);room.bags=Outlook.freeze(d);float[] a=e.score(b.rows);test(a.length==2&&Float.isFinite(a[0])&&Float.isFinite(a[1])&&!Arrays.equals(a,base)&&Arrays.equals(a,e.score(b.rows)),"cache");room.bags=new int[]{3,5,10000};test(!Arrays.equals(a,e.score(b.rows)),"refresh");room.bags=null;test(Arrays.equals(base,e.score(b.rows)),"fallback");System.out.println("[Apo] history, four room groups, policy, cache refresh and fallback OK");
 }
}
