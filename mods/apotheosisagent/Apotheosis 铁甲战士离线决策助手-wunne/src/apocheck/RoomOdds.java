package apocheck;
import java.util.*;
import com.megacrit.cardcrawl.relics.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import static com.megacrit.cardcrawl.dungeons.AbstractDungeon.*;
final class RoomOdds {
 static Map<Integer,Integer> roll(float monster,float shop,float treasure,boolean inShop,boolean juzu,int tiny){
  if(tiny==3)return Collections.singletonMap(5,10000);
  int m=(int)(monster*100f),s=inShop?0:(int)(shop*100f),t=(int)(treasure*100f);int[] p=new int[7];
  for(int i=0;i<100;i++){int id=i>=Math.min(99,m+s)&&i<m+s+t?5:i>=Math.min(99,m)&&i<m+s?4:i<m&&!juzu?1:6;p[id]+=100;}
  Map<Integer,Integer> out=new TreeMap<>();for(int i=1;i<p.length;i++)if(p[i]>0)out.put(i,p[i]);return out;
 }
 static boolean cursed(){for(AbstractCard c:player.masterDeck.group)if(c.type==AbstractCard.CardType.CURSE&&!"Necronomicurse".equals(c.cardID)&&!"CurseOfTheBell".equals(c.cardID)&&!"AscendersBane".equals(c.cardID))return true;return false;}
 static int flags(){int f=cursed()?1:0;if(player.hasRelic(GoldenIdol.ID))f|=2;
  if(!player.hasRelic(Ectoplasm.ID)){AbstractRelic bank=player.getRelic(MawBank.ID);if(bank!=null&&!bank.usedUp)f|=4;if(player.hasRelic(SsserpentHead.ID))f|=8;if(player.hasRelic(BloodyIdol.ID)&&!player.hasRelic(MarkOfTheBloom.ID))f|=16;}return f;}
 static boolean allowed(int id,int act,int floor,int y,int gold,int hp,int max,int relics,int flags){switch(id){
  case 9:case 28:return floor>6;case 44:return (flags&2)!=0||hp*2<=max;case 40:return gold>=35;case 4:return gold>=75;case 7:return y>7;
  case 16:return (flags&1)!=0;case 10:return act>=2&&gold>=75;case 12:return act>=2;case 13:return act<=2;case 21:return act==2&&hp>12;case 30:return act==2&&relics>=2;case 41:return act==2&&gold>=50;case 45:return gold>=50;case 36:return act==3;default:return true;}}
 static Map<Integer,Integer> events(Encoder e,int act,int floor,int y,int gold,int hp,int max,int relics,int flags,List<String> ordinary,List<String> shrines,List<String> once){
  int gains=0;if((flags&4)!=0){gold+=12;gains++;}if((flags&8)!=0){gold+=50;gains++;}if((flags&16)!=0)hp=Math.min(max,hp+5*gains);
  List<Integer> a=new ArrayList<>(),b=new ArrayList<>();for(List<String> src:Arrays.asList(ordinary,shrines,once))for(String name:src){int id=e.id("events",name);if(id<=0)return Collections.emptyMap();if(src==shrines||allowed(id,act,floor+1,y,gold,hp,max,relics,flags))(src==ordinary?a:b).add(id);}
  TreeMap<Integer,Integer> w=new TreeMap<>();for(int id:a)w.merge(id,3*Math.max(1,b.size()),Integer::sum);for(int id:b)w.merge(id,Math.max(1,a.size()),Integer::sum);return EncounterPools.normalize(w);
 }
}
