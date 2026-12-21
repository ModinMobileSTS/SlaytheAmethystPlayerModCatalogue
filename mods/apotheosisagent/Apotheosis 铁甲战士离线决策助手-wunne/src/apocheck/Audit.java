package apocheck;
import java.util.*;
import com.megacrit.cardcrawl.cards.red.*;
import com.megacrit.cardcrawl.actions.unique.*;
import com.megacrit.cardcrawl.actions.common.ExhaustAction;
import com.megacrit.cardcrawl.actions.common.PutOnDeckAction;
import apocheck.Encoder.Tok;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.neow.NeowReward;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.ui.buttons.LargeDialogOptionButton;
import static com.megacrit.cardcrawl.dungeons.AbstractDungeon.*;
final class Audit {
 static void check(Encoder e){
  Tok probe=new Tok("GLOBAL","scalars").v("decision_kind",2).v("turn",1);
  float[] plain=e.embed(probe);setCardSource(e,probe,BurningPact.ID);
  if(probe.val("source_card")<=0||probe.val("source_card")!=probe.val("select_source_id")||Arrays.equals(plain,e.embed(probe))||!matches(ExhaustAction.class,BurningPact.class,false)||matches(ExhaustAction.class,TrueGrit.class,false)||matches(ExhaustAction.class,Warcry.class,true))throw new IllegalStateException("selection source audit");
  System.out.println("[Apo] select source mapping and embedding OK");
  Tok shop=new Tok("GLOBAL","scalars").v("decision_kind",14);Choices.deckContext(shop,e,27,"Automaton",-2,30,true,false,true,false,true);Tok ref=new Tok("GLOBAL","scalars").v("decision_kind",14).v("room_kind",4).v("deck_size",27).v("act_boss_id",13).v("card_blizz_randomizer",-2).v("blizzard_potion_mod",30).v("final_act",1).v("sapphire_key",1);if(!Arrays.equals(e.embed(shop),e.embed(ref)))throw new IllegalStateException("purge context");System.out.println("[Apo] shop context 8329 OK");Details.deckTest(e);for(int kind:new int[]{1,2,3,4,5,6,7,9,10,11,12,13,14,15}){Tok g=new Tok("GLOBAL","scalars").v("decision_kind",kind);int expected=kind==9||kind==10||kind==11||kind==15?1:2;if(e.branch(g)!=expected||e.branch(g.v("turn",1))!=0)throw new IllegalStateException("policy "+kind);}
  if(e.id("cards","Bash")!=7||e.id("cards","Strike_R")!=116||e.id("cards","Defend_R")!=33||e.id("monsters","JawWorm")!=36||e.id("moves","JawWorm#1")!=106||e.code("select_purpose","DUPLICATE")!=9||e.code("select_purpose","TRANSFORM")!=5)throw new IllegalStateException("id audit");
  Choices b=new Choices(e);for(int i=0;i<4;i++){Tok t=b.add("CARD","card").v("loc",12).v("card_id",116).v("count",1).v("upgrades",i==2?1:0).v("selected",i==3?1:0);t.src=i+1;if(i!=3){Tok a=new Tok("ACTION","card").v("verb",4);a.src=t.src;a.label="test";b.moves.add(a);}}b.seal();merge(b);if(b.moves.size()!=2||b.rows.size()!=5||b.rows.get(0).val("count")!=2)throw new IllegalStateException("grid audit");Choices wall=new Choices(e);int wallId=e.id("events","Living Wall");if(wallId==0)throw new IllegalStateException("Living Wall id");wall.global=wall.add("GLOBAL","scalars").v("decision_kind",7).v("event_id",wallId);wall.add("VALUE",null);String[] labels={"forget","change","grow"};for(int i=0;i<3;i++)wall.option(2,labels[i]).v("o_event",wallId).v("o_ev_label",i);wall.seal();Details d=new Details(wall,"EVENT");for(int i=0;i<3;i++)if(wall.moves.get(i).val("o_ev_label")!=i||!d.probs.containsKey(102+i))throw new IllegalStateException("event mapping");if(!d.header.contains(labels[d.best]))throw new IllegalStateException("display");System.out.println("[Apo] policy, IDs, grid grouping, Living Wall alignment OK");
 }
 static void merge(Board b){Map<Map<String,Integer>,Tok> seen=new HashMap<>();Map<Integer,Tok> twins=new HashMap<>();
  Iterator<Tok> it=b.rows.iterator();while(it.hasNext()){Tok t=it.next();if(!t.type.equals("CARD"))continue;int loc=t.val("loc");if(loc!=12&&loc!=8&&loc!=2&&loc!=3&&loc!=4)continue;
   Map<String,Integer> k=new HashMap<>(t);k.remove("count");Tok first=seen.putIfAbsent(k,t);if(first==null)continue;first.v("count",first.val("count")+t.val("count"));twins.put(t.src,first);it.remove();if(loc==12){b.cards.remove(t.src);}}
  if(!twins.isEmpty()){b.moves.removeIf(t->t.val("verb")==4&&twins.containsKey(t.src));b.rows.removeIf(t->t.label!=null&&t.val("verb")==4&&twins.containsKey(t.src));for(Tok a:b.moves)if(a.val("verb")==4)for(Tok t:b.rows)if(t.type.equals("CARD")&&t.src==a.src)a.v("count",t.val("count"));}
 }
 static void named(Encoder e,Tok t,LargeDialogOptionButton button){Object card=ModelCheck.field(button,"cardToPreview"),relic=ModelCheck.field(button,"relicToPreview");if(card instanceof AbstractCard){AbstractCard c=(AbstractCard)card;t.v("o_card",e.id("cards",c.cardID)).v("o_card_upgrades",c.timesUpgraded);}if(relic instanceof AbstractRelic)t.v("o_relic",e.id("relics",((AbstractRelic)relic).relicId));}
 static void gift(Tok t,NeowReward r,int code){int amount=code==11?100:code==17?250:code==10||code==18?ModelCheck.count(r,"hp_bonus",0):0;int cost=0;String drawback=r.drawback==null?"NONE":r.drawback.name();if(drawback.equals("TEN_PERCENT_HP_LOSS")||drawback.equals("PERCENT_DAMAGE")){java.util.regex.Matcher m=java.util.regex.Pattern.compile("[0-9]+").matcher(r.optionLabel==null?"":r.optionLabel);if(m.find())cost=Integer.parseInt(m.group());}t.v("o_neow_cost",cost).v("o_neow_amount",amount);}
 static boolean matches(Class<?> action,Class<?> card,boolean upgraded){
  if(action==ArmamentsAction.class)return card==Armaments.class&&!upgraded;
  if(action==DualWieldAction.class)return card==DualWield.class;
  if(action==ExhumeAction.class)return card==Exhume.class;
  if(action==DiscardPileToTopOfDeckAction.class)return card==Headbutt.class;
  if(action==PutOnDeckAction.class)return card==Warcry.class;
  return action==ExhaustAction.class&&(card==BurningPact.class||card==TrueGrit.class&&upgraded);
 }
 static void setCardSource(Encoder e,Tok g,String card){
  int id=e.id("cards",card),kind=e.code("select_source_kind","CARD");
  if(id>0&&kind>0)g.v("select_source_kind",kind).v("select_source_id",id).v("source_card",id);
 }
 static void combatSource(Choices b){
  if(actionManager==null||actionManager.currentAction==null||b.global.val("select_source_kind")!=0)return;
  List<AbstractCard> played=actionManager.cardsPlayedThisTurn;if(played.isEmpty())return;
  AbstractCard c=played.get(played.size()-1);
  if(c!=null&&matches(actionManager.currentAction.getClass(),c.getClass(),c.upgraded))setCardSource(b.e,b.global,c.cardID);
 }
 static void source(Choices b,String why){for(AbstractRelic r:player.relics)if((why.equals("DUPLICATE")&&r.relicId.equals("DollysMirror")||why.equals("BOTTLE")&&r.getClass().getSimpleName().startsWith("Bottled"))&&Boolean.FALSE.equals(ModelCheck.field(r,"cardSelected"))){int id=b.e.id("relics",r.relicId);b.global.v("select_source_kind",2).v("select_source_id",id).v("source_relic",id);return;}
 if(getCurrRoom() instanceof com.megacrit.cardcrawl.rooms.RestRoom)b.global.v("select_source_kind",5);else if(getCurrRoom() instanceof com.megacrit.cardcrawl.rooms.ShopRoom)b.global.v("select_source_kind",6);else if(getCurrRoom().event!=null&&b.global.val("turn")==0){Object event=getCurrRoom().event;b.global.v("select_source_kind",event instanceof com.megacrit.cardcrawl.neow.NeowEvent?7:4);try{b.global.v("event_id",b.e.id("events",(String)event.getClass().getField("ID").get(null)));}catch(Exception ignored){}}
 }
}