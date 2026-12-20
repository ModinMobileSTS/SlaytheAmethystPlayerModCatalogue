package apocheck;
import com.evacipated.cardcrawl.modthespire.*;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import java.nio.file.*;import java.util.zip.*;import java.util.*;
import apocheck.Encoder.Tok;
import basemod.interfaces.*;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.*;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.actions.GameActionManager;
import static com.megacrit.cardcrawl.dungeons.AbstractDungeon.*;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import selfsts.protocol.ChoiceScreenUtils;
@SpireInitializer public class ModelCheck implements PostInitializeSubscriber,PostUpdateSubscriber,PostRenderSubscriber {
 public static void initialize(){basemod.BaseMod.subscribe(new ModelCheck());}
 Encoder enc;volatile boolean busy;volatile Details answer;volatile int epoch;long poll;String key="",active="",error="",logged="";
 public void receivePostInitialize(){try{for(ModInfo m:Loader.MODINFOS)if("apotheosisagent".equals(m.ID))try(ZipFile z=new ZipFile(Paths.get(m.jarURL.toURI()).resolveSibling("ApotheosisAgent.zip").toFile())){Encoder e=new Encoder(z);test(e);enc=e;}}catch(Exception|OutOfMemoryError ex){log(ex);}}
 void log(Throwable ex){if(!logged.equals(ex.toString())){logged=ex.toString();System.out.println("[Apo] "+ex+Arrays.toString(Arrays.copyOf(ex.getStackTrace(),4)));}}
 static void test(Encoder e){Board b=new Board(e);b.add("GLOBAL","scalars").v("turn",1).v("decision_kind",1);b.add("VALUE",null);b.add("PLAYER","scalars").v("hp",80).v("max_hp",80).v("energy",3).v("incoming",11).v("incoming_net",11).cr=1;
 Tok m=b.add("MONSTER","monsters").v("monster_id",e.id("monsters","JawWorm")).v("hp",42).v("max_hp",42).v("hp_block",42).v("intent",1).v("intent_dmg",11).v("intent_hits",1).v("intent_total",11);m.cr=2;
 for(String name:new String[]{"Strike_R","Defend_R","Bash"}){int id=e.id("cards",name);boolean bash=name.equals("Bash"),def=name.equals("Defend_R");int damage=bash?8:def?-1:6,block=def?5:-1,cost=bash?2:1;Tok c=b.add("CARD","card").v("card_id",id).v("loc",1).v("cost",cost).v("cost_for_turn",cost).v("count",1).v("base_damage",damage).v("damage",damage).v("base_block",block).v("block",block).v("magic",bash?2:-1).v("playable_now",1);c.src=b.moves.size()+1;b.play(c,e.content(c),name,def?null:m,damage);if(c.val(def?"effects2":"effects0")!=(def?block:damage)||bash&&c.val("effects3")!=2)throw new IllegalStateException(name);}
 b.add("RELIC","relics").v("relic_id",e.id("relics","Burning Blood"));b.add("POTION","potions").v("slot_exists",1);b.finish();System.out.println("[Apo] example only: "+new Details(b,"FIGHT").header);
 for(int kind:new int[]{10,6}){Choices q=new Choices(e);q.global=q.add("GLOBAL","scalars").v("decision_kind",kind);q.add("VALUE",null);if(kind==6){for(int i=1;i<=2;i++)q.option(1,"node"+i).v("o_map_symbol",i).v("path0",5);}else{Tok c=q.add("CARD","card");c.putAll(b.rows.get(4));c.v("loc",9);c.src=1;Tok a=new Tok("ACTION","card");a.putAll(c);a.v("verb",4).v("sel_loc",9);a.src=1;a.label="card";q.moves.add(a);q.skip(1,"skip");}q.seal();Details d=new Details(q,"sample");System.out.println("[Apo] test kind="+kind+" "+d.probs);}}
 String mode(){if(CardCrawlGame.mode!=CardCrawlGame.GameMode.GAMEPLAY||CardCrawlGame.dungeon==null||player==null||player.chosenClass!=AbstractPlayer.PlayerClass.IRONCLAD||getCurrMapNode()==null||getCurrRoom()==null||player.isDead||isFadingOut)return "";
 if(!isScreenUp&&getCurrRoom().phase==AbstractRoom.RoomPhase.COMBAT){return actionManager!=null&&actionManager.phase==GameActionManager.Phase.WAITING_ON_USER&&!actionManager.turnHasEnded&&actionManager.cardQueue.isEmpty()&&actionManager.actions.isEmpty()&&!player.endTurnQueued&&GameActionManager.turn>0?"FIGHT":"";}
 switch(ChoiceScreenUtils.getCurrentChoiceType()){case CARD_REWARD:case COMBAT_REWARD:case BOSS_REWARD:case REST:case EVENT:case GRID:case SHOP_SCREEN:case MAP:return ChoiceScreenUtils.getCurrentChoiceType().name();default:return "";}}
 void reset(){epoch++;answer=null;error="";key="";}
 public void receivePostUpdate(){try{String mode=mode();if(!active.equals(mode)){active=mode;reset();poll=0;}if(mode.isEmpty()||enc==null)return;long now=System.nanoTime();if(now<poll)return;poll=now+300000000L;
 Board b;if(mode.equals("FIGHT")){b=new Board(enc);b.capture();}else{Choices c=new Choices(enc);c.collect(mode);b=c;}
 if(b.moves.isEmpty()||b.rows.size()>180){reset();return;}StringBuilder sb=new StringBuilder(mode);for(Tok t:b.rows)sb.append(t.type).append(t.hashCode()).append(t.label).append(':').append(t.cr).append(':').append(t.src).append(';');String current=sb.toString();if(current.equals(key))return;reset();if(busy)return;key=current;int stamp=epoch;Thread work=new Thread(()->{try{Details a=new Details(b,mode);if(stamp==epoch)answer=a;}catch(Exception|OutOfMemoryError ex){log(ex);}finally{busy=false;}},"ApoLocal");work.setDaemon(true);busy=true;work.start();
 }catch(Exception ex){reset();log(ex);if(ex instanceof IllegalArgumentException)error=ex.getMessage();}}
 public void receivePostRender(SpriteBatch sb){if(active.isEmpty())return;try{Details a=answer;if(a!=null&&active.equals(a.mode))a.draw(sb);else if(enc==null||!error.isEmpty()||busy&&!key.isEmpty())FontHelper.renderFontCentered(sb,FontHelper.tipHeaderFont,"AI："+(enc==null?"模型未加载":error.isEmpty()?"计算中…":error),Settings.WIDTH*.5f,Settings.HEIGHT*.8f,Settings.GOLD_COLOR);}catch(Exception ex){log(ex);}}
}