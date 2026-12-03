package wizardrobe;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import guardian.cards.AbstractGuardianCard;
import guardian.relics.GemstoneGun;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

/** Owns only queued/repair grids. Native generation, selection, and gem RNG are retained. */
public final class GunSelectionSafety {
    private static final String[] GEMS = {"myGemOne", "myGemTwo", "myGemThree"};
    private static final Map<GemstoneGun, State> states = new WeakHashMap<GemstoneGun, State>();
    private static final Method OPEN;
    static {
        try { OPEN = GemstoneGun.class.getDeclaredMethod("openScreen"); OPEN.setAccessible(true); }
        catch (ReflectiveOperationException e) { throw new ExceptionInInitializerError(e); }
    }
    private GunSelectionSafety() { }
    private static final class State {
        CardGroup group;
        boolean suppress, oldSelected, warned;
    }
    public static void reset() { states.clear(); }
    public static void manage(GemstoneGun gun) { if (!states.containsKey(gun)) states.put(gun, new State()); }
    public static boolean managed(GemstoneGun gun) { return states.containsKey(gun); }
    public static Object get(GemstoneGun gun, String name) {
        try { Field f = GemstoneGun.class.getDeclaredField(name); f.setAccessible(true); return f.get(gun); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }
    public static void set(GemstoneGun gun, String name, Object value) {
        try { Field f = GemstoneGun.class.getDeclaredField(name); f.setAccessible(true); f.set(gun, value); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }
    public static boolean validGem(Object value) {
        if (!(value instanceof String) || ((String) value).isEmpty()) return false;
        AbstractCard card = CardLibrary.getCard((String) value);
        return card instanceof AbstractGuardianCard && ((AbstractGuardianCard) card).thisGemsType != null;
    }
    private static int missing(GemstoneGun gun) {
        for (int i = 0; i < 3; i++) if (!validGem(get(gun, GEMS[i]))) return i;
        return -1;
    }
    public static boolean configured(GemstoneGun gun) { return missing(gun) < 0; }

    public static void beforeEquip(GemstoneGun gun) {
        // Only queued opening grants are delayed; normal pickups keep the original onEquip.
        if (StartingRelicQueue.isActive(gun)) {
            manage(gun);
            set(gun, "numPicked", 0);
            set(gun, "allDone", false);
            for (String field : GEMS) set(gun, field, null);
        }
    }
    /** false means all saved slots are already valid: native update must not ask a fourth choice. */
    public static boolean beforeOpen(GemstoneGun gun) {
        if (!managed(gun)) return true;
        int next = missing(gun);
        if (next < 0) {
            set(gun, "numPicked", 3);
            set(gun, "allDone", true);
            set(gun, "cardSelected", true);
            return false;
        }
        set(gun, "numPicked", next); // reselect only missing slots, preserve every valid saved choice
        return true;
    }
    public static void afterOpen(GemstoneGun gun) {
        State state = states.get(gun);
        if (state != null && !configured(gun)) state.group = AbstractDungeon.gridSelectScreen.targetGroup;
    }
    public static void beforeUpdate(GemstoneGun gun) {
        State state = states.get(gun);
        if (state == null) return;
        state.oldSelected = Boolean.TRUE.equals(get(gun, "cardSelected"));
        boolean own = AbstractDungeon.player != null && AbstractDungeon.player.relics.contains(gun) && ownsSelection(gun);
        if (!state.oldSelected && (!own || AbstractDungeon.gridSelectScreen.selectedCards.size() != 1
                || !state.group.contains(AbstractDungeon.gridSelectScreen.selectedCards.get(0))
                || !validGem(AbstractDungeon.gridSelectScreen.selectedCards.get(0).cardID))) {
            // Run CustomRelic.update (animation/UI); prevent native consumption of another grid.
            state.suppress = true;
            set(gun, "cardSelected", true);
        }
    }
    public static void afterUpdate(GemstoneGun gun) {
        State state = states.get(gun);
        if (state == null) return;
        if (state.suppress) { set(gun, "cardSelected", state.oldSelected); state.suppress = false; }
    }
    public static boolean ownsSelection(GemstoneGun gun) {
        State state = states.get(gun);
        return state != null && state.group != null && AbstractDungeon.gridSelectScreen != null
                && AbstractDungeon.gridSelectScreen.targetGroup == state.group;
    }
    public static boolean ownsAnyGrid() {
        if (AbstractDungeon.player == null) return false;
        for (AbstractRelic r : AbstractDungeon.player.relics)
            if (r instanceof GemstoneGun && ownsSelection((GemstoneGun) r)
                    && !Boolean.TRUE.equals(get((GemstoneGun) r, "cardSelected"))) return true;
        return false;
    }
    public static boolean battleAllowed(GemstoneGun gun) {
        if (configured(gun)) return true;
        manage(gun);
        State state = states.get(gun);
        if (!state.warned) {
            state.warned = true;
            System.err.println("[wizardrobe] 宝石枪宝石数据未完成：本场不生成宝石枪牌，下个安全非战斗界面补选；不随机填充。");
        }
        return false;
    }
    public static void load(GemstoneGun gun, ArrayList<?> values) {
        for (int i = 0; i < 3; i++) {
            Object value = values != null && i < values.size() ? values.get(i) : null;
            set(gun, GEMS[i], validGem(value) ? value : null);
        }
        set(gun, "cardSelected", true);
        set(gun, "allDone", configured(gun));
        set(gun, "numPicked", configured(gun) ? 3 : missing(gun));
        if (!configured(gun)) manage(gun);
    }
    public static void tick() {
        if (AbstractDungeon.player == null || AbstractDungeon.currMapNode == null || !StartingRelicQueue.idle()) return;
        AbstractRoom room = AbstractDungeon.getCurrRoom();
        if (room == null || room.phase == AbstractRoom.RoomPhase.COMBAT) return;
        for (AbstractRelic r : AbstractDungeon.player.relics) {
            if (!(r instanceof GemstoneGun) || !r.isDone || !StartingRelicQueue.mayStart(r)) continue;
            GemstoneGun gun = (GemstoneGun) r;
            if (configured(gun)) continue;
            manage(gun); // also recover an owned legacy gun whose original grid was lost
            set(gun, "cardSelected", true);
            try { OPEN.invoke(gun); }
            catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot resume gem selection", e); }
            return;
        }
    }
}
