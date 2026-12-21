package apocheck;
import apocheck.Encoder.Tok;
import java.util.*;
import java.util.function.BooleanSupplier;
import java.util.zip.ZipFile;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.rooms.*;
import com.megacrit.cardcrawl.rewards.RewardItem;
import static com.megacrit.cardcrawl.dungeons.AbstractDungeon.*;
import static apocheck.SearchProbe.*;

final class LongView {
 final Choices mapState; final Map<Integer,Tok> upgrades=new HashMap<>();
 LongView(Choices map){mapState=map;}
 // Main thread only: capture the same next-map choices for both alternatives.
 static LongView capture(Board b,String mode){
  if(b.moves.size()<2||b.rows.get(0).val("turn")!=0||!firstRoomChosen||getCurrMapNode().y>=14)return null;
  if(mode.equals("GRID")){
   Tok g=b.rows.get(0);int p=g.val("select_purpose");if(!(getCurrRoom() instanceof RestRoom)||g.val("select_max")!=1||g.val("select_picked")!=0||(p!=3&&p!=4))return null;
  }else if(mode.equals("CARD_REWARD")){
   if(!(getCurrRoom() instanceof MonsterRoom)||getCurrRoom() instanceof MonsterRoomBoss||cardRewardScreen.rItem==null||!combatRewardScreen.rewards.contains(cardRewardScreen.rItem))return null;
   for(RewardItem r:combatRewardScreen.rewards)if(r!=cardRewardScreen.rItem&&!r.isDone&&!r.ignoreReward)return null;
  }else if(!mode.equals("SHOP_SCREEN")||!(getCurrRoom() instanceof ShopRoom))return null;
  if(player.hasRelic("CeramicFish")||player.hasRelic("Darkstone Periapt")||player.hasRelic("Hoarder")||player.hasRelic("Orrery")&&mode.equals("CARD_REWARD"))return null;
  Choices map=new Choices(b.e);map.collect("MAP");if(map.moves.isEmpty()||map.rows.size()>48||map.originals.size()!=player.masterDeck.size())return null;
  // Purchases, removal and Bowl can change event eligibility. Compare both branches
  // with only the three distributions independent of those changes.
  Tok global=b.rows.get(0);for(String k:new String[]{"event_chance_monster","event_chance_shop","event_chance_treasure","chances0","chances1","chances2"})if(global.containsKey(k))map.global.v(k,global.val(k));
  for(Tok from:b.rows)if(from.bags!=null){int end=0;while(end<from.bags.length&&from.bags[end]<4)end+=3;for(Tok to:map.rows)if(to.type.equals("ROOM"))to.bags=Arrays.copyOf(from.bags,end);break;}
  LongView view=new LongView(map);
  if(mode.equals("GRID")&&b.rows.get(0).val("select_purpose")==3){
   for(Map.Entry<Integer,AbstractCard> entry:b.cards.entrySet()){
    AbstractCard c=entry.getValue();if(!c.getClass().getName().startsWith("com.megacrit.cardcrawl.cards.")||!c.canUpgrade()||c.timesUpgraded>30)continue;
    AbstractCard clone=c.makeStatEquivalentCopy();if(clone==c)continue;clone.upgrade();if(clone.timesUpgraded<=c.timesUpgraded)continue;
    Choices tmp=new Choices(b.e);tmp.card(clone,8,null);if(!tmp.rows.isEmpty())view.upgrades.put(entry.getKey(),tmp.rows.get(0));
   }
  }
  return view;
 }
 static Tok deckCard(Tok a){Tok t=copy(a);t.type="CARD";t.label=null;t.cr=0;
  for(String k:new String[]{"verb","sel_loc","purpose","targeted","lethal","price","group"})t.remove(k);
  return t.v("loc",8).v("eligible",0).v("count",1);
 }
 Board result(Tok a){
  Board b=new Board(mapState.e);Tok g=null,p=null,original=null;int src=0;
  for(Tok t:mapState.rows){Tok x=copy(t);b.rows.add(x);if(x.label!=null)b.moves.add(x);
   if(x.type.equals("GLOBAL"))g=x;if(x.type.equals("PLAYER"))p=x;
   if(x.type.equals("CARD")){src=Math.max(src,x.src);Tok candidate=deckCard(a);candidate.v("count",x.val("count"));if(x.equals(candidate))original=x;}
  }
  int verb=a.val("verb"),loc=a.val("sel_loc");if(verb==7)return b;
  if(verb==5&&a.val("o_kind")==11){if(p==null)return null;p.v("max_hp",p.val("max_hp")+2).v("hp",p.val("hp")+2);return b;}
  if(verb!=4||a.val("card_id")<=0)return null;
  Tok add=deckCard(a);
  if(loc==12){int purpose=a.val("purpose");if(original==null||(purpose!=3&&purpose!=4))return null;
   if(original.val("count")==1){for(Iterator<Tok> it=b.rows.iterator();it.hasNext();)if(it.next()==original){it.remove();break;}}else original.v("count",original.val("count")-1);
   if(purpose==4)return b;
   if(!upgrades.containsKey(a.src))return null;add=copy(upgrades.get(a.src));
  }else if(loc==10){int price=a.val("price");if(price<=0||g.val("gold")<price)return null;g.v("gold",g.val("gold")-price);}
  else if(loc!=9)return null;
  if(src>=96)return null;add.src=src+1;b.rows.add(b.rows.size()-b.moves.size(),add);Audit.merge(b);return b;
 }
 static int rival(Details d){Tok a=d.board.moves.get(d.best);int j=-1;for(int i=0;i<d.logits.length;i++){Tok t=d.board.moves.get(i);if(i==d.best||t.label.equals(a.label))continue;if(j<0||d.logits[i]>d.logits[j])j=i;}return j;}
 void compare(SearchProbe search,ModelCheck owner,Details d,int stamp){
  if(search.macroDisabled)return;long deadline=System.nanoTime()+1000000000L;BooleanSupplier stop=()->owner.epoch!=stamp||System.nanoTime()>=deadline;
  try{int j=rival(d);if(j<0)return;Tok a=d.board.moves.get(d.best),c=d.board.moves.get(j);Board l=result(a),r=result(c);if(l==null||r==null||stop.getAsBoolean())return;
   if(search.macro==null){if(free()<(110L<<20))return;try(ZipFile z=new ZipFile(search.archive)){search.macro=new Encoder(z,"w_p3c10");}}
   if(stop.getAsBoolean()||free()<(32L<<20))return;
   float x=search.macro.run(l.rows,stop)[0],y=search.macro.run(r.rows,stop)[0];if(Math.abs(x-y)<1e-5)return;
   display(owner,d,stop,"牌组预演："+(x>y?a:c).label+"  （对比："+(x>y?c:a).label+"）");
  }catch(java.util.concurrent.CancellationException ignored){}catch(Exception|OutOfMemoryError ex){search.macroDisabled=true;search.macro=null;owner.log(ex);}
 }
}
