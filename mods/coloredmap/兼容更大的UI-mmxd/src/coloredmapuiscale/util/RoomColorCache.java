package coloredmapuiscale.util;

import coloredmap.ColoredMap;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import java.util.HashMap;
import java.util.Map;

/**
 * Caches the resolved color per room type so rendering a map node costs a single
 * {@code sb.setColor(...)}.
 *
 * <p>Colored Map resolves its colors straight from the preference file on every call, and
 * {@code Prefs.getFloat} concatenates the key, then does two hash lookups, a {@code trim()} and a
 * float parse. With ~100 map nodes visible and 3-4 lookups per node that is hundreds of string
 * allocations and parses per frame. Colors are resolved once through Colored Map itself and then
 * reused; the cache is dropped whenever Colored Map's settings panel updates, which is the only
 * place where they can change.
 */
public final class RoomColorCache {
    private static final Map<String, Color> ICON_BY_SYMBOL = new HashMap<String, Color>();
    private static final Map<String, Color> OUTLINE_BY_SYMBOL = new HashMap<String, Color>();
    private static final Map<Class<?>, Color> ICON_BY_CLASS = new HashMap<Class<?>, Color>();
    private static final Map<Class<?>, Color> OUTLINE_BY_CLASS = new HashMap<Class<?>, Color>();
    private static boolean disabled = false;
    private static boolean loggedFailure = false;

    private RoomColorCache() {
    }

    /** Drops every cached color so the next rendered frame re-reads Colored Map's preferences. */
    public static void invalidate() {
        ICON_BY_SYMBOL.clear();
        OUTLINE_BY_SYMBOL.clear();
        ICON_BY_CLASS.clear();
        OUTLINE_BY_CLASS.clear();
    }

    public static void applyIcon(AbstractRoom room, SpriteBatch sb) {
        apply(room, sb, ICON_BY_SYMBOL, ICON_BY_CLASS, false);
    }

    public static void applyOutline(AbstractRoom room, SpriteBatch sb) {
        apply(room, sb, OUTLINE_BY_SYMBOL, OUTLINE_BY_CLASS, true);
    }

    private static void apply(AbstractRoom room, SpriteBatch sb, Map<String, Color> bySymbol, Map<Class<?>, Color> byClass, boolean outline) {
        if (disabled) {
            return;
        }

        // Rooms with a usable map symbol are cached per symbol; the rest are cached per class, which
        // is what Colored Map resolves through its reflection fallback.
        String symbol = symbolOf(room);
        Class<?> roomClass = room.getClass();

        Color cached = symbol != null ? bySymbol.get(symbol) : byClass.get(roomClass);
        if (cached != null) {
            sb.setColor(cached);
            return;
        }

        // Cache miss: let Colored Map apply the color, then snapshot what actually reached the batch.
        Color current = sb.getColor();
        float r = current.r;
        float g = current.g;
        float b = current.b;
        float a = current.a;
        if (!delegate(room, sb, outline)) {
            return;
        }
        Color applied = sb.getColor();
        if (applied.r == r && applied.g == g && applied.b == b && applied.a == a) {
            // Colored Map does not know this room and left the color alone; caching it would freeze
            // the vanilla color and break its hover/highlight states.
            return;
        }

        Color snapshot = new Color(applied);
        if (symbol != null) {
            bySymbol.put(symbol, snapshot);
        } else {
            byClass.put(roomClass, snapshot);
        }
    }

    private static boolean delegate(AbstractRoom room, SpriteBatch sb, boolean outline) {
        try {
            if (outline) {
                ColoredMap.setIconOutlineColor(room, sb);
            } else {
                ColoredMap.setIconColor(room, sb);
            }
            return true;
        } catch (Exception e) {
            disabled = true;
            if (!loggedFailure) {
                loggedFailure = true;
                System.out.println("[coloredmap-uiscale] Room icon coloring disabled after failure: " + e);
            }
            return false;
        }
    }

    private static String symbolOf(AbstractRoom room) {
        try {
            return room.getMapSymbol();
        } catch (Exception e) {
            return null;
        }
    }
}
