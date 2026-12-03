package wizardrobe;

import basemod.abstracts.CustomSavable;
import com.evacipated.cardcrawl.modthespire.Loader;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import guardian.relics.GemstoneGun;
import java.io.*;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Base64;
import wizardrobe.relics.HolePuncher;

/** Only captures NetworkRelic.Obtain calls made by StartingItemsPatches.GiveRewards. */
public final class StartingRelicQueue implements CustomSavable<StartingRelicQueue.SaveData> {
    public static final StartingRelicQueue INSTANCE = new StartingRelicQueue();
    private static final ArrayList<String> pending = new ArrayList<String>();
    private static AbstractPlayer owner;
    private static AbstractRelic active;
    private static int activeSlot = -1;
    private static String activeID;
    private static boolean capturing;
    private static boolean issued;
    private static boolean resumeEquip;
    private static boolean sawRewards;
    private static int idleFrames;
    private static boolean failed;
    private static boolean deferredMap;
    private static boolean deferredDismissable;

    public static boolean deferMap(boolean dismissable) {
        if (!busy()) return false;
        deferredMap = true;
        deferredDismissable = dismissable;
        return true;
    }

    private StartingRelicQueue() { }

    public static boolean connected() {
        if (!Loader.isModLoaded("spireTogether")) return false;
        try {
            return Class.forName("spireTogether.SpireTogetherMod").getField("isConnected").getBoolean(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot inspect installed Spire Together connection", e);
        }
    }

    public static void beginCapture() {
        if (owner != null && owner != AbstractDungeon.player) reset();
        capturing = connected() && AbstractDungeon.player != null;
        if (capturing) owner = AbstractDungeon.player;
    }

    public static void endCapture() { capturing = false; }

    public static boolean capture(Object item) {
        if (!capturing || item == null) return false;
        Class<?> c = item.getClass();
        while (c != null && !"spireTogether.network.objects.items.NetworkRelic".equals(c.getName())) c = c.getSuperclass();
        if (c == null) return false;
        pending.add(encode(item));
        idleFrames = 0;
        System.out.println("[wizardrobe] queued starting relic #" + pending.size());
        return true;
    }

    public static boolean hasQueuedRelic(String id) {
        if (!capturing || id == null) return false;
        try {
            for (String entry : pending) {
                Object network = decode(entry);
                Class<?> type = network.getClass();
                while (type != null && !"spireTogether.network.objects.items.NetworkRelic".equals(type.getName()))
                    type = type.getSuperclass();
                if (type == null) continue;
                java.lang.reflect.Field field = type.getDeclaredField("relicID");
                field.setAccessible(true);
                if (id.equals(field.get(network))) return true;
            }
            return false;
        } catch (ReflectiveOperationException | IOException e) {
            throw new IllegalStateException("Cannot check queued global relic duplicates", e);
        }
    }

    public static boolean busy() { return !pending.isEmpty() && (owner == null || owner == AbstractDungeon.player); }
    public static boolean isActive(AbstractRelic relic) { return busy() && active == relic; }
    public static boolean mayStart(AbstractRelic relic) { return !busy() || active == relic; }

    /** No timeout: a selection is never silently discarded to advance the queue. */
    public static void tick() {
        if (pending.isEmpty() || failed || AbstractDungeon.player == null || AbstractDungeon.currMapNode == null) return;
        if (owner == null) owner = AbstractDungeon.player;
        if (owner != AbstractDungeon.player) { reset(); return; }
        if (!connected()) return; // keep saved pending entries for reconnect, never grant them offline
        AbstractRoom room = AbstractDungeon.getCurrRoom();
        if (room == null || room.phase == AbstractRoom.RoomPhase.COMBAT) return;
        if (issued && active == null) {
            if (activeSlot >= 0 && activeSlot < owner.relics.size()
                    && activeID.equals(owner.relics.get(activeSlot).relicId)) {
                active = owner.relics.get(activeSlot);
                if (active instanceof GemstoneGun) GunSelectionSafety.manage((GemstoneGun) active);

            } else {
                // No owned relic was saved (e.g. save during its pickup animation): grant this entry once.
                issued = false;
            }
        }
        if (AbstractDungeon.screen == AbstractDungeon.CurrentScreen.COMBAT_REWARD
                || AbstractDungeon.screen == AbstractDungeon.CurrentScreen.CARD_REWARD) sawRewards = true;
        if (!idle()) { idleFrames = 0; return; }
        if (active != null && resumeEquip) {
            // Loading instantly obtains owned relics but does not replay a mid-flight onEquip.
            resumeEquip = false;
            active.onEquip();
            idleFrames = 0;
            return;
        }
        if (active != null) {
            if (!active.isDone || !owner.relics.contains(active)
                    || active instanceof HolePuncher && ((HolePuncher) active).hasPendingSelection()
                    || active instanceof GemstoneGun && !GunSelectionSafety.configured((GemstoneGun) active)) {
                idleFrames = 0;
                return;
            }
        }
        if (++idleFrames < 3) return; // allow close-screen callbacks and delayed effects to settle
        idleFrames = 0;
        if (sawRewards) {
            // The player has explicitly left the Neow reward UI. Do not let its skipped rows reopen
            // when a later relic closes GRID. Never clear an open reward screen.
            room.rewards.clear();
            AbstractDungeon.combatRewardScreen.rewards.clear();
            room.rewardTime = false;
            if (AbstractDungeon.previousScreen == AbstractDungeon.CurrentScreen.COMBAT_REWARD)
                AbstractDungeon.previousScreen = null;
            sawRewards = false;
        }
        if (active != null) {
            System.out.println("[wizardrobe] finished starting relic " + active.relicId);
            pending.remove(0);
            active = null;
            issued = false;
            activeID = null;
            activeSlot = -1;
            if (pending.isEmpty()) {
                if (deferredMap) {
                    deferredMap = false;
                    // A blocked ProceedButton may have left COMBAT_REWARD as previousScreen.
                    if (AbstractDungeon.previousScreen == AbstractDungeon.CurrentScreen.COMBAT_REWARD)
                        AbstractDungeon.previousScreen = null;
                    AbstractDungeon.dungeonMapScreen.open(deferredDismissable);
                }
                return;
            }
        }
        try {
            Object network = decode(pending.get(0));
            AbstractRelic relic = (AbstractRelic) network.getClass().getMethod("ToStandard").invoke(network);
            if (relic == null) throw new IllegalStateException("Starting relic could not be reconstructed");
            active = relic;
            resumeEquip = false;
            activeSlot = owner.relics.size();
            activeID = relic.relicId;
            issued = true;
            if (relic instanceof GemstoneGun) GunSelectionSafety.manage((GemstoneGun) relic);
            System.out.println("[wizardrobe] granting starting relic " + relic.relicId);
            room.spawnRelicAndObtain(Settings.WIDTH / 2f, Settings.HEIGHT / 2f, relic);
            // Vanilla merges duplicate Circlets without adding the newly constructed instance.
            if ("Circlet".equals(relic.relicId) && !owner.relics.contains(relic)) {
                active = owner.getRelic("Circlet");
                activeSlot = owner.relics.indexOf(active);
                resumeEquip = false;
            }
        } catch (ReflectiveOperationException | IOException | ClassCastException e) {
            failed = true;
            throw new IllegalStateException("Starting relic queue failed; pending data retained, no next relic granted", e);
        }
    }

    public static boolean idle() {
        return !AbstractDungeon.isScreenUp && AbstractDungeon.screen == AbstractDungeon.CurrentScreen.NONE
                && !AbstractDungeon.isFadingIn && !AbstractDungeon.isFadingOut && !CardCrawlGame.isPopupOpen
                && AbstractDungeon.gridSelectScreen != null && AbstractDungeon.gridSelectScreen.selectedCards.isEmpty()
                && (AbstractDungeon.player == null || AbstractDungeon.player.relicsDoneAnimating())
                && (AbstractDungeon.actionManager == null || AbstractDungeon.actionManager.currentAction == null
                    && AbstractDungeon.actionManager.actions.isEmpty())
                && settled(AbstractDungeon.effectsQueue) && settled(AbstractDungeon.effectList)
                && settled(AbstractDungeon.topLevelEffectsQueue) && settled(AbstractDungeon.topLevelEffects);
    }

    private static boolean settled(java.util.List<?> effects) {
        for (Object effect : effects) {
            // Neow's speech bubble lives until the player leaves; it is not a pending reward/selection.
            if (!(effect instanceof com.megacrit.cardcrawl.vfx.InfiniteSpeechBubble)) return false;
        }
        return true;
    }

    public static void reset() {
        pending.clear(); owner = null; active = null; activeSlot = -1; activeID = null;
        capturing = false; issued = false; sawRewards = false; idleFrames = 0; failed = false;
        deferredMap = false; deferredDismissable = false; resumeEquip = false;
    }

    private static String encode(Object object) {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (ObjectOutputStream out = new ObjectOutputStream(bytes)) { out.writeObject(object); }
            return Base64.getEncoder().encodeToString(bytes.toByteArray());
        } catch (IOException e) {
            throw new IllegalStateException("Cannot preserve queued starting relic", e);
        }
    }

