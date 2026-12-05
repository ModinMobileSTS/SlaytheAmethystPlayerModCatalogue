package wizardrobe;

import com.evacipated.cardcrawl.modthespire.Loader;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.events.AbstractEvent;
import com.megacrit.cardcrawl.events.RoomEventDialog;
import com.megacrit.cardcrawl.neow.NeowRoom;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;
import java.lang.reflect.Field;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Read-only observations. Never selects, saves, grants, dismisses, clears, or calls tick/update. */
public final class StartingQueueDiagnostics {
    private static final Logger LOG = LogManager.getLogger(StartingQueueDiagnostics.class.getName());
    private static final int SAMPLE_INTERVAL = 300;
    private static int sampleFrames;
    private static AbstractRoom observedRoom;

    private StartingQueueDiagnostics() { }

    public static void initialized() {
        info("diagnostics ready version=1.9.21; destination=game logger (SlayTheSpire.log); "
                + "queue wait excludes verified ambient torch/glare effects; queueChecks="
                + Boolean.getBoolean("wizardrobe.queueChecks"));
    }

    /** Event logging failures must not change the caller's gameplay path. */
    public static void event(String message) {
        try { info(message + " | " + snapshot()); }
        catch (RuntimeException | LinkageError e) { info(message + " | diagnostic snapshot unavailable: " + e.getClass().getName()); }
    }

    private static void info(String message) {
        try { LOG.info("[wizardrobe] " + message); }
        catch (RuntimeException | LinkageError ignored) { /* logging is never a gameplay prerequisite */ }
    }

    /** Called from the existing PreDungeonUpdate subscriber, before either production tick.
     * Records unarmed, disconnected, empty and failed queues too, not just idle() failures. */
    public static void tick() {
        try {
            if (!Loader.isModLoaded("spireTogether")) return;
            AbstractRoom room = currentRoom();
            if (AbstractDungeon.player == null || room == null
                    || !(room instanceof NeowRoom) && !StartingRelicQueue.busy()) {
                observedRoom = null;
                sampleFrames = 0;
                return;
            }
            if (room != observedRoom) {
                observedRoom = room;
                sampleFrames = SAMPLE_INTERVAL;
                event("starting queue first PreDungeonUpdate observation");
            } else if (--sampleFrames <= 0) {
                sampleFrames = SAMPLE_INTERVAL;
                event("starting queue periodic observation (300 frames)");
            }
        } catch (RuntimeException | LinkageError e) {
            // Only diagnostic counters are changed here; never recover or reset the real queue.
            sampleFrames = SAMPLE_INTERVAL;
            info("diagnostic observation unavailable: " + e.getClass().getName());
        }
    }

    public static void preStart() {
        observedRoom = null;
        sampleFrames = 0;
        event("PreStartGame queue reset completed");
        settings();
    }

    public static void click(String stage, int injectedStep, int button) {
        event("Neow.buttonEffect " + stage + " injectedStep=" + injectedStep
                + (button >= 0 ? ", button=" + button : ""));
    }

    public static void captured(Object item, String outcome) {
        try { event("GiveRewards item " + outcome + " type=" + type(item)
                    + ", relicID=" + field(item, "relicID")); }
        catch (RuntimeException | LinkageError e) { info("capture diagnostic unavailable: " + e.getClass().getName()); }
    }

    public static void mapAttempt(boolean scrolling) {
        try {
            if (currentRoom() instanceof NeowRoom || StartingRelicQueue.busy())
                event("map.open requested scrolling=" + scrolling);
        } catch (RuntimeException | LinkageError e) { info("map diagnostic unavailable: " + e.getClass().getName()); }
    }

