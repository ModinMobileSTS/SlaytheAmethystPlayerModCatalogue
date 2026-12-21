package apocheck;
import java.util.*;
import com.megacrit.cardcrawl.core.Settings;
import apocheck.Encoder.Tok;
import static com.megacrit.cardcrawl.dungeons.AbstractDungeon.*;
import static selfsts.protocol.ChoiceScreenUtils.*;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.map.MapRoomNode;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rewards.RewardItem;
import com.megacrit.cardcrawl.shop.*;
import com.megacrit.cardcrawl.neow.*;
import com.megacrit.cardcrawl.ui.buttons.LargeDialogOptionButton;
import com.megacrit.cardcrawl.rooms.*;
import java.util.regex.*;
class Choices extends Board {
 int source=0,opt=102;Tok global;final Map<Integer,MapRoomNode> nodes=new HashMap<>();
 Choices(Encoder e){super(e);}
 static void deckContext(Tok g,Encoder e,int size,String boss,int cardRate,int potionRate,boolean end,boolean green,boolean blue,boolean red,boolean shop){
  g.v("deck_size",size).v("act_boss_id",boss==null?0:e.id("encounters",boss)).v("card_blizz_randomizer",cardRate).v("blizzard_potion_mod",potionRate).v("final_act",end?1:0).v("emerald_key",end&&green?1:0).v("sapphire_key",end&&blue?1:0).v("ruby_key",end&&red?1:0);
  if(shop)g.v("room_kind",4);
 }
 void base(int kind){global=add("GLOBAL","scalars").v("decision_kind",kind).v("act",actNum).v("floor",floorNum).v("ascension",ascensionLevel).v("gold",player.gold).v("purge_cost",ShopScreen.actualPurgeCost);add("VALUE",null);
  if(kind==14||kind==12)deckContext(global,e,player.masterDeck.size(),bossKey,cardBlizzRandomizer,AbstractRoom.blizzardPotionMod,Settings.isFinalActAvailable,Settings.hasEmeraldKey,Settings.hasSapphireKey,Settings.hasRubyKey,getCurrRoom() instanceof ShopRoom);
 Tok p=add("PLAYER","scalars").v("hp",player.currentHealth).v("max_hp",player.maxHealth).v("energy_master",player.energy.energyMaster).v("character",e.code("player_class","IRONCLAD")).v("potion_slots",player.potionSlots).v("incoming",0).v("incoming_net",0).v("orb_slots",0);p.cr=1;
 for(AbstractRelic r:player.relics)add("RELIC","relics").v("relic_id",e.id("relics",r.relicId)).v("counter",r.counter).v("used_up",r.usedUp?1:0).v("grayscale",r.grayscale?1:0);potions(player,null);
 for(AbstractCard c:player.masterDeck.group)card(c,8,null);Audit.merge(this);source=0;for(Tok row:rows)if(row.type.equals("CARD"))row.src=++source;}
 void card(AbstractCard c,int loc,String label){int id=e.id("cards",c.cardID);if(id==0)return;if(source>=96)throw new IllegalArgumentException("选牌数量超出模型范围");
 Tok t=add("CARD","card").v("card_id",id).v("loc",loc).v("count",1).v("upgrades",c.timesUpgraded).v("cost",c.cost).v("cost_for_turn",c.cost).v("base_damage",c.baseDamage).v("base_block",c.baseBlock).v("magic",c.baseMagicNumber).v("misc",c.misc).v("exhaust",c.exhaust?1:0).v("ethereal",c.isEthereal?1:0).v("innate",c.isInnate?1:0).v("eligible",label!=null?1:0);t.src=++source;t.v("bottled",c.inBottleFlame||c.inBottleLightning||c.inBottleTornado?1:0);if(global!=null&&global.val("decision_kind")==14&&(loc==8||loc==12))t.v("pos",-1).v("damage",-1).v("block",-1);if(loc==8)originals.put(c,t);if(loc==10)t.v("price",c.price);e.content(t);
 if(label!=null){cards.put(t.src,c);Tok a=new Tok("ACTION","card");a.putAll(t);a.v("verb",4).v("sel_loc",loc).v("purpose",global.val("select_purpose")).v("targeted",0).v("lethal",0);a.src=t.src;a.label=label+c.name;moves.add(a);}}
 Tok option(int kind,String label){Tok t=add("OPTION","options").v("kind",kind).v("o_kind",kind).v("enabled",1);t.src=opt++;if(kind==4)t.cr=t.src-94;t.label=null;Tok a=new Tok("ACTION","card").v("verb",5).v("targeted",0).v("lethal",0);a.src=t.src;a.cr=t.cr;a.label=label;moves.add(a);return t;}
 void skip(int code,String label){global.v("skip_meaning",code);Tok a=new Tok("ACTION","card").v("verb",7).v("skip",code).v("targeted",0).v("lethal",0);a.label=label;moves.add(a);}
 void seal(){for(Tok a:moves)if(a.val("verb")==5)for(Tok t:rows)if(t.src==a.src&&t.type.equals("OPTION"))a.putAll(t);rows.addAll(moves);}
 boolean space(){for(com.megacrit.cardcrawl.potions.AbstractPotion p:player.potions)if(p instanceof com.megacrit.cardcrawl.potions.PotionSlot)return true;return false;}
 void collect(String mode){switch(mode){
 case "CARD_REWARD":base(10);for(AbstractCard c:cardRewardScreen.rewardGroup)card(c,9,"");if(isCardRewardSkipAvailable())skip(1,"跳过");if(isBowlAvailable())option(11,"歌唱碗").v("o_amount",2);break;
 case "BOSS_REWARD":base(11);for(AbstractRelic r:bossRelicScreen.relics)option(9,r.name).v("o_relic",e.id("relics",r.relicId));if(isCancelButtonAvailable())skip(1,"跳过");break;
 case "COMBAT_REWARD":base(9);for(RewardItem r:combatRewardScreen.rewards){if(r.isDone||r.ignoreReward)continue;int k=Arrays.asList("","CARD","GOLD","RELIC","POTION","STOLEN_GOLD","EMERALD_KEY","SAPPHIRE_KEY").indexOf(r.type.name());if(k<1||k==4&&!space())continue;String label=k==1?"查看卡牌":k==2||k==5?"金币 "+r.goldAmt:k==3?r.relic.name:k==4?r.potion.name:k==6?"绿钥匙":"蓝钥匙";Tok t=option(4,label).v("o_reward_type",k).v("o_gold",r.goldAmt).v("o_key_link",r.relicLink!=null?1:0);if(k==3)t.v("o_relic",e.id("relics",r.relic.relicId));if(k==4)t.v("o_potion",e.id("potions",r.potion.ID));}break;
 case "SHOP_SCREEN":base(12);for(AbstractCard c:getShopScreenCards())if(c.price<=player.gold)card(c,10,"买 ");for(StoreRelic r:getShopScreenRelics())if(r.price<=player.gold)option(5,"买 "+r.relic.name).v("o_relic",e.id("relics",r.relic.relicId)).v("o_price",r.price);if(space())for(StorePotion p:getShopScreenPotions())if(p.price<=player.gold)option(6,"买 "+p.potion.name).v("o_potion",e.id("potions",p.potion.ID)).v("o_price",p.price);if(shopScreen.purgeAvailable&&ShopScreen.actualPurgeCost<=player.gold)option(7,"删牌").v("o_price",ShopScreen.actualPurgeCost).v("o_purge_available",1);skip(3,"离开商店");break;
 case "REST":base(13);for(String s:getRestRoomChoices()){int k=Arrays.asList("","rest","smith","lift","toke","dig","recall").indexOf(s);if(k>0)option(8,new String[]{"","休息","升级","举重","删牌","挖掘","回忆"}[k]).v("o_campfire",k).v("o_amount",k==1?(int)(player.maxHealth*.3f)+(player.hasRelic("Regal Pillow")?15:0):0);}break;
 case "GRID":boolean upgrade=gridSelectScreen.forUpgrade,transform=gridSelectScreen.forTransform;if((!upgrade&&!transform&&!gridSelectScreen.forPurge)||!gridSelectScreen.selectedCards.isEmpty()||gridSelectScreen.isJustForConfirming)return;base(14);global.v("select_purpose",e.code("select_purpose",transform?"TRANSFORM":upgrade?"UPGRADE":"REMOVE")).v("select_min",1).v("select_max",1);for(AbstractCard c:getGridScreenCards())if(transform||!upgrade||c.canUpgrade())card(c,12,transform?"变化 ":upgrade?"升级 ":"删掉 ");break;
 case "MAP":base(6);for(MapRoomNode n:getMapScreenNodeChoices()){int k=symbol(n);Tok t=option(1,"左起第"+(n.x+1)+"列 · "+new String[]{"未知","怪物","精英","篝火","商店","宝箱","事件","首领"}[k]).v("o_map_symbol",k).v("o_map_x",n.x+1).v("o_map_y",n.y+1).v("o_burning",n.hasEmeraldKey?1:0).v("needs_wing",firstRoomChosen&&!getCurrMapNode().isConnectedTo(n)?1:0);nodes.put(t.src,n);}Route.attach(this);break;
 case "EVENT":event();break;default:return;}
 seal();}
 int symbol(MapRoomNode n){AbstractRoom r=n.getRoom();return r instanceof MonsterRoomBoss?7:r instanceof MonsterRoomElite?2:r instanceof RestRoom?3:r instanceof ShopRoom?4:r instanceof TreasureRoom?5:r instanceof EventRoom?6:r instanceof MonsterRoom?1:0;}
 final Map<MapRoomNode,int[]> cache=new IdentityHashMap<>();
 int[] path(MapRoomNode n){if(cache.containsKey(n))return cache.get(n);int[] v=new int[25];int k=symbol(n);boolean first=true;
 if(n.y+1<map.size())for(MapRoomNode child:map.get(n.y+1))if(n.isConnectedTo(child)){int[] next=path(child);for(int j=1;j<=14;j++)v[j]=first?next[j]:j%2==1?Math.min(v[j],next[j]):Math.max(v[j],next[j]);for(int j=18;j<=21;j++)if(first||v[j]==0||next[j]>0&&next[j]<v[j])v[j]=next[j];v[15]=Math.max(v[15],next[15]);v[16]=Math.max(v[16],next[16]);first=false;}
 v[0]=map.size()-n.y;int which=k==6?5:k==5?0:k;if(which>=1&&which<=5){v[which*2-1]++;v[which*2]++;}if(k==3){Arrays.fill(v,11,16,0);}else if(k==1||k==2){v[9+2*k]++;v[10+2*k]++;}if(first&&k!=3)v[15]=1;if(n.hasEmeraldKey)v[16]=1;for(int j=18;j<=21;j++){if(k==new int[]{4,3,2,6}[j-18])v[j]=1;else if(v[j]>0)v[j]++;}cache.put(n,v);return v;}
 void event(){Object ev=getCurrRoom().event;if(ev==null)return;List<LargeDialogOptionButton> all=getEventButtons(),buttons=getActiveEventButtons();if(buttons.size()<2)return;boolean neow=ev instanceof NeowEvent;int id=0;List<?> gifts=null;
 try{if(neow){java.lang.reflect.Field field=NeowEvent.class.getDeclaredField("rewards");field.setAccessible(true);gifts=(List<?>)field.get(ev);}else id=e.id("events",(String)ev.getClass().getField("ID").get(null));}catch(Exception ignored){}
 if(!neow&&id==0){String simple=ev.getClass().getSimpleName();for(String key:e.ids.keySet())if(key.startsWith("events:")&&key.substring(7).replaceAll("[^a-zA-Z]","").equalsIgnoreCase(simple))id=e.ids.get(key);if(id==0)return;}
 base(neow?5:7);global.v("event_id",id);for(LargeDialogOptionButton button:buttons){int i=all.indexOf(button);String text=button.msg.replaceAll("#[a-zA-Z]","").replace(" NL "," ");String label="第"+(i+1)+"项 "+text.substring(0,Math.min(12,text.length()));if(neow){if(gifts==null||i<0||i>=gifts.size())continue;NeowReward r=(NeowReward)gifts.get(i);int code=Arrays.asList("","RANDOM_COLORLESS_2","THREE_CARDS","ONE_RANDOM_RARE_CARD","REMOVE_CARD","UPGRADE_CARD","RANDOM_COLORLESS","TRANSFORM_CARD","THREE_SMALL_POTIONS","RANDOM_COMMON_RELIC","TEN_PERCENT_HP_BONUS","HUNDRED_GOLD","THREE_ENEMY_KILL","REMOVE_TWO","TRANSFORM_TWO_CARDS","ONE_RARE_RELIC","THREE_RARE_CARDS","TWO_FIFTY_GOLD","TWENTY_PERCENT_HP_BONUS","BOSS_RELIC").indexOf(r.type.name());if(code>0)Audit.gift(option(3,label).v("o_neow",code).v("o_neow_drawback",r.drawback==null?1:r.drawback.ordinal()+1),r,code);}
 else{int index=-1;if(ev instanceof com.megacrit.cardcrawl.events.exordium.LivingWall){if(i<0||i>2||all.size()!=3)return;index=i;}else try{String[] choices=(String[])ev.getClass().getField("OPTIONS").get(null);int longest=0;for(int j=0;j<choices.length;j++)if(choices[j].length()>longest&&button.msg.startsWith(choices[j])){longest=choices[j].length();index=j;}}catch(Exception ignored){}if(index<0)index=i;if(index<0)continue;Tok t=option(2,label).v("o_event",id).v("o_ev_label",index);Audit.named(e,t,button);Matcher match=Pattern.compile("-?[0-9]{1,5}").matcher(text);for(int j=1;j<=3&&match.find();j++)t.v("o_ev_p"+j,Integer.parseInt(match.group()));}}
 }
}