    private static Object decode(String data) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(Base64.getDecoder().decode(data))) {
            @Override protected Class<?> resolveClass(ObjectStreamClass desc) throws IOException, ClassNotFoundException {
                return Class.forName(desc.getName(), false, StartingRelicQueue.class.getClassLoader());
            }
        }) { return in.readObject(); }
    }

    @Override public SaveData onSave() {
        SaveData data = new SaveData();
        if (!busy()) return data;
        data.pending = new ArrayList<String>(pending);
        data.issued = issued; data.activeSlot = activeSlot; data.activeID = activeID; data.sawRewards = sawRewards;
        data.deferredMap = deferredMap; data.deferredDismissable = deferredDismissable;
        data.resumeEquip = resumeEquip || active != null && !active.isDone;
        return data;
    }
    @Override public void onLoad(SaveData data) {
        reset();
        if (data == null || data.pending == null) return;
        pending.addAll(data.pending);
        issued = data.issued && data.activeID != null;
        activeSlot = data.activeSlot; activeID = data.activeID; sawRewards = data.sawRewards;
        deferredMap = data.deferredMap; deferredDismissable = data.deferredDismissable;
        resumeEquip = data.resumeEquip;
    }
    @Override public Type savedType() { return SaveData.class; }

    public static final class SaveData {
        public ArrayList<String> pending = new ArrayList<String>();
        public boolean issued, sawRewards, deferredMap, deferredDismissable, resumeEquip;
        public int activeSlot = -1;
        public String activeID;
    }
}
