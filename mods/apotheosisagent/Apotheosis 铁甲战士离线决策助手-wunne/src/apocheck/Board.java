package apocheck;
import apocheck.Encoder.Tok;
import java.util.*;
import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.cards.*;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;
class Board {
 final Map<Integer,AbstractCard> cards=new LinkedHashMap<>();final Map<Integer,AbstractMonster> enemies=new HashMap<>();final Map<Integer,com.megacrit.cardcrawl.potions.AbstractPotion> bottles=new HashMap<>();
 void potions(AbstractPlayer p,Tok[] targets){int i=97;for(com.megacrit.cardcrawl.potions.AbstractPotion pot:p.potions){int id=e.id("potions",pot.ID);boolean can=targets!=null&&id>0&&pot.canUse();Tok t=add("POTION","potions").v("slot_exists",1).v("potion_id",id).v("can_use_now",can?1:0).v("target_required",pot.targetRequired?1:0).v("potency",id==0?0:pot.getPotency()).v("can_discard",id==0?0:1);t.src=i++;if(!can)continue;bottles.put(t.src,pot);for(int j=0;j<(pot.targetRequired?targets.length:1);j++){if(pot.targetRequired&&targets[j]==null)continue;Tok a=new Tok("ACTION","card").v("verb",2).v("potion_id",id).v("potency",pot.getPotency()).v("targeted",pot.targetRequired?1:0).v("lethal",0);a.src=t.src;a.label="使用 "+pot.name;if(pot.targetRequired){a.cr=j+2;a.label+=" → "+enemies.get(a.cr).name;}moves.add(a);}}}
 final Encoder e;final List<Tok> rows=new ArrayList<>(),moves=new ArrayList<>();
 Board(Encoder enc){e=enc;}
 Tok add(String type,String col){Tok t=new Tok(type,col);rows.add(t);return t;}
 void power(AbstractCreature owner,int target){for(AbstractPower p:owner.powers){int id=e.id("powers",p.ID);if(id==0)continue;Tok t=add("POWER","powers").v("power_id",id).v("amount",p.amount).v("amount_neg",-p.amount).v("owner",target).v("side",target==0?0:1).v("amount2_neg",0).v("just_applied",ModelCheck.flag(p,"justApplied")?1:0).v("power_type",p.type==null?0:e.code("power_type",p.type.name()));t.cr=1+target;}}
 void play(Tok c,int hits,String name,Tok target,int damage){Tok a=new Tok("ACTION","card");a.putAll(c);a.src=c.src;a.label=name;a.v("verb",1).v("targeted",target==null?0:1).v("lethal",0);if(target!=null){int left=Math.max(0,target.val("hp_block")-hits*Math.max(0,damage));a.v("target_left",left).v("lethal",left==0?1:0).v("hover_dmg",damage);a.cr=target.cr;}moves.add(a);}
 void finish(){Tok end=new Tok("ACTION","card").v("verb",0).v("targeted",0).v("lethal",0);end.label="结束回合";moves.add(end);rows.addAll(moves);}
 String advise(){float[] y=e.score(rows);int best=0;for(int i=1;i<y.length;i++)if(y[i]>y[best])best=i;return moves.get(best).label;}
 final IdentityHashMap<AbstractCard,Tok> originals=new IdentityHashMap<>();
 static int preview(AbstractCard c,AbstractMonster m){
  if(c.type!=AbstractCard.CardType.ATTACK)return c.damage;
  int prev=c.damage,base=c.baseDamage,block=c.block,magic=c.magicNumber;boolean modified=c.isDamageModified,modBlock=c.isBlockModified,modMagic=c.isMagicNumberModified;int[] multi=c.multiDamage;
  try{c.calculateCardDamage(m);return c.damage;}catch(RuntimeException ex){return prev;}finally{c.damage=prev;c.baseDamage=base;c.block=block;c.magicNumber=magic;c.isDamageModified=modified;c.isBlockModified=modBlock;c.isMagicNumberModified=modMagic;c.multiDamage=multi;}
 }
 boolean simple;
 void capture(){capture(false);AbstractPlayer p=AbstractDungeon.player;
  for(AbstractPower pow:p.powers)if(!(pow instanceof com.megacrit.cardcrawl.powers.StrengthPower)||pow.amount<0||e.id("powers",pow.ID)==0)return;
  if(com.megacrit.cardcrawl.core.Settings.isDebug||!bottles.isEmpty()||enemies.isEmpty()||rows.size()>38)return;
  for(AbstractMonster m:enemies.values()){
   if(!m.getClass().getName().startsWith("com.megacrit.cardcrawl.monsters."))return;
   for(AbstractPower pow:m.powers)if(!(pow instanceof com.megacrit.cardcrawl.powers.VulnerablePower||pow instanceof com.megacrit.cardcrawl.powers.StrengthPower)||e.id("powers",pow.ID)==0)return;
  }
  for(AbstractRelic r:p.relics)if(!r.relicId.matches("Burning Blood|NeowsBlessing|Anchor|Vajra|Bag of Preparation|Lantern|Strawberry|Pear|Mango|PreservedInsect|Golden Idol|Old Coin|Happy Flower|Oddly Smooth Stone|Regal Pillow|Blood Vial|Tiny Chest|Juzu Bracelet|Dream Catcher|Meal Ticket|Potion Belt|Molten Egg 2|Toxic Egg 2|Frozen Egg 2|Orichalcum"))return;
  for(AbstractCard c:p.hand.group)if(!c.cardID.matches("Strike_R|Defend_R|Bash|AscendersBane|Wound|Dazed|Burn|Slimed|Void|Iron Wave|Twin Strike|Shrug It Off|Cleave|Pommel Strike|Clothesline|Thunderclap|Inflame|Flex|True Grit|Armaments|Metallicize")||c.freeToPlayOnce||c.isCostModifiedForTurn||c.costForTurn!=c.cost||!c.getClass().getName().startsWith("com.megacrit.cardcrawl.cards."))return;
  simple=true;
 }
 void capture(boolean selecting){AbstractPlayer p=AbstractDungeon.player;int turn=GameActionManager.turn;
 Tok g=add("GLOBAL","scalars").v("decision_kind",1).v("turn",turn).v("act",AbstractDungeon.actNum).v("floor",AbstractDungeon.floorNum).v("ascension",AbstractDungeon.ascensionLevel).v("gold",p.gold).v("hand_size",p.hand.size()).v("draw_size",p.drawPile.size()).v("discard_size",p.discardPile.size()).v("exhaust_size",p.exhaustPile.size()).v("cards_played_this_turn",AbstractDungeon.actionManager.cardsPlayedThisTurn.size());
 Choices.deckContext(g,e,p.masterDeck.size(),AbstractDungeon.bossKey,AbstractDungeon.cardBlizzRandomizer,com.megacrit.cardcrawl.rooms.AbstractRoom.blizzardPotionMod,com.megacrit.cardcrawl.core.Settings.isFinalActAvailable,com.megacrit.cardcrawl.core.Settings.hasEmeraldKey,com.megacrit.cardcrawl.core.Settings.hasSapphireKey,com.megacrit.cardcrawl.core.Settings.hasRubyKey,false);
  g.v("purge_cost",com.megacrit.cardcrawl.shop.ShopScreen.actualPurgeCost);
  com.megacrit.cardcrawl.rooms.AbstractRoom room=AbstractDungeon.getCurrRoom();
  if(room instanceof com.megacrit.cardcrawl.rooms.MonsterRoomBoss)g.v("room_kind",7);
  else if(room instanceof com.megacrit.cardcrawl.rooms.MonsterRoomElite)g.v("room_kind",2);
  else if(room instanceof com.megacrit.cardcrawl.rooms.EventRoom)g.v("room_kind",6);
  else if(room instanceof com.megacrit.cardcrawl.rooms.MonsterRoom)g.v("room_kind",1);
  if(room.event!=null)try{Object eventId=room.event.getClass().getField("ID").get(null);if(eventId instanceof String)g.v("event_id",e.id("events",(String)eventId));}catch(ReflectiveOperationException ignored){}
  java.util.List<AbstractCard> history=AbstractDungeon.actionManager.cardsPlayedThisCombat;
  if(!history.isEmpty()){AbstractCard last=history.get(history.size()-1);if(last!=null){int lastId=e.id("cards",last.cardID);if(lastId>0)g.v("last_card_type",(int)e.net.get("featurizer.ctype")[lastId]);}}
  int attacks=0;for(AbstractCard played:AbstractDungeon.actionManager.cardsPlayedThisTurn)if(played.type==AbstractCard.CardType.ATTACK)attacks++;
 g.v("attacks_played_this_turn",attacks).v("runic_dome",p.hasRelic("Runic Dome")?1:0).v("frozen_eye",p.hasRelic("Frozen Eye")?1:0).v("damage_taken_this_combat",GameActionManager.damageReceivedThisCombat);
 add("VALUE",null);Tok player=add("PLAYER","scalars");player.putAll(g);player.cr=1;player.v("hp",p.currentHealth).v("max_hp",p.maxHealth).v("block",p.currentBlock).v("energy",EnergyPanel.totalCount).v("energy_master",p.energy.energyMaster).v("potion_slots",p.potionSlots).v("character",e.code("player_class","IRONCLAD")).v("orb_slots",0);
 ArrayList<AbstractMonster> mobs=AbstractDungeon.getMonsters().monsters;Tok[] targets=new Tok[mobs.size()];int incoming=0;boolean hide=p.hasRelic("Runic Dome");
 for(int j=0;j<mobs.size();j++){AbstractMonster m=mobs.get(j);if(m.isDeadOrEscaped()||m.halfDead||m.isDying)continue;int id=e.id("monsters",m.id);if(id==0)throw new IllegalArgumentException("怪物未收录");int dmg=hide?0:Math.max(0,m.getIntentDmg()),hits=dmg>0?1:0;
 if(hits>0&&ModelCheck.flag(m,"isMultiDmg"))hits=Math.max(1,ModelCheck.count(m,"intentMultiAmt",1));
 incoming+=hits*dmg;Tok t=add("MONSTER","monsters").v("monster_id",id).v("hp",m.currentHealth).v("max_hp",m.maxHealth).v("block",m.currentBlock).v("list_pos",j).v("hp_block",m.currentHealth+m.currentBlock).v("intent",e.code("intent",hide?"HIDDEN":m.intent.name())).v("intent_dmg",dmg).v("intent_hits",hits).v("intent_total",hits*dmg).v("card_targetable",1).v("potion_targetable",1);int size=m.moveHistory.size();t.v("turns_taken",size).v("minion",m.hasPower("Minion")?1:0);for(int back=1;back<=Math.min(3,size);back++)t.v("last_move_"+back,e.id("moves",m.id+"#"+m.moveHistory.get(size-back)));t.cr=j+2;targets[j]=t;enemies.put(j+2,m);power(m,j+1);}
 player.v("incoming",incoming).v("incoming_net",Math.max(0,incoming-p.currentBlock));power(p,0);
 for(AbstractRelic r:p.relics){int id=e.id("relics",r.relicId);if(id!=0)add("RELIC","relics").v("relic_id",id).v("counter",r.counter).v("used_up",r.usedUp?1:0).v("grayscale",r.grayscale?1:0);}
 int src=0,loc=0;for(CardGroup group:new CardGroup[]{p.hand,p.drawPile,p.discardPile,p.exhaustPile}){loc++;int slot=0;for(AbstractCard c:group.group){slot++;int id=e.id("cards",c.cardID);if(id==0){if(loc==1)throw new IllegalArgumentException("手牌未收录");continue;}
 Tok t=add("CARD","card").v("card_id",id).v("loc",loc).v("count",1).v("upgrades",c.timesUpgraded).v("cost",c.cost).v("cost_for_turn",c.costForTurn).v("base_damage",c.baseDamage).v("base_block",c.baseBlock).v("damage",c.damage).v("block",c.block).v("magic",c.magicNumber).v("misc",c.misc).v("ethereal",c.isEthereal?1:0).v("exhaust",c.exhaust?1:0).v("free_to_play_once",c.freeToPlayOnce?1:0).v("retain",c.retain||c.selfRetain?1:0).v("innate",c.isInnate?1:0).v("cost_modified",c.isCostModified?1:0).v("cost_modified_for_turn",c.isCostModifiedForTurn?1:0);t.src=++src;originals.put(c,t);t.v("bottled",c.inBottleFlame||c.inBottleLightning||c.inBottleTornado?1:0);if(loc==2&&g.val("frozen_eye")==1)t.v("pos_known",1).v("pos",group.size()-slot+1);int hits=e.content(t);if(loc!=1||selecting)continue;
 cards.put(t.src,c);String label="第"+slot+"张 "+c.name;String old=c.cantUseMessage;
 try{if(c.target==AbstractCard.CardTarget.ENEMY||c.target==AbstractCard.CardTarget.SELF_AND_ENEMY){for(int j=0;j<targets.length;j++){AbstractMonster m=mobs.get(j);if(targets[j]==null||!c.canUse(p,m))continue;t.v("playable_now",1);int damage=preview(c,m);play(t,"Twin Strike".equals(c.cardID)?2:hits,label+" → "+m.name+(mobs.size()>1?" ("+m.currentHealth+" HP)":""),targets[j],damage);}}
 else if(c.canUse(p,null)){t.v("playable_now",1);play(t,hits,label,null,0);}}finally{c.cantUseMessage=old;}
 }}potions(p,selecting?null:targets);if(!selecting)finish();if(rows.size()>160)throw new IllegalArgumentException("局面过大");}
}