    /** Log item IDs/counts, not player names, connection addresses, save strings or seeds. */
    public static void settings() {
        try {
            if (!Loader.isModLoaded("spireTogether")) return;
            Object data = staticField("spireTogether.network.P2P.P2PManager", "data");
            Object settings = field(data, "settings");
            info("starting settings available=" + (settings != null)
                    + ", forceNeowBlessing=" + field(settings, "forceNeowBlessing")
                    + ", startingRelics=" + itemIDs(field(settings, "startingRelics"), "relicID")
                    + ", globalRelics=" + itemIDs(staticField("spireTogether.util.SpireVariables", "globalRelics"), "relicID")
                    + ", startingCards=" + count(field(settings, "startingCards"))
                    + ", startingPotions=" + count(field(settings, "startingPotions"))
                    + ", startingBlights=" + count(field(settings, "startingBlights")));
        } catch (RuntimeException | LinkageError e) { info("settings diagnostic unavailable: " + e.getClass().getName()); }
    }

    private static String snapshot() {
        AbstractRoom room = currentRoom();
        AbstractEvent event = room == null ? null : room.event;
        StringBuilder out = new StringBuilder(1024);
        out.append("queue{").append(StartingRelicQueue.diagnosticState()).append('}')
                .append(", connected=").append(staticField("spireTogether.SpireTogetherMod", "isConnected"))
                .append(", giveRewards=").append(staticField("spireTogether.patches.StartingItemsPatches", "giveRewards"))
                .append(", player=").append(type(AbstractDungeon.player))
                .append(", act/floor=").append(AbstractDungeon.actNum).append('/').append(AbstractDungeon.floorNum)
                .append(", room=").append(type(room)).append(", phase=").append(room == null ? null : room.phase)
                .append(", event=").append(type(event)).append(", actualStep=").append(field(event, "screenNum"))
                .append(", baseStep=").append(declaredField(AbstractEvent.class, event, "screenNum"))
                .append(", pickCard=").append(field(event, "pickCard"))
                .append(", setPhaseToEvent=").append(field(event, "setPhaseToEvent"))
                .append(", eventFocus=").append(event == null ? null : event.hasFocus)
                .append(", waitForInput=").append(RoomEventDialog.waitForInput)
                .append(", screen=").append(AbstractDungeon.screen).append(", previous=").append(AbstractDungeon.previousScreen)
                .append(", up=").append(AbstractDungeon.isScreenUp)
                .append(", fading=").append(AbstractDungeon.isFadingIn).append('/').append(AbstractDungeon.isFadingOut)
                .append(", popup=").append(CardCrawlGame.isPopupOpen)
                .append(", gridSelected=").append(AbstractDungeon.gridSelectScreen == null ? -1 : AbstractDungeon.gridSelectScreen.selectedCards.size())
                .append(", gridTargetSize=").append(AbstractDungeon.gridSelectScreen == null || AbstractDungeon.gridSelectScreen.targetGroup == null
                        ? -1 : AbstractDungeon.gridSelectScreen.targetGroup.group.size())
                .append(", loadingSave=").append(CardCrawlGame.loadingSave)
                .append(", choseNeow=").append(CardCrawlGame.saveFile == null ? null : CardCrawlGame.saveFile.chose_neow_reward)
                .append(", networkStatus=").append(staticField("spireTogether.util.SpireVariables", "currGameStatus"))
                .append(", networkScreen=").append(type(staticField("spireTogether.screens.ScreenManager", "screen")))
                .append(", networkOverlay=").append(type(staticField("spireTogether.screens.ScreenManager", "overlay")))
                .append(", waitingForServer=").append(staticField("spireTogether.patches.network.RoomEntryPatch", "waitingForServerResponse"));
        if (AbstractDungeon.actionManager == null) out.append(", actionManager=null");
        else out.append(", actionPhase=").append(AbstractDungeon.actionManager.phase)
                .append(", currentAction=").append(type(AbstractDungeon.actionManager.currentAction))
                .append(", actions=").append(actionNames(AbstractDungeon.actionManager.actions));
        out.append(", ownedRelics=").append(relics())
                .append(", effectsQueue=").append(effects(AbstractDungeon.effectsQueue))
                .append(", effectList=").append(effects(AbstractDungeon.effectList))
                .append(", topQueue=").append(effects(AbstractDungeon.topLevelEffectsQueue))
                .append(", topEffects=").append(effects(AbstractDungeon.topLevelEffects));
        return out.toString();
    }

