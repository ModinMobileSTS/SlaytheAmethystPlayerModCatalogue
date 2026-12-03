package wizardrobe;

import com.evacipated.cardcrawl.modthespire.Loader;
import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.cards.red.Strike_Red;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.map.MapRoomNode;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.rooms.ShopRoom;
import com.megacrit.cardcrawl.screens.select.GridCardSelectScreen;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;
import guardian.relics.GemstoneGun;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import wizardrobe.cards.PunchedSocketsModifier;
import wizardrobe.patches.RelicGridPurgeSafetyPatch;
import wizardrobe.relics.HolePuncher;

/** Isolated model checks, not a substitute for a two-player Neow/room/reconnect playtest. */
final class InteractionRegressionChecks {
    private static boolean done;
    private static int checks;
    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new IllegalStateException("Relic interaction regression: " + message);
    }
    private static Field field(Class<?> type, String name) throws Exception {
        Field field = type.getDeclaredField(name); field.setAccessible(true); return field;
    }
    static void onUpdate() {
        if (done || CardCrawlGame.mainMenuScreen == null || CardCrawlGame.characterManager == null
                || AbstractDungeon.player != null || AbstractDungeon.currMapNode != null) return;
        done = true;
        try { run(); }
        catch (Exception e) { throw new IllegalStateException("Relic interaction checks failed", e); }
    }
    private static void run() throws Exception {
        AbstractPlayer oldPlayer = AbstractDungeon.player;
        MapRoomNode oldNode = AbstractDungeon.currMapNode;
        GridCardSelectScreen oldGrid = AbstractDungeon.gridSelectScreen;
        AbstractPlayer player = CardCrawlGame.characterManager.getCharacter(AbstractPlayer.PlayerClass.IRONCLAD);
        ArrayList<AbstractRelic> oldRelics = player.relics;
        CardGroup oldDeck = player.masterDeck;
        ArrayList<AbstractGameEffect> oldEffects = AbstractDungeon.effectsQueue;
        StartingRelicQueue.SaveData oldQueue = StartingRelicQueue.INSTANCE.onSave();
        try {
            StartingRelicQueue.reset();
            player.relics = new ArrayList<AbstractRelic>();
            player.masterDeck = new CardGroup(CardGroup.CardGroupType.MASTER_DECK);
            AbstractDungeon.player = player;
            MapRoomNode node = new MapRoomNode(0, 0);
            ShopRoom room = new ShopRoom(); room.phase = AbstractRoom.RoomPhase.COMPLETE;
            node.room = room; AbstractDungeon.currMapNode = node;
            AbstractDungeon.gridSelectScreen = new GridCardSelectScreen();
            AbstractDungeon.effectsQueue = new ArrayList<AbstractGameEffect>();

            GemstoneGun gun = new GemstoneGun();
            gun.onLoad((ArrayList<String>) null);
            check(!GunSelectionSafety.configured(gun), "null gun save marked configured");
            gun.atBattleStart(); // must not reach CardLibrary.getCopy(null)
            check(!GunSelectionSafety.battleAllowed(gun), "invalid gun allowed battle card");
            gun.onLoad(new ArrayList<String>(Arrays.asList("Guardian:Gem_Red", null, "Guardian:Gem_Red")));
            check("Guardian:Gem_Red".equals(GunSelectionSafety.get(gun, "myGemOne"))
                    && "Guardian:Gem_Red".equals(GunSelectionSafety.get(gun, "myGemThree")), "valid saved slots lost");
            check(GunSelectionSafety.beforeOpen(gun) && Integer.valueOf(1).equals(GunSelectionSafety.get(gun, "numPicked")),
                    "did not resume only missing slot");
            player.relics.add(gun); gun.isDone = true;
            CardGroup owned = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
            AbstractCard gem = CardLibrary.getCard("Guardian:Gem_Red").makeCopy(); owned.addToBottom(gem);
            AbstractDungeon.gridSelectScreen.targetGroup = owned;
            GunSelectionSafety.afterOpen(gun);
            AbstractDungeon.gridSelectScreen.targetGroup = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
            AbstractDungeon.gridSelectScreen.selectedCards.add(new Strike_Red());
            GunSelectionSafety.set(gun, "cardSelected", false);
            gun.update();
            check(AbstractDungeon.gridSelectScreen.selectedCards.size() == 1
                    && GunSelectionSafety.get(gun, "myGemTwo") == null, "gun consumed foreign grid");
            AbstractDungeon.gridSelectScreen.selectedCards.clear();
            AbstractDungeon.gridSelectScreen.targetGroup = owned;
            AbstractDungeon.gridSelectScreen.selectedCards.add(gem);
            gun.update(); // slot 2 filled; slot 3 preserved, beforeOpen suppresses an unnecessary fourth choice
            check(GunSelectionSafety.configured(gun) && !GunSelectionSafety.beforeOpen(gun), "repair overwrote valid third slot");
            check(room.phase == AbstractRoom.RoomPhase.COMPLETE, "managed gun changed room phase");
            check(AbstractDungeon.gridSelectScreen.selectedCards.isEmpty(), "owned gun result not consumed");
            gun.onLoad(new ArrayList<String>(Arrays.asList("Guardian:Gem_Red", "Guardian:Gem_Red", null)));
            check(GunSelectionSafety.beforeOpen(gun), "missing third choice not offered");
            AbstractDungeon.gridSelectScreen.targetGroup = owned;
            GunSelectionSafety.afterOpen(gun);
            GunSelectionSafety.set(gun, "cardSelected", false);
            AbstractDungeon.gridSelectScreen.selectedCards.add(gem);
            room.phase = AbstractRoom.RoomPhase.EVENT;
            gun.update(); // execute native numPicked==3 phase write; instrument must suppress it
            check(GunSelectionSafety.configured(gun) && room.phase == AbstractRoom.RoomPhase.EVENT,
                    "native final-choice phase write escaped isolation");
            room.phase = AbstractRoom.RoomPhase.COMPLETE;

            HolePuncher hole = new HolePuncher(); hole.onEquip(); hole.isDone = true;
            player.relics.add(hole);
            Strike_Red target = new Strike_Red(); player.masterDeck.addToBottom(target);
            CardGroup choices = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED); choices.addToBottom(target);
            field(HolePuncher.class, "choices").set(hole, choices);
            AbstractDungeon.gridSelectScreen.targetGroup = choices;
            AbstractDungeon.gridSelectScreen.selectedCards.add(target);
            check(RelicGridPurgeSafetyPatch.ownedGrid(), "shop purge failed to recognize relic grid");
            hole.update();
            check(PunchedSocketsModifier.get(target) != null && player.masterDeck.contains(target), "punch target removed or unchanged");
            check(!hole.hasPendingSelection() && room.phase == AbstractRoom.RoomPhase.COMPLETE, "punch left phase/charge stuck");
            check(AbstractDungeon.gridSelectScreen.selectedCards.isEmpty(), "punch did not consume own result");
            hole.onEquip(); field(HolePuncher.class, "choices").set(hole, choices);
            AbstractDungeon.gridSelectScreen.targetGroup = owned;
            hole.update();
            check(hole.hasPendingSelection() && !hole.ownsGrid(), "interrupted punch lost charge");

            if (Loader.isModLoaded("spireTogether")) {
                Object network = Class.forName("spireTogether.network.objects.items.NetworkRelic")
                        .getMethod("Generate", AbstractRelic.class).invoke(null, new HolePuncher());
                field(StartingRelicQueue.class, "capturing").setBoolean(null, true);
                check(StartingRelicQueue.capture(network), "starting relic was not captured");
                check(StartingRelicQueue.hasQueuedRelic(HolePuncher.ID), "pending global duplicate not detected");
                StartingRelicQueue.endCapture();
                check(!StartingRelicQueue.capture(network), "normal pickup captured outside starting grant");
                StartingRelicQueue.SaveData saved = StartingRelicQueue.INSTANCE.onSave();
                check(saved.pending.size() == 1, "pending relic not saved");
                java.lang.reflect.Method decode = StartingRelicQueue.class.getDeclaredMethod("decode", String.class);
                decode.setAccessible(true);
                Object restored = decode.invoke(null, saved.pending.get(0));
                check(restored.getClass().getMethod("ToStandard").invoke(restored) instanceof HolePuncher,
                        "network relic snapshot did not round-trip");
                StartingRelicQueue.INSTANCE.onLoad(saved);
                check(StartingRelicQueue.busy() && StartingRelicQueue.deferMap(false), "saved queue/map barrier lost");
            }
            System.out.println("[wizardrobe] InteractionRegressionChecks PASSED (" + checks
                    + "): null/partial gun saves, owned/foreign grid, phase isolation, punch retention, optional queue round-trip");
        } finally {
            StartingRelicQueue.INSTANCE.onLoad(oldQueue);
            GunSelectionSafety.reset();
            player.relics = oldRelics; player.masterDeck = oldDeck;
            AbstractDungeon.effectsQueue = oldEffects;
            AbstractDungeon.gridSelectScreen = oldGrid;
            AbstractDungeon.currMapNode = oldNode; AbstractDungeon.player = oldPlayer;
        }
    }
}
