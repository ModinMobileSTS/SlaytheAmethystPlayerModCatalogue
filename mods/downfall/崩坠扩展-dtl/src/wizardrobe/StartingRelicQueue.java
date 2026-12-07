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
    // This receipt survives queue drain. An empty queue alone cannot distinguish
    // "not captured yet" from "already delivered before saving in Neow".
    private static boolean capturedBatch;
    private static boolean dialogueReady;
    private static boolean loadedSnapshot;
    private static boolean legacySnapshot;
    private static boolean checkpointNeeded;
    private static java.util.Map<String, Integer> legacyOwned;
    private static int blockedFrames;

    /** Read-only diagnostic view; does not call onSave, idle, tick, or any interaction callback. */
    static String diagnosticState() {
        return "stage=" + (failed ? "failed" : AbstractDungeon.player == null ? "no-player"
                : AbstractDungeon.currMapNode == null ? "no-room"
                : owner != null && owner != AbstractDungeon.player ? "owner-mismatch"
                : !dialogueReady ? "await-dialogue" : pending.isEmpty() ? "empty" : "await-idle-or-interaction")
                + ", remaining=" + pending.size() + ", capturedBatch=" + capturedBatch
                + ", dialogueReady=" + dialogueReady + ", capturing=" + capturing
                + ", loadedSnapshot=" + loadedSnapshot + ", legacySnapshot=" + legacySnapshot
                + ", ownerMatches=" + (owner == null ? "unset" : owner == AbstractDungeon.player)
                + ", activeID=" + activeID + ", activePresent=" + (active != null)
                + ", activeDone=" + (active == null ? "null" : active.isDone)
                + ", activeOwned=" + (active != null && AbstractDungeon.player != null
                    && AbstractDungeon.player.relics.contains(active))
                + ", activeSlot=" + activeSlot + ", issued=" + issued + ", resumeEquip=" + resumeEquip
                + ", sawRewards=" + sawRewards + ", deferredMap=" + deferredMap
                + ", checkpointNeeded=" + checkpointNeeded + ", idleFrames=" + idleFrames
                + ", blockedFrames=" + blockedFrames + ", failed=" + failed;
    }

    /** Called only by the Neow button hook, before the native leave/map request. */
    public static void neowClick(boolean finalDialogue) {
        if (!connected() || AbstractDungeon.player == null || AbstractDungeon.currMapNode == null
                || !(AbstractDungeon.getCurrRoom() instanceof com.megacrit.cardcrawl.neow.NeowRoom)
                || AbstractDungeon.actNum > 1 || AbstractDungeon.floorNum > 1) return;
        if (loadedSnapshot && !capturedBatch && CardCrawlGame.saveFile != null
                && CardCrawlGame.saveFile.chose_neow_reward) recoverLegacyRelics();
        if (finalDialogue) neowReady();
    }

    /** Native dialogue has reached its final (99) state; no Neow reward is auto-chosen. */
    public static void neowReady() {
        if (!connected() || dialogueReady) return;
        dialogueReady = true;
        checkpointNeeded = true;
        StartingQueueDiagnostics.event("starting queue armed by Neow dialogue");
    }

    private static java.util.Map<String, Integer> ownedCounts() {
        java.util.Map<String, Integer> result = new java.util.HashMap<String, Integer>();
        for (AbstractRelic relic : AbstractDungeon.player.relics) {
            Integer n = result.get(relic.relicId);
            result.put(relic.relicId, n == null ? 1 : n + 1);
        }
        return result;
    }

    private static String networkID(Object network) throws ReflectiveOperationException {
        Class<?> type = network.getClass();
        while (type != null && !"spireTogether.network.objects.items.NetworkRelic".equals(type.getName()))
            type = type.getSuperclass();
        if (type == null) return null;
        java.lang.reflect.Field field = type.getDeclaredField("relicID");
        field.setAccessible(true);
        return (String) field.get(network);
    }

    private static boolean consumeOwned(Object network, java.util.Map<String, Integer> counts) {
        if (counts == null) return false;
        try {
            String id = networkID(network);
            Integer n = counts.get(id);
            if (n == null || n == 0) return false;
            counts.put(id, n - 1);
            return true;
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot reconcile legacy starting relic", e); }
    }

    /** Older saves have no durable receipt. Recover ONLY missing relics, never replay
     * GiveRewards (which would also duplicate cards, potions and blights). */
    private static void recoverLegacyRelics() {
        try {
            Object data = Class.forName("spireTogether.network.P2P.P2PManager").getField("data").get(null);
            if (data == null) return; // reconnect has not restored settings yet
            Object settings = data.getClass().getField("settings").get(data);
            if (settings == null) return;
            java.util.Map<String, Integer> counts = ownedCounts();
            java.util.Set<String> known = new java.util.HashSet<String>(counts.keySet());
            ArrayList<String> recovered = new ArrayList<String>();
            for (Object item : (java.util.List<?>) settings.getClass().getField("startingRelics").get(settings)) {
                if (item == null) continue;
                String id = networkID(item);
                if (!consumeOwned(item, counts)) recovered.add(encode(item));
                known.add(id);
            }
            Object globals = Class.forName("spireTogether.util.SpireVariables").getField("globalRelics").get(null);
            if (globals instanceof java.util.List<?>) for (Object item : (java.util.List<?>) globals) {
                if (item == null) continue;
                String id = networkID(item);
                if (known.add(id)) recovered.add(encode(item));
            }
            owner = AbstractDungeon.player;
            pending.addAll(recovered);
            capturedBatch = true;
            checkpointNeeded = true;
            StartingQueueDiagnostics.event("reconciled legacy Neow save, missing relics=" + recovered.size());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot recover legacy starting relic settings", e);
        }
    }

    private static void checkpoint(AbstractRoom room) {
        if (!checkpointNeeded || !dialogueReady || CardCrawlGame.dungeon == null
                || !(room instanceof com.megacrit.cardcrawl.neow.NeowRoom)) return;
        checkpointNeeded = false;
        com.megacrit.cardcrawl.helpers.SaveHelper.saveIfAppropriate(
                com.megacrit.cardcrawl.saveAndContinue.SaveFile.SaveType.POST_NEOW);
        StartingQueueDiagnostics.event("saved starting queue checkpoint, remaining=" + pending.size());
    }

    public static boolean deferMap(boolean dismissable) {
        StartingQueueDiagnostics.mapAttempt(dismissable);
        // A very early leave can arrive before Neow.update's GiveRewards postfix.
        // An empty pending list is not proof that the starting batch has been captured.
        if (!busy() && !awaitingBatch()) return false;
        // ProceedButton can close the optional opening potion reward screen directly,
        // without dispatching another Neow button. It sets COMPLETE before opening map.
        if (AbstractDungeon.currMapNode != null
                && AbstractDungeon.getCurrRoom() instanceof com.megacrit.cardcrawl.neow.NeowRoom
                && AbstractDungeon.getCurrRoom().phase == AbstractRoom.RoomPhase.COMPLETE) neowReady();
        deferredMap = true;
        deferredDismissable = dismissable;
        StartingQueueDiagnostics.event("starting queue deferred map request");
        return true;
    }

    private static boolean awaitingBatch() {
        if (capturedBatch || !connected() || AbstractDungeon.player == null
                || AbstractDungeon.currMapNode == null || AbstractDungeon.actNum > 1
                || AbstractDungeon.floorNum > 1
                || !(AbstractDungeon.getCurrRoom() instanceof com.megacrit.cardcrawl.neow.NeowRoom)) return false;
        try {
            return Class.forName("spireTogether.patches.StartingItemsPatches")
                    .getField("giveRewards").getBoolean(null);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    private static void releaseMap() {
        if (!deferredMap || capturing || awaitingBatch()) return;
        boolean dismissable = deferredDismissable;
        deferredMap = false;
        if (AbstractDungeon.previousScreen == AbstractDungeon.CurrentScreen.COMBAT_REWARD)
            AbstractDungeon.previousScreen = null;
        // The leave prefix intentionally did not execute AbstractEvent.openMap.
        // Apply its phase transition only now, after every interaction has finished.
        if (AbstractDungeon.currMapNode != null
                && AbstractDungeon.getCurrRoom() instanceof com.megacrit.cardcrawl.neow.NeowRoom)
            AbstractDungeon.getCurrRoom().phase = AbstractRoom.RoomPhase.COMPLETE;
        StartingQueueDiagnostics.event("starting queue releasing deferred map");
        AbstractDungeon.dungeonMapScreen.open(dismissable);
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

    /** GiveRewards may be invoked again by a reconstructed NeowEvent(false). */
    public static boolean skipRepeatedBatch() {
        StartingQueueDiagnostics.event("GiveRewards entered / receipt check");
        StartingQueueDiagnostics.settings();
        if (!connected()) return false;
        if (loadedSnapshot && !capturedBatch && CardCrawlGame.saveFile != null
                && CardCrawlGame.saveFile.chose_neow_reward) recoverLegacyRelics();
        if (!capturedBatch) return false;
        try {
            Class.forName("spireTogether.patches.StartingItemsPatches").getField("giveRewards").setBoolean(null, false);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
        StartingQueueDiagnostics.event("suppressed repeated Neow starting batch");
        return true;
    }

    public static void beginCapture() {
        if (owner != null && owner != AbstractDungeon.player) reset();
        capturing = connected() && AbstractDungeon.player != null;
        if (capturing) {
            owner = AbstractDungeon.player;
            legacyOwned = loadedSnapshot && legacySnapshot && !capturedBatch ? ownedCounts() : null;
        }
        StartingQueueDiagnostics.event("GiveRewards beginCapture");
    }

    public static void endCapture() {
        if (capturing) { capturedBatch = true; checkpointNeeded = true; }
        capturing = false;
        legacyOwned = null;
        StartingQueueDiagnostics.event("GiveRewards endCapture (finally callback)");
    }

    public static boolean capture(Object item) {
        if (!capturing || item == null) return false;
        Class<?> c = item.getClass();
        while (c != null && !"spireTogether.network.objects.items.NetworkRelic".equals(c.getName())) c = c.getSuperclass();
        if (c == null) return false;
        if (consumeOwned(item, legacyOwned)) {
            StartingQueueDiagnostics.captured(item, "legacy-already-owned");
            return true;
        }
        pending.add(encode(item));
        idleFrames = 0;
        StartingQueueDiagnostics.captured(item, "queued #" + pending.size());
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
        if (failed || AbstractDungeon.player == null || AbstractDungeon.currMapNode == null) return;
        if (owner == null) owner = AbstractDungeon.player;
        if (owner != AbstractDungeon.player) { reset(); return; }
        if (!connected()) return; // keep saved pending entries for reconnect, never grant them offline
        AbstractRoom room = AbstractDungeon.getCurrRoom();
        if (room == null || room.phase == AbstractRoom.RoomPhase.COMBAT || !dialogueReady) return;
        if (pending.isEmpty()) {
            if (idle() && !capturing && !awaitingBatch()) {
                checkpoint(room);
                releaseMap();
            }
            return;
        }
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
        if (!idle()) {
            idleFrames = 0;
            // EVENT never ticks GameActionManager. StartingItems queues AddCardToDeckAction,
            // so waiting for an empty action list without advancing it is another deadlock.
            // Only the final Neow dialogue is allowed to pump it; never touch other rooms.
            if (room instanceof com.megacrit.cardcrawl.neow.NeowRoom
                    && room.phase == AbstractRoom.RoomPhase.EVENT && basicIdle()
                    && AbstractDungeon.actionManager != null
                    && (AbstractDungeon.actionManager.currentAction != null || !AbstractDungeon.actionManager.actions.isEmpty()))
                AbstractDungeon.actionManager.update();
            if (++blockedFrames == 600) {
                blockedFrames = 0;
                StartingQueueDiagnostics.event("starting queue waiting (600 blocked frames)");
            }
            return;
        }
        blockedFrames = 0;
        checkpoint(room);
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
            StartingQueueDiagnostics.event("finished starting relic " + active.relicId);
            pending.remove(0);
            active = null;
            issued = false;
            activeID = null;
            activeSlot = -1;
            checkpointNeeded = true;
            checkpoint(room);
            if (pending.isEmpty()) {
                releaseMap();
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
            StartingQueueDiagnostics.event("granting starting relic " + relic.relicId);
            room.spawnRelicAndObtain(Settings.WIDTH / 2f, Settings.HEIGHT / 2f, relic);
            // Vanilla merges duplicate Circlets without adding the newly constructed instance.
            if ("Circlet".equals(relic.relicId) && !owner.relics.contains(relic)) {
                active = owner.getRelic("Circlet");
                activeSlot = owner.relics.indexOf(active);
                resumeEquip = false;
            }
        } catch (ReflectiveOperationException | IOException | ClassCastException e) {
            failed = true;
            StartingQueueDiagnostics.event("starting relic queue failed: " + e.getClass().getName());
            throw new IllegalStateException("Starting relic queue failed; pending data retained, no next relic granted", e);
        }
    }

    private static boolean basicIdle() {
        return !AbstractDungeon.isScreenUp && AbstractDungeon.screen == AbstractDungeon.CurrentScreen.NONE
                && !AbstractDungeon.isFadingIn && !AbstractDungeon.isFadingOut && !CardCrawlGame.isPopupOpen
                && AbstractDungeon.gridSelectScreen != null && AbstractDungeon.gridSelectScreen.selectedCards.isEmpty()
                && (AbstractDungeon.player == null || AbstractDungeon.player.relicsDoneAnimating());
    }

    public static boolean idle() {
        return basicIdle()
                && (AbstractDungeon.actionManager == null || AbstractDungeon.actionManager.currentAction == null
                    && AbstractDungeon.actionManager.actions.isEmpty())
                && settled(AbstractDungeon.effectsQueue) && settled(AbstractDungeon.effectList)
                && settled(AbstractDungeon.topLevelEffectsQueue) && settled(AbstractDungeon.topLevelEffects);
    }

    private static boolean settled(java.util.List<?> effects) {
        for (Object effect : effects) {
            if (effect instanceof com.megacrit.cardcrawl.vfx.AbstractGameEffect
                    && ((com.megacrit.cardcrawl.vfx.AbstractGameEffect) effect).isDone) continue;
            // InfiniteSpeechBubble constructs a SEPARATE SpeechTextEffect and enqueues it.
            // Both are visual only. The text also lasts Float.MAX_VALUE until dismiss(),
            // so exempting just the bubble deadlocks Neow before the first relic is issued.
            // Do not dismiss/clear either effect: leave the event's dialogue intact.
            if (effect instanceof com.megacrit.cardcrawl.vfx.InfiniteSpeechBubble
                    || effect instanceof com.megacrit.cardcrawl.vfx.SpeechTextEffect) continue;
            // Neow's scene continuously regenerates these background fire/glare particles in
            // effectList. They are not reward effects and therefore must not hold the queue or
            // the deferred map open. Keep every other unfinished effect as a real barrier.
            if (isAmbientSceneEffect(effect)) continue;
            return false; // keep waiting for obtain/selection/other unfinished effects
        }
        return true;
    }

    private static boolean isAmbientSceneEffect(Object effect) {
        if (effect == null) return false;
        // Exact vanilla types verified in the failure logs and installed source, not the
        // whole scene package/renderBehind flag or mod subclasses with unknown callbacks.
        Class<?> type = effect.getClass();
        return type == com.megacrit.cardcrawl.vfx.scene.LightFlareLEffect.class
                || type == com.megacrit.cardcrawl.vfx.scene.LightFlareMEffect.class
                || type == com.megacrit.cardcrawl.vfx.scene.TorchParticleLEffect.class
                || type == com.megacrit.cardcrawl.vfx.scene.TorchParticleMEffect.class
                || type == com.megacrit.cardcrawl.vfx.scene.LightFlareSEffect.class
                || type == com.megacrit.cardcrawl.vfx.scene.TorchParticleSEffect.class;
    }

    public static void reset() {
        pending.clear(); owner = null; active = null; activeSlot = -1; activeID = null;
        capturing = false; issued = false; sawRewards = false; idleFrames = 0; failed = false;
        deferredMap = false; deferredDismissable = false; resumeEquip = false;
        capturedBatch = false; dialogueReady = false; loadedSnapshot = false; legacySnapshot = false;
        checkpointNeeded = false; legacyOwned = null; blockedFrames = 0;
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
        data.schemaVersion = 2;
        if (owner != null && owner != AbstractDungeon.player) return data;
        data.capturedBatch = capturedBatch;
        data.dialogueReady = dialogueReady;
        data.pending = new ArrayList<String>(pending);
        data.issued = issued; data.activeSlot = activeSlot; data.activeID = activeID; data.sawRewards = sawRewards;
        data.deferredMap = deferredMap; data.deferredDismissable = deferredDismissable;
        data.resumeEquip = resumeEquip || active != null && !active.isDone;
        return data;
    }
    @Override public void onLoad(SaveData data) {
        reset();
        loadedSnapshot = true;
        legacySnapshot = data == null || data.schemaVersion < 2;
        if (data == null || data.pending == null) {
            StartingQueueDiagnostics.event("starting queue onLoad without pending data");
            return;
        }
        pending.addAll(data.pending);
        capturedBatch = data.schemaVersion >= 2 ? data.capturedBatch : !pending.isEmpty();
        dialogueReady = data.schemaVersion >= 2 && data.dialogueReady;
        // A pending batch from 1.9.10 is authoritative. It must never be captured again.
        // Old saves without a receipt are reconciled against owned relics at Neow click.
        issued = data.issued && data.activeID != null;
        activeSlot = data.activeSlot; activeID = data.activeID; sawRewards = data.sawRewards;
        deferredMap = data.deferredMap; deferredDismissable = data.deferredDismissable;
        resumeEquip = data.resumeEquip;
        StartingQueueDiagnostics.event("starting queue onLoad schema=" + data.schemaVersion);
    }
    @Override public Type savedType() { return SaveData.class; }

    public static final class SaveData {
        public ArrayList<String> pending = new ArrayList<String>();
        public int schemaVersion;
        public boolean capturedBatch, dialogueReady;
        public boolean issued, sawRewards, deferredMap, deferredDismissable, resumeEquip;
        public int activeSlot = -1;
        public String activeID;
    }
}
