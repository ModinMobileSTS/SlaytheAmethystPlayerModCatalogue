package apocheck;
import java.util.*;
import apocheck.Encoder.Tok;
import com.google.gson.JsonObject;
import com.megacrit.cardcrawl.map.MapRoomNode;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.relics.WingBoots;
import static com.megacrit.cardcrawl.dungeons.AbstractDungeon.*;

final class Route {
 // Internal indices follow the original 48-column path table.
 static final class Node {
  int row,k,flight=255; boolean ending;
  int[][] memo=new int[4][];
  List<Node> children=new ArrayList<>(),flights=new ArrayList<>();
  Node(int row,int k){this.row=row;this.k=k;}
  void edge(Node child,boolean wing){(wing?flights:children).add(child);flight=Math.min(flight,child.flight+(wing?1:0));}
  int[] stats(int boots){
   if(memo[boots]!=null)return memo[boots];
   int[] v=new int[48];v[0]=1;v[1]=k;v[2]=row;v[18]=1;v[21]=flight;
   boolean first=true;
   for(int w=0;w<=Math.min(boots,1);w++)for(Node child:w==0?children:flights){
    int[] t=child.stats(boots-w);v[3]=1+t[3];
    for(int j=4;j<=12;j+=2)range(v,j,t[j],t[j+1],first);
    for(int j=33;j<=39;j+=2)range(v,j,t[j],t[j+1],first);
    for(int i=0;i<4;i++){
     int kind=i==0?4:i==1?3:i==2?2:6;boolean here=child.k==kind;
     int d=here?1:t[22+i]==0?0:1+t[22+i];
     if(d>0){
      if(i<=1){boolean empty=v[22+i]==0;int index=29+i*2;
       range(v,index,here?0:t[index],here?0:t[index+1],empty);
       if(i==1){v[18]=0;for(int j=14;j<=16;j+=2)range(v,j,here?0:t[j],here?0:t[j+1],empty);}
      }
      if(v[22+i]==0||d<v[22+i])v[22+i]=d;
     }
     if(i<3){int j=28-i,m=here?1:t[j]==0?0:t[j]+1;v[j]=first?m:(m==0||v[j]==0?0:Math.max(v[j],m));}
    }
    for(int h=1;h<=3;h++){int need=h-(k==2?1:0);if(t[7]<need)continue;
     int rest=(k==3?1:0)+(need==0?t[9]:t[40+need]);int normal=(k==1?1:0)+(need==0?t[4]:t[43+need]);
     v[40+h]=Math.max(v[40+h],rest);int idx=43+h;if(v[idx]==0||v[idx]>normal+1)v[idx]=normal+1;
    }
    v[47]=Math.max(v[47],t[47]+(k==3&&child.k==2?1:0));first=false;
   }
   for(int i=44;i<=46;i++)if(v[i]>0)v[i]--;
   if(k>=1&&k<=4||k==6)inc(v,k==6?12:2+2*k);
   if(k==1||k==2){if(v[18]==0){inc(v,12+k*2);inc(v,31);}if(v[22]>0)inc(v,29);}
   if(k==2||k==3){if(ending||row>=10)inc(v,37+(k-2)*2);else if(row<=8)inc(v,33+(k-2)*2);}
   return memo[boots]=v;
  }
 }
 static void range(int[] v,int j,int lo,int hi,boolean first){v[j]=first?lo:Math.min(v[j],lo);v[j+1]=Math.max(v[j+1],hi);}
 static void inc(int[] v,int j){v[j]++;v[j+1]++;}
 static void put(Tok t,Node n,int boots,int green){int[] v=n.stats(boots);String prefix=n.row==0?"root":"path";
  for(int i=0;i<44;i++){int a=i<17?v[i+3]:i==17?0:v[i+4];if(i==16)a=green==1?(n.flight<=boots?1:2):green;if(i==17&&green==1)a=Math.min(3,n.flight+1);t.v(prefix+i,a);}
 }
 static void root(Encoder e,Tok t,float[] x){JsonObject p=e.f.getAsJsonObject("paths").getAsJsonObject("root_path");float[] sum=new float[256];
  for(int i=0;i<44;i++){int v=Math.min(t.val("root"+i),p.getAsJsonArray("hi").get(i).getAsInt());if(v>p.getAsJsonArray("lo").get(i).getAsInt())e.row(sum,v+p.getAsJsonArray("off").get(i).getAsInt());}
  float[] w=e.net.get("encoder.room_root.weight");for(int i=0;i<256;i++)x[i]+=CombatNet.dot(w,i*256,sum,0,256);
 }
 static void attach(Choices b){if(map==null||map.isEmpty()||player==null)return;
  boolean ending="TheEnding".equals(id);int height=ending?3:15;if(map.size()<height)return;
  int green=!Settings.isFinalActAvailable?0:Settings.hasEmeraldKey?3:1;
  int boots=player.hasRelic(WingBoots.ID)?Math.max(0,Math.min(3,player.getRelic(WingBoots.ID).counter)):0;
  MapRoomNode marker=getCurrMapNode();String key=actNum+":"+floorNum+":"+boots+":"+green+":"+firstRoomChosen+":"+System.identityHashCode(map)+":"+System.identityHashCode(marker)+":"+(marker==null?0:b.symbol(marker))+":"+(marker!=null&&marker.hasEmeraldKey);
  if(key.equals(lastKey)&&lastRoom!=null){b.rows.add(SearchProbe.copy(lastRoom));options(b,lastNodes,boots,green);return;}
  Map<MapRoomNode,Node> all=new IdentityHashMap<>();Node boss=new Node(16,7),start=new Node(0,0);
  for(int y=height-1;y>=0;y--)for(MapRoomNode n:map.get(y)){
   if(n.getRoom()==null||!n.hasEdges()&&!(ending&&y==2))continue;
   Node a=new Node(y+1,n.hasEmeraldKey?2:b.symbol(n));a.ending=ending;all.put(n,a);if(n.hasEmeraldKey)a.flight=0;
   if(y+1==height)a.edge(boss,false);else for(MapRoomNode m:map.get(y+1))if(all.containsKey(m))a.edge(all.get(m),!n.isConnectedTo(m));
   if(y==0)start.edge(a,false);
  }
  MapRoomNode now=getCurrMapNode();Node here=!firstRoomChosen?start:now!=null&&now.getRoom() instanceof com.megacrit.cardcrawl.rooms.MonsterRoomBoss?boss:all.get(now);
  if(here==null||start.children.isEmpty())return;
  Tok room=b.add("ROOM","paths").v("row",here.row).v("room_symbol",here.k).v("burning",here!=start&&now!=null&&now.hasEmeraldKey?1:0);put(room,here,boots,green);
  Map<Integer,Node> byPos=new HashMap<>();for(Map.Entry<MapRoomNode,Node> pair:all.entrySet())byPos.put(pos(pair.getKey()),pair.getValue());
  lastRoom=SearchProbe.copy(room);lastNodes=byPos;lastKey=key;options(b,byPos,boots,green);
 }
 private static String lastKey;private static Tok lastRoom;private static Map<Integer,Node> lastNodes;
 static int pos(MapRoomNode n){return (n.y<<16)|(n.x&65535);}
 static void options(Choices b,Map<Integer,Node> all,int boots,int green){
  for(Tok t:b.rows)if(t.type.equals("OPTION")&&b.nodes.containsKey(t.src)){Node n=all.get(pos(b.nodes.get(t.src)));if(n!=null)put(t,n,Math.max(0,boots-t.val("needs_wing")),green);}
 }
 static void check(Encoder e){Node boss=new Node(16,7),rest=new Node(15,3),elite=new Node(14,2),shop=new Node(14,4),m=new Node(13,1),root=new Node(0,0);rest.edge(boss,false);elite.flight=0;elite.edge(rest,false);shop.edge(rest,false);m.edge(shop,false);m.edge(elite,true);root.edge(m,false);
  int[] a=m.stats(0),b=m.stats(1);if(a[7]!=0||a[28]!=1||b[7]!=1||b[28]!=0||b[23]!=2||b[32]!=2||b[31]!=1||b[41]!=1||b[44]!=1||rest.stats(0)[18]!=1||m.flight!=1)throw new IllegalStateException("route counts");
  Choices q=new Choices(e);q.global=q.add("GLOBAL","scalars").v("decision_kind",6);q.add("VALUE",null);Tok r=q.add("ROOM","paths").v("row",0);put(r,root,1,1);Tok l=q.option(1,"a"),h=q.option(1,"b");put(l,m,0,1);put(h,m,1,1);q.seal();float[] y=e.score(q.rows);if(y.length!=2||y[0]==y[1]||l.val("path16")!=2||h.val("path16")!=1)throw new IllegalStateException("route scoring");System.out.println("[Apo] route root, fork, wing, 44 fields OK");
 }
}