    private static String relics() {
        if (AbstractDungeon.player == null) return "null";
        StringBuilder out = new StringBuilder("[");
        int i = 0;
        for (AbstractRelic relic : AbstractDungeon.player.relics) {
            if (i++ >= 24) { out.append("..."); break; }
            if (relic == null) { out.append("null;"); continue; }
            out.append(relic.relicId).append("{done=").append(relic.isDone)
                    .append(",counter=").append(relic.counter);
            if (relic instanceof wizardrobe.relics.HolePuncher)
                out.append(",hasChoices=").append(field(relic, "choices") != null);
            if ("Guardian:GemstoneGun".equals(relic.relicId))
                out.append(",gem1=").append(field(relic, "myGemOne"))
                        .append(",gem2=").append(field(relic, "myGemTwo"))
                        .append(",gem3=").append(field(relic, "myGemThree"))
                        .append(",numPicked=").append(field(relic, "numPicked"))
                        .append(",cardSelected=").append(field(relic, "cardSelected"))
                        .append(",allDone=").append(field(relic, "allDone"));
            out.append("};");
        }
        return out.append("] total=").append(AbstractDungeon.player.relics.size()).toString();
    }

    private static String actionNames(List<AbstractGameAction> actions) {
        if (actions == null) return "null";
        StringBuilder out = new StringBuilder("[");
        int i = 0;
        for (AbstractGameAction action : actions) {
            if (i++ >= 12) { out.append("..."); break; }
            out.append(type(action)).append(';');
        }
        return out.append("] total=").append(actions.size()).toString();
    }

    private static String effects(List<AbstractGameEffect> effects) {
        if (effects == null) return "null";
        StringBuilder out = new StringBuilder("[");
        int i = 0;
        for (AbstractGameEffect effect : effects) {
            if (i++ >= 12) { out.append("..."); break; }
            out.append(type(effect));
            if (effect != null) out.append("{done=").append(effect.isDone).append(",duration=").append(effect.duration).append('}');
            out.append(';');
        }
        return out.append("] total=").append(effects.size()).toString();
    }

    private static String itemIDs(Object value, String idField) {
        if (!(value instanceof List<?>)) return value == null ? "null" : "unavailable";
        List<?> items = (List<?>) value;
        StringBuilder out = new StringBuilder("[");
        int i = 0;
        for (Object item : items) {
            if (i++ >= 40) { out.append("..."); break; }
            out.append(field(item, idField)).append(';');
        }
        return out.append("] total=").append(items.size()).toString();
    }

    private static int count(Object value) { return value instanceof List<?> ? ((List<?>) value).size() : -1; }
    private static String type(Object value) { return value == null ? "null" : value.getClass().getName(); }
    private static AbstractRoom currentRoom() {
        return AbstractDungeon.currMapNode == null ? null : AbstractDungeon.getCurrRoom();
    }

    private static Object staticField(String name, String member) {
        if (!Loader.isModLoaded("spireTogether")) return null;
        try {
            Class<?> type = Class.forName(name, false, StartingQueueDiagnostics.class.getClassLoader());
            return declaredField(type, null, member);
        } catch (ClassNotFoundException | RuntimeException | LinkageError e) { return "unavailable"; }
    }

    private static Object field(Object instance, String member) {
        if (instance == null) return null;
        for (Class<?> type = instance.getClass(); type != null; type = type.getSuperclass()) {
            try {
                Field field = type.getDeclaredField(member);
                field.setAccessible(true);
                return field.get(instance);
            } catch (NoSuchFieldException e) { /* try superclass; do not write any field */ }
            catch (IllegalAccessException | RuntimeException | LinkageError e) { return "unavailable"; }
        }
        return "unavailable";
    }

    private static Object declaredField(Class<?> type, Object instance, String member) {
        try {
            if (instance == null && type == AbstractEvent.class) return null;
            Field field = type.getDeclaredField(member);
            field.setAccessible(true);
            return field.get(instance);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) { return "unavailable"; }
    }
}
