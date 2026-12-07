package wizardrobe;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.Loader;
import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.actions.utility.WaitAction;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.cards.red.Strike_Red;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.events.AbstractEvent;
import com.megacrit.cardcrawl.map.MapRoomNode;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.ShopRoom;
import com.megacrit.cardcrawl.screens.DungeonMapScreen;
import com.megacrit.cardcrawl.screens.select.GridCardSelectScreen;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;
import com.megacrit.cardcrawl.vfx.InfiniteSpeechBubble;
import com.megacrit.cardcrawl.vfx.SpeechTextEffect;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import wizardrobe.patches.StartingQueueMapPatch;
import wizardrobe.relics.HolePuncher;
import wizardrobe.relics.KnowledgeBase;
import wizardrobe.relics.PastLifeMemory;

/**
 * Runs the real capture/tick/save-load code against controlled room/map sinks at the main menu.
 * No P2P session, packets, run, save, or real map is created. This is NOT a two-player playtest.
 * Only pickup animation completion and user input are simulated; never auto-selects in a real run.
 */
final class QueueProgressionChecks {
    private static boolean done;
    private static int checks;
    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new IllegalStateException("Starting queue regression: " + message);
    }
    private static Field field(Class<?> type, String name) throws Exception {
        Field f = type.getDeclaredField(name); f.setAccessible(true); return f;
    }
    static void onUpdate() {
        // Explicit diagnostic opt-in only. Normal player launches must never toggle the
        // connection flag or instantiate synthetic multiplayer settings/room/map objects.
        if (!Boolean.getBoolean("wizardrobe.queueChecks")) return;
        if (done || CardCrawlGame.mainMenuScreen == null || CardCrawlGame.characterManager == null
                || AbstractDungeon.player != null || AbstractDungeon.currMapNode != null || StartingRelicQueue.busy()) return;
        done = true;
        try { run(); }
        catch (Exception e) { throw new IllegalStateException("Starting queue progression checks failed", e); }
    }
    private static void run() throws Exception {
        AbstractPlayer oldPlayer = AbstractDungeon.player;
        MapRoomNode oldNode = AbstractDungeon.currMapNode;
        AbstractPlayer player = CardCrawlGame.characterManager.getCharacter(AbstractPlayer.PlayerClass.IRONCLAD);
        ArrayList<AbstractRelic> oldRelics = player.relics;
        CardGroup oldDeck = player.masterDeck;
        GridCardSelectScreen oldGrid = AbstractDungeon.gridSelectScreen;
        DungeonMapScreen oldMap = AbstractDungeon.dungeonMapScreen;
        GameActionManager oldActions = AbstractDungeon.actionManager;
        ArrayList<AbstractGameEffect> oldQueue = AbstractDungeon.effectsQueue;
        ArrayList<AbstractGameEffect> oldEffects = AbstractDungeon.effectList;
        ArrayList<AbstractGameEffect> oldTopQueue = AbstractDungeon.topLevelEffectsQueue;
        ArrayList<AbstractGameEffect> oldTop = AbstractDungeon.topLevelEffects;
        AbstractDungeon.CurrentScreen oldScreen = AbstractDungeon.screen, oldPrevious = AbstractDungeon.previousScreen;
        boolean oldUp = AbstractDungeon.isScreenUp, oldIn = AbstractDungeon.isFadingIn, oldOut = AbstractDungeon.isFadingOut;
        boolean oldPopup = CardCrawlGame.isPopupOpen;
        AbstractEvent.EventType oldEventType = AbstractEvent.type;
        StartingRelicQueue.SaveData oldSavedQueue = StartingRelicQueue.INSTANCE.onSave();
        AbstractDungeon oldDungeon = CardCrawlGame.dungeon;
        try {
            CardCrawlGame.dungeon = null; // explicitly prohibit checkpoint disk writes in this fixture
            AbstractDungeon.player = player;
            player.relics = new ArrayList<AbstractRelic>();
            player.masterDeck = new CardGroup(CardGroup.CardGroupType.MASTER_DECK);
            player.masterDeck.addToBottom(new Strike_Red());
            GrantSink room = new GrantSink();
            MapRoomNode node = new MapRoomNode(0, 0); node.room = room; AbstractDungeon.currMapNode = node;
            MapSink map = new MapSink(); AbstractDungeon.dungeonMapScreen = map;
            AbstractDungeon.gridSelectScreen = new GridCardSelectScreen();
            AbstractDungeon.actionManager = new GameActionManager();
            AbstractDungeon.effectsQueue = new ArrayList<AbstractGameEffect>();
            AbstractDungeon.effectList = new ArrayList<AbstractGameEffect>();
            AbstractDungeon.topLevelEffectsQueue = new ArrayList<AbstractGameEffect>();
            AbstractDungeon.topLevelEffects = new ArrayList<AbstractGameEffect>();
            AbstractDungeon.isScreenUp = false; AbstractDungeon.screen = AbstractDungeon.CurrentScreen.NONE;
            AbstractDungeon.previousScreen = null;
            AbstractDungeon.isFadingIn = false; AbstractDungeon.isFadingOut = false; CardCrawlGame.isPopupOpen = false;
            StartingRelicQueue.reset();

            // Use the installed constructor, not a mock: it creates/enqueues its own text effect.
            InfiniteSpeechBubble bubble = new InfiniteSpeechBubble(0f, 0f, "queue regression");
            AbstractDungeon.effectList.add(bubble);
            check(AbstractDungeon.effectsQueue.size() == 1
                    && AbstractDungeon.effectsQueue.get(0) instanceof SpeechTextEffect,
                    "installed bubble did not enqueue separate speech text");
            SpeechTextEffect text = (SpeechTextEffect) AbstractDungeon.effectsQueue.get(0);
            check(text.duration == Float.MAX_VALUE && !text.isDone, "speech reproducer is not persistent");
            boolean oldRuleSettled = true;
            for (AbstractGameEffect e : AbstractDungeon.effectsQueue)
                if (!(e instanceof InfiniteSpeechBubble)) oldRuleSettled = false;
            check(!oldRuleSettled, "1.9.7 rule no longer reproduces speech-text blocker");
            check(StartingRelicQueue.idle(), "Neow bubble+text permanently blocks idle");
            @SuppressWarnings("unchecked")
            ArrayList<AbstractGameEffect>[] lists = new ArrayList[]{AbstractDungeon.effectsQueue,
                    AbstractDungeon.effectList, AbstractDungeon.topLevelEffectsQueue, AbstractDungeon.topLevelEffects};
            for (ArrayList<AbstractGameEffect> list : lists) {
                PendingEffect pending = new PendingEffect(); list.add(pending);
                check(!StartingRelicQueue.idle(), "unfinished non-dialogue effect bypassed wait");
                pending.isDone = true;
                check(StartingRelicQueue.idle(), "finished effect blocks until list cleanup");
                list.remove(pending);
                list.add(text);
                check(StartingRelicQueue.idle(), "speech text blocked in a different effect list");
                list.remove(list.size() - 1);
                AbstractGameEffect[] ambient = new AbstractGameEffect[]{
                        new com.megacrit.cardcrawl.vfx.scene.LightFlareLEffect(0f, 0f),
                        new com.megacrit.cardcrawl.vfx.scene.LightFlareMEffect(0f, 0f),
                        new com.megacrit.cardcrawl.vfx.scene.TorchParticleLEffect(0f, 0f),
                        new com.megacrit.cardcrawl.vfx.scene.TorchParticleMEffect(0f, 0f),
                        new com.megacrit.cardcrawl.vfx.scene.LightFlareSEffect(0f, 0f),
                        new com.megacrit.cardcrawl.vfx.scene.TorchParticleSEffect(0f, 0f)
                };
                for (AbstractGameEffect background : ambient) {
                    float duration = background.duration;
                    list.add(background);
                    check(!background.isDone && StartingRelicQueue.idle(), "ambient scene effect blocked wait: "
                            + background.getClass().getSimpleName());
                    check(!background.isDone && background.duration == duration && list.contains(background),
                            "idle mutated or removed background effect");
                    list.remove(list.size() - 1);
                }
                // Neither a behind-scene flag nor an unknown mod subclass is permission to skip.
                PendingEffect behind = new PendingEffect(); behind.renderBehind = true; list.add(behind);
                check(!StartingRelicQueue.idle(), "renderBehind allowed unknown reward effect through");
                list.remove(list.size() - 1);
                AbstractGameEffect subclass = new com.megacrit.cardcrawl.vfx.scene.LightFlareMEffect(0f, 0f) { };
                list.add(subclass);
                check(!StartingRelicQueue.idle(), "unknown glare subclass bypassed wait");
                list.remove(list.size() - 1);
            }
            AbstractDungeon.isScreenUp = true; AbstractDungeon.screen = AbstractDungeon.CurrentScreen.GRID;
            check(!StartingRelicQueue.idle(), "open grid bypassed wait");
            AbstractDungeon.isScreenUp = false; AbstractDungeon.screen = AbstractDungeon.CurrentScreen.NONE;
            AbstractDungeon.gridSelectScreen.selectedCards.add(new Strike_Red());
            check(!StartingRelicQueue.idle(), "unconsumed selection bypassed wait");
            AbstractDungeon.gridSelectScreen.selectedCards.clear();
            AbstractDungeon.isFadingIn = true; check(!StartingRelicQueue.idle(), "fade bypassed wait");
            AbstractDungeon.isFadingIn = false; CardCrawlGame.isPopupOpen = true;
            check(!StartingRelicQueue.idle(), "popup bypassed wait"); CardCrawlGame.isPopupOpen = false;
            // Keep real, unfinished background particles present for the WHOLE capture/grant/
            // interaction/reload/map regression; unlike the old fixture, the scene is never empty.
            AbstractGameEffect[] persistentAmbient = new AbstractGameEffect[]{
                    new com.megacrit.cardcrawl.vfx.scene.LightFlareLEffect(0f, 0f),
                    new com.megacrit.cardcrawl.vfx.scene.LightFlareMEffect(0f, 0f),
                    new com.megacrit.cardcrawl.vfx.scene.TorchParticleLEffect(0f, 0f),
                    new com.megacrit.cardcrawl.vfx.scene.TorchParticleMEffect(0f, 0f),
                    new com.megacrit.cardcrawl.vfx.scene.LightFlareSEffect(0f, 0f),
                    new com.megacrit.cardcrawl.vfx.scene.TorchParticleSEffect(0f, 0f)
            };
            for (AbstractGameEffect background : persistentAmbient) AbstractDungeon.effectList.add(background);
            check(StartingRelicQueue.idle(), "combined persistent scene particles blocked initial idle");
            if (Loader.isModLoaded("spireTogether")) runNetworkPath(player, room, map);
            for (AbstractGameEffect background : persistentAmbient) {
                check(!background.isDone && AbstractDungeon.effectList.contains(background),
                        "queue cleared or completed persistent scene particle");
                AbstractDungeon.effectList.remove(background); // fixture teardown only, not production code
            }
            check(AbstractDungeon.effectsQueue.size() == 1 && AbstractDungeon.effectsQueue.get(0) == text
                    && AbstractDungeon.effectList.size() == 1 && AbstractDungeon.effectList.get(0) == bubble
                    && text.duration == Float.MAX_VALUE && bubble.duration == Float.MAX_VALUE,
                    "fix dismissed, cleared, or changed event dialogue");
            System.out.println("[wizardrobe] QueueProgressionChecks PASSED (" + checks
                    + "): real Neow bubble/text, all effect lists, wait guards"
                    + (Loader.isModLoaded("spireTogether")
                        ? ", actual GiveRewards capture+global dedup, dialogue arming, Gson reload receipts, legacy missing-only recovery, actual Neow leave, EVENT starting-card action, ordered grants and map release (isolated sinks; NOT live P2P or disk-save test)"
                        : " (offline guards; optional P2P capture not loaded)"));
        } finally {
            StartingRelicQueue.INSTANCE.onLoad(oldSavedQueue);
            player.relics = oldRelics; player.masterDeck = oldDeck;
            AbstractDungeon.gridSelectScreen = oldGrid; AbstractDungeon.dungeonMapScreen = oldMap;
            AbstractDungeon.actionManager = oldActions;
            AbstractDungeon.effectsQueue = oldQueue; AbstractDungeon.effectList = oldEffects;
            AbstractDungeon.topLevelEffectsQueue = oldTopQueue; AbstractDungeon.topLevelEffects = oldTop;
            AbstractDungeon.screen = oldScreen; AbstractDungeon.previousScreen = oldPrevious;
            AbstractDungeon.isScreenUp = oldUp; AbstractDungeon.isFadingIn = oldIn; AbstractDungeon.isFadingOut = oldOut;
            CardCrawlGame.isPopupOpen = oldPopup; AbstractEvent.type = oldEventType;
            AbstractDungeon.currMapNode = oldNode; AbstractDungeon.player = oldPlayer;
            CardCrawlGame.dungeon = oldDungeon;
        }
    }
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void runNetworkPath(AbstractPlayer player, GrantSink room, MapSink map) throws Exception {
        Class<?> mod = Class.forName("spireTogether.SpireTogetherMod");
        Field connection = mod.getField("isConnected");
        Class<?> settingsType = Class.forName("spireTogether.network.objects.settings.GameSettings");
        Class<?> dataType = Class.forName("spireTogether.network.P2P.P2PClientData");
        Field dataField = Class.forName("spireTogether.network.P2P.P2PManager").getField("data");
        Field globalsField = Class.forName("spireTogether.util.SpireVariables").getField("globalRelics");
        Class<?> starting = Class.forName("spireTogether.patches.StartingItemsPatches");
        Field giveField = starting.getField("giveRewards");
        Method give = starting.getMethod("GiveRewards");
        Method generate = Class.forName("spireTogether.network.objects.items.NetworkRelic")
                .getMethod("Generate", AbstractRelic.class);
        boolean oldConnection = connection.getBoolean(null), oldGive = giveField.getBoolean(null);
        Object oldData = dataField.get(null), oldGlobals = globalsField.get(null);
        Object settings = settingsType.getConstructor().newInstance();
        // Relic constructors normally enqueue delayed trade-tooltip actions for a live session.
        // This fixture has no session/player; disable that unrelated feature in TEST settings only
        // so no asynchronous tooltip work can outlive this fixture's finally restoration.
        settingsType.getField("disableTradingBlacklist").setBoolean(settings, true);
        ArrayList relics = (ArrayList) settingsType.getField("startingRelics").get(settings);
        relics.add(generate.invoke(null, new KnowledgeBase()));
        relics.add(generate.invoke(null, new PastLifeMemory()));
        relics.add(generate.invoke(null, new HolePuncher()));
        ArrayList globals = new ArrayList(); globals.add(relics.get(0));
        try {
            dataField.set(null, dataType.getConstructor(settingsType).newInstance(settings));
            globalsField.set(null, globals);
            // GiveRewards must capture ALL relic Obtain calls, without running network obtain hooks.
            connection.setBoolean(null, true);
            try { give.invoke(null); } finally { connection.setBoolean(null, oldConnection); }
            check(StartingRelicQueue.INSTANCE.onSave().pending.size() == 3 && player.relics.isEmpty(),
                    "GiveRewards failed capture/global dedup before first tick");
            ticks(connection, oldConnection, 6);
            check(room.ids.isEmpty(), "queued relics were granted before Neow dialogue");
            connection.setBoolean(null, true);
            try { StartingRelicQueue.neowReady(); } finally { connection.setBoolean(null, oldConnection); }
            check(StartingQueueMapPatch.Prefix(new Object[]{Boolean.TRUE}).isPresent() && map.opens == 0,
                    "leave/map request not deferred during queued start");
            // All actual ticks run with the production connection guard enabled. Only the room's
            // pickup sink is controlled, avoiding real obtain hooks/packets without a P2P player.
            ticks(connection, oldConnection, 3);
            check(room.ids.size() == 1 && KnowledgeBase.ID.equals(room.ids.get(0)),
                    "first relic not granted with persistent Neow text present");
            ticks(connection, oldConnection, 12);
            check(room.ids.size() == 1 && StartingRelicQueue.busy(), "queue overlapped pickup animations");
            player.relics.get(0).isDone = true;
            AbstractDungeon.isScreenUp = true; AbstractDungeon.screen = AbstractDungeon.CurrentScreen.GRID;
            ticks(connection, oldConnection, 6);
            check(room.ids.size() == 1, "queue advanced through an open grid");
            AbstractDungeon.isScreenUp = false; AbstractDungeon.screen = AbstractDungeon.CurrentScreen.NONE;
            ticks(connection, oldConnection, 3);
            check(room.ids.size() == 2 && PastLifeMemory.ID.equals(room.ids.get(1)), "second relic missing/out of order");
            player.relics.get(1).isDone = true;
            AbstractDungeon.actionManager.currentAction = new WaitAction(1f);
            ticks(connection, oldConnection, 6);
            check(room.ids.size() == 2, "queue advanced through current action");
            AbstractDungeon.actionManager.currentAction = null;
            ticks(connection, oldConnection, 3);
            check(room.ids.size() == 3 && HolePuncher.ID.equals(room.ids.get(2)), "third relic missing/out of order");
            HolePuncher hole = (HolePuncher) player.relics.get(2);
            hole.isDone = true; hole.onEquip();
            ticks(connection, oldConnection, 6);
            check(StartingRelicQueue.busy() && map.opens == 0, "queue discarded a pending punch selection");
            // Supply an explicit test-only choice to the real result consumer. Never used in gameplay.
            CardGroup choices = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
            choices.addToBottom(player.masterDeck.group.get(0));
            field(HolePuncher.class, "choices").set(hole, choices);
            AbstractDungeon.gridSelectScreen.targetGroup = choices;
            AbstractDungeon.gridSelectScreen.selectedCards.add(player.masterDeck.group.get(0));
            hole.update();
            check(!hole.hasPendingSelection(), "test punch result not consumed");
            ticks(connection, oldConnection, 6);
            check(StartingRelicQueue.busy() && map.opens == 0, "queue skipped pending punch card effect");
            // Simulate effect completion without running a synthetic render/game loop.
            for (AbstractGameEffect e : AbstractDungeon.effectsQueue)
                if (!(e instanceof SpeechTextEffect)) e.isDone = true;
            ticks(connection, oldConnection, 3);
            check(!StartingRelicQueue.busy() && map.opens == 1 && map.animation,
                    "queue did not release the deferred map exactly once");
            check(!StartingQueueMapPatch.Prefix(new Object[]{Boolean.FALSE}).isPresent(), "map barrier survived drain");
            ticks(connection, oldConnection, 6);
            check(map.opens == 1 && room.ids.size() == 3, "drained queue regranted relics or reopened map");
            for (int i = AbstractDungeon.effectsQueue.size() - 1; i >= 0; i--)
                if (AbstractDungeon.effectsQueue.get(i).isDone) AbstractDungeon.effectsQueue.remove(i);

            StartingRelicQueue.reset();
            relics.clear(); relics.add(generate.invoke(null, new KnowledgeBase())); globals.clear();
            connection.setBoolean(null, true);
            try { give.invoke(null); } finally { connection.setBoolean(null, oldConnection); }
            connection.setBoolean(null, true);
            try { StartingRelicQueue.neowReady(); } finally { connection.setBoolean(null, oldConnection); }
            StartingRelicQueue.deferMap(false);
            StartingRelicQueue.SaveData saved = StartingRelicQueue.INSTANCE.onSave();
            StartingRelicQueue.INSTANCE.onLoad(saved);
            ticks(connection, oldConnection, 3);
            check(room.ids.size() == 4 && StartingRelicQueue.busy(), "saved pending queue failed to resume with Neow text");
            player.relics.get(player.relics.size() - 1).isDone = true;
            ticks(connection, oldConnection, 3);
            check(!StartingRelicQueue.busy() && map.opens == 2 && !map.animation,
                    "resumed queue did not release saved map request");
            runReloadPaths(player, room, map, connection, oldConnection, give, relics, globals, generate);
        } finally {
            connection.setBoolean(null, oldConnection); giveField.setBoolean(null, oldGive);
            dataField.set(null, oldData); globalsField.set(null, oldGlobals);
        }
    }
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void runReloadPaths(AbstractPlayer player, GrantSink room, MapSink map,
            Field connection, boolean oldConnection, Method give, ArrayList relics, ArrayList globals,
            Method generate) throws Exception {
        int grants = room.ids.size();
        StartingRelicQueue.SaveData completed = StartingRelicQueue.INSTANCE.onSave();
        check(completed.capturedBatch && completed.pending.isEmpty(), "completed receipt lost after drain");
        // Exercise BaseMod's actual Gson adapter, not just passing the same object to onLoad.
        com.google.gson.JsonElement raw = StartingRelicQueue.INSTANCE.onSaveRaw();
        StartingRelicQueue.reset();
        StartingRelicQueue.INSTANCE.onLoadRaw(raw);
        connection.setBoolean(null, true);
        try { give.invoke(null); } finally { connection.setBoolean(null, oldConnection); }
        check(!StartingRelicQueue.busy() && StartingRelicQueue.INSTANCE.onSave().capturedBatch,
                "reconstructed Neow GiveRewards duplicated a completed batch");
        ticks(connection, oldConnection, 6);
        check(room.ids.size() == grants, "completed receipt regranted an owned relic");

        StartingRelicQueue.reset(); player.relics.clear(); relics.clear(); globals.clear();
        relics.add(generate.invoke(null, new KnowledgeBase()));
        relics.add(generate.invoke(null, new PastLifeMemory()));
        connection.setBoolean(null, true);
        try { give.invoke(null); } finally { connection.setBoolean(null, oldConnection); }
        raw = StartingRelicQueue.INSTANCE.onSaveRaw();
        StartingRelicQueue.reset(); StartingRelicQueue.INSTANCE.onLoadRaw(raw);
        connection.setBoolean(null, true);
        try { give.invoke(null); } finally { connection.setBoolean(null, oldConnection); }
        check(StartingRelicQueue.INSTANCE.onSave().pending.size() == 2, "reload appended the same pending batch twice");
        ticks(connection, oldConnection, 6);
        check(room.ids.size() == grants, "unarmed restored queue started before dialogue");
        connection.setBoolean(null, true);
        try { wizardrobe.patches.StartingQueueNeowClickPatch.Postfix(99); }
        finally { connection.setBoolean(null, oldConnection); }
        ticks(connection, oldConnection, 3);
        check(room.ids.size() == grants + 1, "click hook did not arm saved queue");
        AbstractRelic first = player.relics.get(0);
        raw = StartingRelicQueue.INSTANCE.onSaveRaw(); // mid-animation, onEquip not run
        StartingRelicQueue.reset(); StartingRelicQueue.INSTANCE.onLoadRaw(raw);
        first.isDone = true; // vanilla load instant-obtains without onEquip
        ticks(connection, oldConnection, 1);
        check(room.ids.size() == grants + 1 && !StartingRelicQueue.INSTANCE.onSave().resumeEquip,
                "mid-animation reload duplicated relic or did not replay onEquip");
        ticks(connection, oldConnection, 3);
        check(room.ids.size() == grants + 2, "next relic missing after mid-animation reload");
        player.relics.get(1).isDone = true; ticks(connection, oldConnection, 3);
        check(!StartingRelicQueue.busy(), "resumed batch did not drain");

        // A 1.9.10 pending save has no schema/receipt. Its queue remains authoritative.
        StartingRelicQueue.reset(); player.relics.clear();
        connection.setBoolean(null, true);
        try { give.invoke(null); } finally { connection.setBoolean(null, oldConnection); }
        StartingRelicQueue.SaveData legacyPending = StartingRelicQueue.INSTANCE.onSave();
        legacyPending.schemaVersion = 0; legacyPending.capturedBatch = false;
        StartingRelicQueue.INSTANCE.onLoad(legacyPending);
        connection.setBoolean(null, true);
        try { give.invoke(null); } finally { connection.setBoolean(null, oldConnection); }
        check(StartingRelicQueue.INSTANCE.onSave().pending.size() == 2,
                "1.9.10 authoritative pending queue was captured twice");

        // New-format ENTER_ROOM save before capture must not treat a legitimate starter
        // relic as proof its custom duplicate was delivered. No receipt means not delivered.
        StartingRelicQueue.reset();
        raw = StartingRelicQueue.INSTANCE.onSaveRaw();
        StartingRelicQueue.INSTANCE.onLoadRaw(raw);
        player.relics.clear();
        KnowledgeBase starter = new KnowledgeBase(); starter.isDone = true; player.relics.add(starter);
        relics.clear(); relics.add(generate.invoke(null, starter));
        connection.setBoolean(null, true);
        try { give.invoke(null); } finally { connection.setBoolean(null, oldConnection); }
        check(StartingRelicQueue.INSTANCE.onSave().pending.size() == 1,
                "new pre-capture save incorrectly consumed a legitimately configured duplicate");

        runLegacyNeowPaths(player, room, map, connection, oldConnection, give, relics, globals, generate);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void runLegacyNeowPaths(AbstractPlayer player, GrantSink sink, MapSink map,
            Field connection, boolean oldConnection, Method give, ArrayList relics, ArrayList globals,
            Method generate) throws Exception {
        com.megacrit.cardcrawl.saveAndContinue.SaveFile oldFile = CardCrawlGame.saveFile;
        boolean oldLoading = CardCrawlGame.loadingSave;
        boolean oldNeowWaiting = com.megacrit.cardcrawl.neow.NeowEvent.waitingToSave;
        int oldFloor = AbstractDungeon.floorNum, oldAct = AbstractDungeon.actNum;
        Object oldOptions = field(com.megacrit.cardcrawl.events.RoomEventDialog.class, "optionList").get(null);
        Object optionsCopy = new ArrayList((ArrayList) oldOptions);
        boolean oldWait = com.megacrit.cardcrawl.events.RoomEventDialog.waitForInput;
        int oldSelected = com.megacrit.cardcrawl.events.RoomEventDialog.selectedOption;
        ArrayList<AbstractGameEffect> effects = new ArrayList<AbstractGameEffect>(AbstractDungeon.effectList);
        ArrayList<AbstractGameEffect> queue = new ArrayList<AbstractGameEffect>(AbstractDungeon.effectsQueue);
        NeowGrantSink neow = null;
        try {
            connection.setBoolean(null, false);
            AbstractDungeon.floorNum = 0; AbstractDungeon.actNum = 1;
            CardCrawlGame.loadingSave = true; // simulate load flag; null dungeon above prohibits disk writes
            CardCrawlGame.saveFile = new com.megacrit.cardcrawl.saveAndContinue.SaveFile();
            CardCrawlGame.saveFile.chose_neow_reward = true;
            CardCrawlGame.saveFile.current_room = com.megacrit.cardcrawl.neow.NeowRoom.class.getName();
            neow = new NeowGrantSink(); AbstractDungeon.currMapNode.room = neow;
            Method click = com.megacrit.cardcrawl.neow.NeowEvent.class.getDeclaredMethod("buttonEffect", int.class);
            click.setAccessible(true);
            StartingRelicQueue.INSTANCE.onLoad(new StartingRelicQueue.SaveData());
            player.relics.clear();
            KnowledgeBase owned = new KnowledgeBase(); owned.isDone = true; player.relics.add(owned);
            relics.clear(); globals.clear();
            relics.add(generate.invoke(null, owned)); relics.add(generate.invoke(null, new PastLifeMemory()));
            globals.add(relics.get(1));
            int opens = map.opens;
            connection.setBoolean(null, true);
            try { click.invoke(neow.event, 0); } finally { connection.setBoolean(null, oldConnection); }
            check(StartingRelicQueue.INSTANCE.onSave().pending.size() == 1 && map.opens == opens,
                    "actual resumed Neow leave did not recover only missing relic/global dedup");
            ticks(connection, oldConnection, 3);
            check(neow.grants == 1 && PastLifeMemory.ID.equals(player.relics.get(1).relicId),
                    "legacy chose_neow_reward=true save did not grant missing relic");
            player.relics.get(1).isDone = true; ticks(connection, oldConnection, 3);
            check(!StartingRelicQueue.busy() && map.opens == opens + 1, "legacy recovered queue did not release actual leave");
            StartingRelicQueue.INSTANCE.onLoad(new StartingRelicQueue.SaveData());
            connection.setBoolean(null, true);
            try { click.invoke(neow.event, 0); give.invoke(null); } finally { connection.setBoolean(null, oldConnection); }
            check(!StartingRelicQueue.busy() && player.relics.size() == 2,
                    "legacy fully owned batch was regranted");

            // Real EVENT phase does not tick actions. Verify the queue pumps them after final dialogue.
            StartingRelicQueue.reset(); player.relics.clear();
            CardCrawlGame.saveFile.chose_neow_reward = false;
            connection.setBoolean(null, true);
            try { give.invoke(null); StartingRelicQueue.neowReady(); }
            finally { connection.setBoolean(null, oldConnection); }
            AbstractDungeon.actionManager.currentAction = null;
            AbstractDungeon.actionManager.phase = GameActionManager.Phase.WAITING_ON_USER;
            TestAction action = new TestAction(); AbstractDungeon.actionManager.actions.add(action);
            neow.phase = com.megacrit.cardcrawl.rooms.AbstractRoom.RoomPhase.EVENT;
            int grants = neow.grants;
            ticks(connection, oldConnection, 10);
            check(action.updates == 1 && AbstractDungeon.actionManager.actions.isEmpty()
                    && AbstractDungeon.actionManager.currentAction == null,
                    "EVENT action queue deadlocked waiting for itself");
            check(neow.grants == grants + 1, "queue did not progress after EVENT action completion");

            // Repeated final leave clicks must not mutate the room phase or skip a batch.
            StartingRelicQueue.reset(); player.relics.clear();
            neow.phase = com.megacrit.cardcrawl.rooms.AbstractRoom.RoomPhase.EVENT;
            connection.setBoolean(null, true);
            try {
                give.invoke(null);
                for (int i = 0; i < 8; i++) {
                    check(wizardrobe.patches.StartingQueueNeowClickPatch.Prefix(99, new Object[]{0}).isPresent(),
                            "rapid final click escaped queue barrier");
                    check(neow.phase == com.megacrit.cardcrawl.rooms.AbstractRoom.RoomPhase.EVENT,
                            "deferred leave changed room phase before relic completion");
                }
            } finally { connection.setBoolean(null, oldConnection); }
            check(StartingRelicQueue.INSTANCE.onSave().deferredMap, "rapid leave request not retained");
            ticks(connection, oldConnection, 3);
            check(StartingRelicQueue.busy(), "rapid leave skipped pending relics");

            // Execute the installed starting-card action too (not just a fake action).
            StartingRelicQueue.reset(); player.relics.clear();
            connection.setBoolean(null, true);
            try { give.invoke(null); }
            finally { connection.setBoolean(null, oldConnection); }
            neow.phase = com.megacrit.cardcrawl.rooms.AbstractRoom.RoomPhase.COMPLETE;
            connection.setBoolean(null, true);
            try { StartingRelicQueue.deferMap(false); } finally { connection.setBoolean(null, oldConnection); }
            check(StartingRelicQueue.INSTANCE.onSave().dialogueReady,
                    "opening reward ProceedButton/map path did not arm queue");
            AbstractDungeon.actionManager.actions.add(
                    new com.megacrit.cardcrawl.actions.unique.AddCardToDeckAction(new Strike_Red()));
            neow.phase = com.megacrit.cardcrawl.rooms.AbstractRoom.RoomPhase.EVENT;
            int effectCount = AbstractDungeon.effectList.size();
            grants = neow.grants;
            ticks(connection, oldConnection, 10);
            check(AbstractDungeon.actionManager.currentAction == null
                    && AbstractDungeon.actionManager.actions.isEmpty()
                    && AbstractDungeon.effectList.size() == effectCount + 1,
                    "installed starting-card action was not executed in EVENT");
            check(neow.grants == grants, "relic grant overlapped unfinished card obtain effect");
            AbstractDungeon.effectList.get(AbstractDungeon.effectList.size() - 1).isDone = true;
            // Constructor creates CardPoofEffect AND its own CardPoofParticle children.
            // Complete every new non-dialogue visual in this isolated no-render fixture.
            for (AbstractGameEffect effect : AbstractDungeon.effectsQueue)
                if (!(effect instanceof SpeechTextEffect) && !(effect instanceof InfiniteSpeechBubble)) effect.isDone = true;
            ticks(connection, oldConnection, 3);
            if (neow.grants != grants + 1) {
                System.out.println("[wizardrobe] diagnostic idle=" + StartingRelicQueue.idle()
                        + " ready=" + StartingRelicQueue.INSTANCE.onSave().dialogueReady
                        + " issued=" + StartingRelicQueue.INSTANCE.onSave().issued
                        + " up=" + AbstractDungeon.isScreenUp + " screen=" + AbstractDungeon.screen
                        + " fading=" + AbstractDungeon.isFadingIn + "/" + AbstractDungeon.isFadingOut
                        + " popup=" + CardCrawlGame.isPopupOpen + " phase=" + neow.phase
                        + " action=" + AbstractDungeon.actionManager.currentAction
                        + " selected=" + AbstractDungeon.gridSelectScreen.selectedCards.size()
                        + " relics=" + player.relics.size());
                for (java.util.List<AbstractGameEffect> effectsList : java.util.Arrays.asList(AbstractDungeon.effectsQueue,
                        AbstractDungeon.effectList, AbstractDungeon.topLevelEffectsQueue, AbstractDungeon.topLevelEffects))
                    for (AbstractGameEffect e : effectsList)
                        System.out.println("[wizardrobe] diagnostic effect " + e.getClass().getName() + " done=" + e.isDone);
            }
            check(neow.grants == grants + 1, "relic grant did not resume after starting-card effect");
        } finally {
            connection.setBoolean(null, oldConnection);
            if (neow != null) neow.event.dispose();
            ((ArrayList) oldOptions).clear(); ((ArrayList) oldOptions).addAll((ArrayList) optionsCopy);
            field(com.megacrit.cardcrawl.events.RoomEventDialog.class, "optionList").set(null, oldOptions);
            com.megacrit.cardcrawl.events.RoomEventDialog.waitForInput = oldWait;
            com.megacrit.cardcrawl.events.RoomEventDialog.selectedOption = oldSelected;
            AbstractDungeon.effectList.clear(); AbstractDungeon.effectList.addAll(effects);
            AbstractDungeon.effectsQueue.clear(); AbstractDungeon.effectsQueue.addAll(queue);
            AbstractDungeon.currMapNode.room = sink;
            CardCrawlGame.saveFile = oldFile; CardCrawlGame.loadingSave = oldLoading;
            com.megacrit.cardcrawl.neow.NeowEvent.waitingToSave = oldNeowWaiting;
            AbstractDungeon.floorNum = oldFloor; AbstractDungeon.actNum = oldAct;
            StartingRelicQueue.reset();
        }
    }

    private static final class TestAction extends com.megacrit.cardcrawl.actions.AbstractGameAction {
        int updates;
        @Override public void update() { updates++; isDone = true; }
    }
    private static final class NeowGrantSink extends com.megacrit.cardcrawl.neow.NeowRoom {
        int grants;
        NeowGrantSink() { super(true); }
        @Override public void spawnRelicAndObtain(float x, float y, AbstractRelic relic) {
            grants++; AbstractDungeon.player.relics.add(relic); relic.isDone = false;
        }
    }

    private static void ticks(Field connection, boolean oldConnection, int count) throws Exception {
        connection.setBoolean(null, true);
        try { for (int i = 0; i < count; i++) StartingRelicQueue.tick(); }
        finally { connection.setBoolean(null, oldConnection); }
    }
    private static final class PendingEffect extends AbstractGameEffect {
        @Override public void render(SpriteBatch sb) { }
        @Override public void dispose() { }
    }
    private static final class TestEvent extends AbstractEvent {
        @Override protected void buttonEffect(int index) { }
    }
    private static final class GrantSink extends ShopRoom {
        final ArrayList<String> ids = new ArrayList<String>();
        GrantSink() { phase = RoomPhase.COMPLETE; event = new TestEvent(); }
        @Override public void spawnRelicAndObtain(float x, float y, AbstractRelic relic) {
            ids.add(relic.relicId);
            AbstractDungeon.player.relics.add(relic);
            relic.isDone = false; // test advances animation completion explicitly
        }
    }
    private static final class MapSink extends DungeonMapScreen {
        int opens; boolean animation;
        @Override public void open(boolean doScrollingAnimation) {
            // A virtual call from AbstractEvent.openMap dispatches to this override,
            // not to patched DungeonMapScreen.open. Apply the same prefix here.
            if (StartingQueueMapPatch.Prefix(new Object[]{doScrollingAnimation}).isPresent()) return;
            opens++; animation = doScrollingAnimation;
        }
    }
}
