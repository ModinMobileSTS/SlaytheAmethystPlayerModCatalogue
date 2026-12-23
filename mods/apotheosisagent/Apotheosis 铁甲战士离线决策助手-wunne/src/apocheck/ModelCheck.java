package apocheck;
import com.evacipated.cardcrawl.modthespire.*;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import java.nio.file.*;import java.util.zip.*;import java.util.*;
import apocheck.Encoder.Tok;
import basemod.interfaces.*;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.megacrit.cardcrawl.core.*;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.actions.GameActionManager;
import static com.megacrit.cardcrawl.dungeons.AbstractDungeon.*;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.rooms.*;
import com.megacrit.cardcrawl.cards.*;
import com.megacrit.cardcrawl.potions.*;
import com.megacrit.cardcrawl.rewards.RewardItem;
import selfsts.protocol.ChoiceScreenUtils;
@SpireInitializer public class ModelCheck implements PostInitializeSubscriber,PostUpdateSubscriber,PostRenderSubscriber {
 public static void initialize(){basemod.BaseMod.subscribe(new ModelCheck());}
 boolean recommendationsShown=true;
 final RewardReview rewardReview=new RewardReview();
 final SearchProbe search=new SearchProbe(); Encoder enc;volatile boolean busy,reviewing;volatile Details answer;volatile int epoch;long poll;String key="",active="",error="",logged="";
 public void receivePostInitialize(){try{for(ModInfo m:Loader.MODINFOS)if("apotheosisagent".equals(m.ID))try(ZipFile z=new ZipFile(Paths.get(m.jarURL.toURI()).resolveSibling("ApotheosisAgent.zip").toFile())){Encoder e=new Encoder(z);CombatIntent.check(e);EventOptions.check(e);Audit.check(e);test(e);enc=e;search.archive=new java.io.File(z.getName());search.disabled=true;SearchProbe.check(e);search.disabled=false;Route.check(e);OutlookTest.check(e);Details.verifyDisplay();RewardReviewCheck.check(e);System.out.println("[Apo] model ready; initialization and regressions complete");}}catch(Exception|OutOfMemoryError ex){log(ex);}}
 void log(Throwable ex){if(!logged.equals(ex.toString())){logged=ex.toString();System.out.println("[Apo] "+ex+Arrays.toString(Arrays.copyOf(ex.getStackTrace(),4)));}}
 static void test(Encoder e){for(int kind:new int[]{2,3,9,15}){Choices q=new Choices(e);q.global=q.add("GLOBAL","scalars").v("decision_kind",kind).v("select_picked",1);q.add("VALUE",null);if(kind==2)q.global.v("turn",1);if(kind==15)q.option(10,"open").v("o_chest",1);else if(kind==9){Tok p=q.add("POTION","potions").v("slot_exists",1).v("potion_id",1);p.src=97;Tok a=new Tok("ACTION","card").v("verb",3).v("potion_id",1);a.src=97;a.label="discard";q.moves.add(a);}else for(String name:new String[]{"Strike_R","Defend_R","Bash"}){int id=e.id("cards",name);boolean bash=name.equals("Bash"),def=name.equals("Defend_R");int damage=bash?8:def?-1:6,block=def?5:-1,cost=bash?2:1;Tok c=q.add("CARD","card").v("card_id",id).v("loc",kind==2?1:12).v("cost",cost).v("cost_for_turn",cost).v("count",1).v("base_damage",damage).v("damage",damage).v("base_block",block).v("block",block).v("magic",bash?2:-1).v("eligible",1);c.src=q.moves.size()+1;e.content(c);if(c.val(def?"effects2":"effects0")!=(def?block:damage)||bash&&c.val("effects3")!=2)throw new IllegalStateException(name);Tok a=new Tok("ACTION","card");a.putAll(c);a.src=c.src;a.label=name;a.v("verb",4).v("purpose",kind==2?2:9).v("sel_loc",c.val("loc"));q.moves.add(a);}q.skip(1,"skip");q.seal();Details d=new Details(q,"sample");double sum=0;for(double v:d.probs.values())sum+=v;if(!Double.isFinite(sum)||Math.abs(sum-1)>.0001)throw new IllegalStateException("scores");System.out.println("[Apo] sample kind="+kind+" choices="+d.probs.size()+" sum="+sum);}}
 static Object field(Object o,String name){if(o!=null)for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{java.lang.reflect.Field f=c.getDeclaredField(name);f.setAccessible(true);return f.get(o);}catch(Exception ignored){}return null;}
 static int count(Object o,String name,int fallback){Object v=field(o,name);return v instanceof Integer?(Integer)v:fallback;}
 static boolean flag(Object o,String name){return Boolean.TRUE.equals(field(o,name));}
 static String purpose(boolean hand){Object action=actionManager==null?null:actionManager.currentAction;String n=action==null?"":action.getClass().getSimpleName();if(!hand){if(gridSelectScreen.forTransform)return "TRANSFORM";if(gridSelectScreen.forUpgrade)return "UPGRADE";if(gridSelectScreen.forPurge)return "REMOVE";for(com.megacrit.cardcrawl.relics.AbstractRelic r:player.relics)if(r.getClass().getSimpleName().startsWith("Bottled")&&!flag(r,"cardSelected")&&field(r,"cardSelected")!=null)return "BOTTLE";if(Boolean.FALSE.equals(field(player.getRelic("DollysMirror"),"cardSelected")))return "DUPLICATE";}
 if(n.matches(".*(Exhume|ReturnFromExhaust|ExhaustPileToHand|DiscardPileToHand|DiscardPileToHandAction|DrawPileToHand|SecretTechnique|SecretWeapon|SeekAction|Fetch|Hologram|Tutor|FromDeckToHand).*"))return "TO_HAND";
 if(n.matches(".*(Headbutt|TopOfDeck|PutOnDeck|Warcry|Setup|ForethoughtTop).*"))return "TO_DRAW_TOP";
 if(n.matches(".*(Exhaust|BurningPact|TrueGrit|FiendFire|Purity|Recycle|SeekExhaust).*"))return "EXHAUST";
 if(n.contains("DiscardToHand"))return "TO_HAND";
 if(n.contains("Forethought"))return "TO_DRAW_BOTTOM";
 if(n.matches(".*(Duplicate|DualWield|Nightmare|CopyCard).*"))return "DUPLICATE";
 if(n.contains("Armaments")||n.contains("Upgrade"))return "UPGRADE";
 if(n.contains("Retain"))return "RETAIN";if(n.contains("Scry"))return "SCRY";
 if(n.contains("Discard")||n.contains("Gamble")||n.contains("Prepared"))return "DISCARD";
 if(!hand){Object group=field(gridSelectScreen,"targetGroup");if(group instanceof CardGroup){CardGroup g=(CardGroup)group;if(!g.isEmpty()&&g.group.stream().allMatch(c->player.drawPile.group.contains(c)||player.discardPile.group.contains(c)||player.exhaustPile.group.contains(c)))return "TO_HAND";}}
 return "CHOOSE";}
 static String verb(String k){switch(k){case "EXHAUST":return "消耗 ";case "DISCARD":return "弃掉 ";case "TRANSFORM":return "变化 ";case "UPGRADE":return "升级 ";case "REMOVE":return "移除 ";case "BOTTLE":return "瓶装 ";case "DUPLICATE":return "复制 ";case "TO_HAND":return "拿回 ";case "TO_DRAW_TOP":return "放回牌顶 ";case "TO_DRAW_BOTTOM":return "放回牌底 ";case "RETAIN":return "保留 ";default:return "选择 ";}}
 static class Extra extends Choices {
  Extra(Encoder e){super(e);}
  void select(boolean hand){Object screen=hand?handCardSelectScreen:gridSelectScreen;if(!hand&&(gridSelectScreen.isJustForConfirming||flag(screen,"confirmScreenUp")))return;
   List<AbstractCard> picked=hand?handCardSelectScreen.selectedCards.group:gridSelectScreen.selectedCards;
   List<AbstractCard> choices=hand?player.hand.group:ChoiceScreenUtils.getGridScreenCards();if(choices==null)return;
   int max=count(screen,hand?"numCardsToSelect":"numCards",1);boolean any=flag(screen,"anyNumber"),zero=flag(screen,"canPickZero");if(any||max<=0)max=choices.size()+picked.size();max=Math.min(96,max);
   String why=purpose(hand);int code=e.code("select_purpose",why);boolean combat=getCurrRoom().phase==AbstractRoom.RoomPhase.COMBAT;
   if(combat){super.capture(true);global=rows.get(0);global.v("decision_kind",hand?2:3);for(Tok t:rows)if(t.type.equals("CARD"))source=Math.max(source,t.src);}
   else base(hand?2:14);
   global.v("select_purpose",code).v("select_picked",picked.size()).v("select_max",max).v("select_min",zero?0:any?1:max).v("select_any_number",any?1:0).v("select_can_pick_zero",zero?1:0).v("select_can_cancel",!hand&&flag(screen,"canCancel")?1:0);
   Audit.source(this,why);if(combat)Audit.combatSource(this);
   for(AbstractCard c:picked){Tok original=originals.get(c);if(hand&&original!=null){original.v("selected",1).v("loc",7);continue;}int prev=rows.size();card(c,hand?7:12,null);if(rows.size()>prev)rows.get(prev).v("selected",1).v("group",hand?0:original==null?14:original.val("loc"));}
   int slot=0;if(picked.size()<max)for(AbstractCard c:choices){slot++;if(picked.contains(c)||!hand&&why.equals("UPGRADE")&&!c.canUpgrade())continue;
    if(hand&&combat){if(why.equals("UPGRADE")&&!c.canUpgrade())continue;Tok t=originals.get(c);if(t!=null&&t.val("loc")==1){t.v("eligible",1);Tok a=new Tok("ACTION","card");a.putAll(t);a.src=t.src;a.v("verb",4).v("purpose",code).v("sel_loc",1).v("targeted",0).v("lethal",0);a.label=verb(why)+"第"+slot+"张 "+c.name;cards.put(a.src,c);moves.add(a);}}
    else {int before=moves.size();card(c,hand?1:12,verb(why));if(!hand&&moves.size()>before){Tok origin=originals.get(c);int group=!combat&&global.val("select_source_kind")==6&&code==4?8:origin==null?14:origin.val("loc");rows.get(rows.size()-1).v("group",group);moves.get(before).v("group",group);}}}
   if(ChoiceScreenUtils.isConfirmButtonAvailable()&&(picked.size()>0||zero||any)){Tok a=new Tok("ACTION","card").v("verb",6).v("purpose",code).v("targeted",0).v("lethal",0);a.label="确认选择";moves.add(a);}seal();
  }
  void discard(){int i=97;for(AbstractPotion p:player.potions){int src=i++,id=e.id("potions",p.ID);if(id==0||p instanceof PotionSlot||!p.canDiscard())continue;Tok a=new Tok("ACTION","card").v("verb",3).v("targeted",0).v("lethal",0).v("potion_id",id).v("potency",p.getPotency());a.src=src;a.label="丢弃第"+(src-96)+"瓶 "+p.name;moves.add(a);}}
  void roomContext(){if(global==null||global.val("turn")>0||floorNum<=0||getCurrRoom().event instanceof com.megacrit.cardcrawl.neow.NeowEvent)return;
   int room=symbol(getCurrMapNode());if(getCurrRoom() instanceof TreasureRoomBoss||global.val("decision_kind")==11||global.val("decision_kind")==15)room=5;
   if(room>0)global.v("room_kind",room);
  }
  void extend(String mode){if(mode.equals("GRID")||mode.equals("HAND_SELECT")){select(mode.equals("HAND_SELECT"));if(global!=null&&global.val("decision_kind")==14)roomContext();return;}
   if(mode.equals("CHEST")){Object box=field(getCurrRoom(),"chest");if(box==null||flag(box,"isOpen"))return;String name=box.getClass().getSimpleName();int k=Arrays.asList("","SmallChest","MediumChest","LargeChest","BossChest").indexOf(name);if(k<1)return;base(15);option(10,"打开宝箱").v("o_chest",k);if(ChoiceScreenUtils.isConfirmButtonAvailable())skip(2,"继续前进");seal();}
   else if(mode.equals("CARD_REWARD")&&getCurrRoom().phase==AbstractRoom.RoomPhase.COMBAT){super.capture(true);global=rows.get(0);global.v("decision_kind",4).v("select_purpose",e.code("select_purpose","CHOOSE"));for(Tok t:rows)if(t.type.equals("CARD"))source=Math.max(source,t.src);for(AbstractCard c:cardRewardScreen.rewardGroup)card(c,11,"选择 ");if(ChoiceScreenUtils.isCardRewardSkipAvailable())skip(1,"跳过");seal();return;}
   else collect(mode);if(global==null)return;
   roomContext();
   if(mode.equals("CARD_REWARD")||mode.equals("MAP")||mode.equals("EVENT")||mode.equals("REST")||mode.equals("CHEST")||mode.equals("COMBAT_REWARD")||mode.equals("BOSS_REWARD")){
    Choices.deckContext(global,e,player.masterDeck.size(),bossKey,cardBlizzRandomizer,AbstractRoom.blizzardPotionMod,Settings.isFinalActAvailable,Settings.hasEmeraldKey,Settings.hasSapphireKey,Settings.hasRubyKey,getCurrRoom() instanceof com.megacrit.cardcrawl.rooms.ShopRoom);
   }
   if(mode.equals("CARD_REWARD")){
    int purpose=e.code("select_purpose","CHOOSE");global.v("select_min",1).v("select_max",1).v("select_can_cancel",ChoiceScreenUtils.isCardRewardSkipAvailable()?1:0).v("select_purpose",purpose);
    for(Tok a:moves)if(a.val("verb")==4)a.v("purpose",purpose);
   }
   if(mode.equals("COMBAT_REWARD")||mode.equals("SHOP_SCREEN")){rows.removeAll(moves);boolean full=!space(),offer=false;
    if(mode.equals("COMBAT_REWARD")){if(full)for(RewardItem r:combatRewardScreen.rewards)if(!r.isDone&&!r.ignoreReward&&r.potion!=null){offer=true;Tok t=add("OPTION","options").v("kind",4).v("o_kind",4).v("o_reward_type",4).v("o_potion",e.id("potions",r.potion.ID)).v("enabled",0);t.src=opt++;}if(ChoiceScreenUtils.isConfirmButtonAvailable()&&!combatRewardScreen.rewards.isEmpty())skip(2,"离开战利品");}
    else if(full)for(com.megacrit.cardcrawl.shop.StorePotion p:ChoiceScreenUtils.getShopScreenPotions())if(p.price<=player.gold){offer=true;Tok t=add("OPTION","options").v("kind",6).v("o_kind",6).v("o_price",p.price).v("o_potion",e.id("potions",p.potion.ID)).v("enabled",0);t.src=opt++;}
    if(offer)discard();seal();}
   if(global.val("decision_kind")==9||global.val("decision_kind")==10){Object ev=getCurrRoom().event;if(ev!=null&&!(ev instanceof com.megacrit.cardcrawl.neow.NeowEvent))try{String id=(String)ev.getClass().getField("ID").get(null);int event=e.id("events",id);if(event>0)global.v("event_id",event);}catch(ReflectiveOperationException ignored){}}
  }
 }
 String mode(){if(CardCrawlGame.mode!=CardCrawlGame.GameMode.GAMEPLAY||CardCrawlGame.dungeon==null||player==null||player.chosenClass!=AbstractPlayer.PlayerClass.IRONCLAD||getCurrMapNode()==null||getCurrRoom()==null||player.isDead||isFadingOut)return "";
 if(!isScreenUp&&getCurrRoom().phase==AbstractRoom.RoomPhase.COMBAT){return actionManager!=null&&actionManager.phase==GameActionManager.Phase.WAITING_ON_USER&&!actionManager.turnHasEnded&&actionManager.cardQueue.isEmpty()&&actionManager.actions.isEmpty()&&!player.endTurnQueued&&GameActionManager.turn>0?"FIGHT":"";}
 switch(ChoiceScreenUtils.getCurrentChoiceType()){case HAND_SELECT:case CHEST:case CARD_REWARD:case COMBAT_REWARD:case BOSS_REWARD:case REST:case EVENT:case GRID:case SHOP_SCREEN:case MAP:return ChoiceScreenUtils.getCurrentChoiceType().name();default:return "";}}
 synchronized void publish(int stamp,Details result){if(stamp==epoch)answer=result;}
 synchronized void reset(){epoch++;answer=null;error="";key="";}
 Object selectionOwner;
 AbstractCard pendingChoice(){boolean hand=active.equals("HAND_SELECT");if(!hand&&!active.equals("GRID"))return null;
  Object screen=hand?handCardSelectScreen:gridSelectScreen;if(screen==null||flag(screen,"anyNumber")||count(screen,hand?"numCardsToSelect":"numCards",1)!=1)return null;
  List<AbstractCard> selected=hand?handCardSelectScreen.selectedCards.group:gridSelectScreen.selectedCards;
  return selected.size()==1?selected.get(0):null;
 }
 void drawChoice(SpriteBatch sb,AbstractCard chosen,Details d){
  float x=Settings.WIDTH*.5f,y=Settings.HEIGHT*.88f;
  boolean prior=d!=null&&d.mode.equals("GRID")&&d.board.moves.get(d.best).val("verb")==4&&d.board.rows.get(0).val("select_picked")==0&&d.board.cards.containsValue(chosen);
  String line=prior?d.title().replace("AI 建议：","原建议："):"如需重选，可取消当前选择";
  FontHelper.renderFontCentered(sb,FontHelper.tipHeaderFont,line,x,y,prior?Settings.GOLD_COLOR:Settings.CREAM_COLOR,.9f);
  FontHelper.renderFontCentered(sb,FontHelper.tipHeaderFont,"当前选中："+chosen.name,x,y-36*Settings.scale,Settings.CREAM_COLOR,.86f);
 }
 public void receivePostUpdate(){try{
 if(CardCrawlGame.mode==CardCrawlGame.GameMode.GAMEPLAY&&CardCrawlGame.dungeon!=null&&player!=null&&Gdx.input!=null&&Gdx.input.isKeyJustPressed(Input.Keys.P))recommendationsShown=!recommendationsShown;
 String mode=mode();Object owner=mode.equals("HAND_SELECT")&&actionManager!=null?actionManager.currentAction:mode.equals("GRID")?field(gridSelectScreen,"targetGroup"):null;if(!active.equals(mode)||selectionOwner!=owner){selectionOwner=owner;active=mode;reset();poll=0;}if(mode.isEmpty()||enc==null||pendingChoice()!=null)return;long now=System.nanoTime();if(now<poll)return;poll=now+300000000L;
 Board b;if(mode.equals("FIGHT")){b=new Board(enc);b.capture();}else{Extra c=new Extra(enc);c.extend(mode);b=c;}
 Audit.merge(b);try{enc.outlook.attach(b);}catch(RuntimeException ex){log(ex);}if(b.moves.isEmpty()||b.rows.size()>180){reset();return;}final Map<Integer,Choices> rewardOffers=rewardReview.capture(b,mode);StringBuilder sb=new StringBuilder(mode).append(b.simple);for(Tok t:b.rows)sb.append(t.type).append(t.toString()).append(t.label).append(':').append(t.cr).append(':').append(t.src).append(';');for(Tok t:b.rows)if(t.bags!=null)sb.append(Arrays.toString(t.bags));for(AbstractCard c:b.cards.values())sb.append(System.identityHashCode(c)).append(';');for(Object p:b.bottles.values())sb.append('p').append(System.identityHashCode(p));for(Object m:b.enemies.values())sb.append('m').append(System.identityHashCode(m));sb.append(RewardReview.key(rewardOffers));String current=sb.toString();if(current.equals(key))return;reset();if(busy)return;key=current;LongView snapshot=null;if(mode.equals("GRID")||mode.equals("SHOP_SCREEN")||mode.equals("CARD_REWARD"))try{snapshot=LongView.capture(b,mode);}catch(Exception ex){log(ex);}final LongView view=snapshot;int stamp=epoch;Thread work=new Thread(()->{try{Details a=new Details(b,mode.equals("HAND_SELECT")?"GRID":mode);if(!rewardOffers.isEmpty())RewardReview.review(a,rewardOffers);boolean purge=mode.equals("GRID")&&PurgeReview.shop(b)&&PurgeReview.rival(a)>=0;a.checking=purge;publish(stamp,a);if(purge){if(!reviewing&&epoch==stamp){Thread worker=new Thread(()->{try{PurgeReview.compare(search,this,a,stamp);}finally{reviewing=false;}},"ApoPurge");worker.setDaemon(true);worker.setPriority(Thread.MIN_PRIORITY);reviewing=true;try{worker.start();}catch(RuntimeException|OutOfMemoryError ex){reviewing=false;a.checking=false;throw ex;}}else a.checking=false;}else if((b.simple||view!=null)&&!reviewing&&epoch==stamp){Thread review=new Thread(()->{try{if(view!=null)view.compare(search,this,a,stamp);else search.compare(this,a,stamp);}finally{reviewing=false;}},"ApoPreview");review.setDaemon(true);review.setPriority(Thread.MIN_PRIORITY);reviewing=true;review.start();}}catch(Exception|OutOfMemoryError ex){if(epoch==stamp){key="";log(ex);}}finally{busy=false;}},"ApoLocal");work.setDaemon(true);busy=true;work.start();
 }catch(Exception ex){reset();log(ex);if(ex instanceof IllegalArgumentException)error=ex.getMessage();}}
 public void receivePostRender(SpriteBatch sb){if(!recommendationsShown||active.isEmpty())return;try{Details a=answer;AbstractCard chosen=pendingChoice();if(chosen!=null){drawChoice(sb,chosen,a);return;}if(a!=null&&(active.equals(a.mode)||active.equals("HAND_SELECT")&&a.mode.equals("GRID"))){a.draw(sb);if(active.equals("SHOP_SCREEN")||active.equals("COMBAT_REWARD")||active.equals("BOSS_REWARD")||active.equals("CHEST")){List<Tok> list=new ArrayList<>(a.board.moves);list.sort((x,y)->Double.compare(a.probs.get(y.src),a.probs.get(x.src)));StringBuilder line=new StringBuilder();for(Tok item:list){if(item.src==0||item==a.board.moves.get(a.displayed()))continue;String label=item.label+" "+Details.pct(a.probs.get(item.src));if(line.length()+label.length()>46)break;line.append(label).append("   ");}FontHelper.renderFontCentered(sb,FontHelper.tipHeaderFont,line.toString(),Settings.WIDTH*.5f,Settings.HEIGHT*.865f-65*Settings.scale,Settings.CREAM_COLOR,.82f);}}else if(enc==null||!error.isEmpty()||busy&&!key.isEmpty())FontHelper.renderFontCentered(sb,FontHelper.tipHeaderFont,"AI："+(enc==null?"模型未加载":error.isEmpty()?"计算中…":error),Settings.WIDTH*.5f,Settings.HEIGHT*.8f,Settings.GOLD_COLOR);}catch(Exception ex){log(ex);}}
}