package apocheck;
import java.util.*;
final class EncounterPools {
 // Original encounter numbers, one-based, in the order used by the dungeon pools.
 static final int[][] WEAK={{},{24,36,2,56},{61,19,51,5,4},{7,47,10},{}};
 static final int[][] ELITE={{},{34,38,9},{33,54,16},{31,46,49},{53}};
 static final int[][] HARD={{},{15,32,41,40,42,27,28,48,8,1},{20,50,57,58,17,25,6,52},{62,67,12,44,60,37,7,68},{}};
 static final int[][] W={{},{4,2,4,4,2,3,3,2,4,4},{2,2,6,4,6,3,3,3},null,null};
 static boolean has(int[] ids,int id){for(int i:ids)if(i==id)return true;return false;}
 static Map<Integer,Integer> normalize(TreeMap<Integer,Integer> w){int total=0,best=0,peak=0,sum=0;for(Map.Entry<Integer,Integer> t:w.entrySet()){int v=t.getValue();total+=v;if(v>peak){peak=v;best=t.getKey();}}
  if(total==0)return w;for(Map.Entry<Integer,Integer> t:w.entrySet()){int p=(int)(t.getValue()/(double)total*10000+.5);t.setValue(p);sum+=p;}w.put(best,w.get(best)+10000-sum);return w;
 }
 static boolean excluded(int a,int last,int id){
  if(a==1)return (last==41||last==15)&&id==27||last==15&&id==48||last==2&&id==8||last==56&&(id==40||id==42);
  if(a==2)return last==61&&id==50||(last==5||last==19)&&id==20||last==19&&id==25;
  return last==7&&id==7||last==47&&id==47||last==10&&id==12;
 }
 static Map<Integer,Integer> next(int a,boolean elite,int n,int last,int older){
  if(a<1||a>4||n<0)return Collections.emptyMap();if(a==4)return elite&&n<3?Collections.singletonMap(53,10000):Collections.emptyMap();
  int limit=a==1?3:2;boolean first=!elite&&n==limit,hard=!elite&&n>=limit;
  if(!elite&&n>limit+12)return Collections.emptyMap();if(elite&&n%10==0)last=0;else if(n>0&&last==0)return Collections.emptyMap();
  if(!elite&&!first&&n>1&&older==0)return Collections.emptyMap();int[] ids=elite?ELITE[a]:hard?HARD[a]:WEAK[a];
  TreeMap<Integer,Integer> weights=new TreeMap<>();for(int j=0;j<ids.length;j++){int id=ids[j];if(first?excluded(a,last,id):id==last||!elite&&id==older)continue;weights.put(id,hard&&W[a]!=null?W[a][j]:1);}return normalize(weights);
 }
 // Never consult queued encounters. Only entries already revealed to the player count.
 static Map<Integer,Integer> history(Encoder e,List<? extends Map> log,int act,int start,int floor,String current,boolean elite){
  if(act<1||act>4||start<1||start>floor+1||log==null)return Collections.emptyMap();TreeMap<Integer,Integer> seen=new TreeMap<>();
  for(Map row:log){Object f=row.get("floor");if(!(f instanceof Number))return Collections.emptyMap();int pos=((Number)f).intValue();if(pos<start||pos>floor)continue;
   int id=e.id("encounters",String.valueOf(row.get("enemies")));if(id==0)return Collections.emptyMap();if(!has(WEAK[act],id)&&!has(HARD[act],id)&&!has(ELITE[act],id))continue;
   Integer old=seen.put(pos,id);if(old!=null&&old!=id)return Collections.emptyMap();}
  if(current!=null){int id=e.id("encounters",current);if(id==0)return Collections.emptyMap();Integer old=seen.put(floor,id);if(old!=null&&old!=id)return Collections.emptyMap();}
  int n=0,last=0,older=0;for(int id:seen.values()){
   if(elite?!has(ELITE[act],id):!has(WEAK[act],id)&&!has(HARD[act],id))continue;
   if(!next(act,elite,n,last,older).containsKey(id))return Collections.emptyMap();n++;older=last;last=id;}
  return next(act,elite,n,last,older);
 }
}
