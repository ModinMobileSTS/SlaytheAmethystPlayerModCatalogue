package apocheck;
import java.util.*;
import com.google.gson.*;
import apocheck.Encoder.Tok;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.helpers.EventHelper;
import com.megacrit.cardcrawl.rooms.*;
import com.megacrit.cardcrawl.relics.*;
import static com.megacrit.cardcrawl.dungeons.AbstractDungeon.*;
final class Outlook {
 // Game thread only. Cached data contains no player, room, or mutable game objects.
 String key;int[] cached;
 static void pack(List<Integer> out,int group,Map<Integer,Integer> p){for(Map.Entry<Integer,Integer> x:p.entrySet()){if(out.size()>=144)return;out.add(group);out.add(x.getKey());out.add(x.getValue());}}
 static int[] freeze(List<Integer> data){int[] a=new int[data.size()];for(int i=0;i<a.length;i++)a[i]=data.get(i);return a;}
 static boolean complete(List<? extends Map> fights,List<String> path,int start,int floor,String active){
  if(floor<start)return true;if(fights==null||path==null||path.size()<floor-1)return false;
  Set<Integer> floors=new HashSet<>();for(Map f:fights)if(f.get("floor") instanceof Number)floors.add(((Number)f.get("floor")).intValue());
  if(active!=null)floors.add(floor);for(int i=start;i<=Math.min(floor,path.size());i++){String t=path.get(i-1);if(("M".equals(t)||"E".equals(t))&&!floors.contains(i))return false;}return true;
 }
 void attach(Board b){
  if(actNum<1||actNum>4||map==null||map.isEmpty()||b.rows.isEmpty()||b.moves.isEmpty())return;
  Tok room=null;for(Tok t:b.rows)if("ROOM".equals(t.type)){room=t;break;}
  if(room==null){if(b.rows.size()>=180)return;Choices temp=new Choices(b.e);Route.attach(temp);if(temp.rows.isEmpty())return;room=temp.rows.get(0);b.rows.add(b.rows.size()-b.moves.size(),room);}
  AbstractRoom here=getCurrRoom();List<Float> chances=EventHelper.getChances();Tok g=b.rows.get(0);
  String[] names={"monster","shop","treasure"};for(int j=0;j<3;j++){int v=Math.round(chances.get(j+1)*1000f);g.v("event_chance_"+names[j],v).v("chances"+j,v/10);}
  if(here instanceof MonsterRoomBoss||room.val("row")==16)return;
  int y=firstRoomChosen?getCurrMapNode().y+1:0,start=floorNum-y+1;
  boolean inShop=here instanceof ShopRoom;AbstractRelic tiny=player.getRelic(TinyChest.ID);int counter=tiny==null?-1:tiny.counter;
  boolean juzu=player.hasRelic(JuzuBracelet.ID);int flags=RoomOdds.flags();
  String active=here instanceof MonsterRoom&&here.phase==AbstractRoom.RoomPhase.COMBAT?lastCombatMetricKey:null;
  List<? extends Map> fights=CardCrawlGame.metricData==null?null:CardCrawlGame.metricData.damage_taken;
  List<String> path=CardCrawlGame.metricData==null?null:CardCrawlGame.metricData.path_per_floor;
  StringBuilder state=new StringBuilder(384);state.append(Arrays.asList(actNum,floorNum,y,inShop,active,chances,counter,juzu,flags,player.gold,player.currentHealth,player.maxHealth,player.relics.size(),eventList,shrineList,specialOneTimeEventList));
  if(fights!=null)for(Map f:fights){Object num=f.get("floor");if(!(num instanceof Number)||((Number)num).intValue()>=start)state.append('|').append(num).append(':').append(f.get("enemies"));}
  if(path!=null)state.append('/').append(path.size()).append(path.subList(Math.min(path.size(),Math.max(0,start-1)),path.size()));String k=state.toString();
  if(!k.equals(key)){
   List<Integer> data=new ArrayList<>();
   if(!(here instanceof MonsterRoom&&here.phase==AbstractRoom.RoomPhase.COMBAT&&active==null)&&complete(fights,path,start,floorNum,active))for(int group=1;group<=2;group++)pack(data,group,EncounterPools.history(b.e,fights,actNum,start,floorNum,active,group==2));
   if(actNum<4){pack(data,3,RoomOdds.roll(chances.get(1),chances.get(2),chances.get(3),inShop,juzu,counter));
    if(eventList!=null&&shrineList!=null&&specialOneTimeEventList!=null)pack(data,4,RoomOdds.events(b.e,actNum,floorNum,y,player.gold,player.currentHealth,player.maxHealth,player.relics.size(),flags,eventList,shrineList,specialOneTimeEventList));}
   cached=freeze(data);key=k;
  }
  room.bags=cached;
 }
 // Worker only: use this encoder's own weights, never alter the embedding tables.
 private int[] previous;private float[] delta;private boolean unsupported;
 synchronized void apply(Encoder e,int[] a,float[] x){if(a==null||a.length==0||unsupported)return;
  if(!Arrays.equals(previous,a))try{delta=project(e,a);previous=a;}catch(RuntimeException ex){unsupported=true;System.out.println("[Apo] room probability fallback: "+ex);return;}
  for(int i=0;i<256;i++)x[i]+=delta[i];
 }
 static float[] project(Encoder e,int[] a){JsonObject fp=e.f.getAsJsonObject("paths");float[] out=new float[256],ids=e.net.get("featurizer.enc_monster"),counts=e.net.get("featurizer.enc_count");JsonArray mm=fp.getAsJsonArray("monster_meta");
  for(int j=0;j<4;j++){float[] sum=new float[256];boolean used=false;JsonArray meta=fp.getAsJsonArray("bag_meta").get(j).getAsJsonArray();
   for(int k=0;k<a.length;k+=3){if(a[k]!=j+1||a[k+1]<=0)continue;used=true;int id=Math.min(a[k+1],meta.get(1).getAsInt());float p=a[k+2]/10000f;float[] part=new float[256];e.row(part,id+meta.get(2).getAsInt());
    if(j<2)for(int h=id*8;h<(id+1)*8;h++)if(ids[h]>0){float[] m=new float[256];e.row(m,mm.get(2).getAsInt()+Math.min(mm.get(1).getAsInt(),(int)ids[h]));float scale=counts[h]/100f;for(int d=0;d<256;d++)part[d]+=m[d]*scale;}
    for(int d=0;d<256;d++)sum[d]+=p*part[d];}
   if(!used)continue;String name=fp.getAsJsonArray("room_bags").get(j).getAsString();float[] w=e.net.get("encoder.room_bags."+name+".weight");for(int d=0;d<256;d++)out[d]+=CombatNet.dot(w,d*256,sum,0,256);
  }return out;
 }
}
