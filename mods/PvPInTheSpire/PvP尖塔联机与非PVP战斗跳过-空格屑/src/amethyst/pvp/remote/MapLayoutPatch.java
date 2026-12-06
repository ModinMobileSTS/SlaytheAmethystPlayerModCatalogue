package amethyst.pvp.remote;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.map.MapRoomNode;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.rooms.EventRoom;
import com.megacrit.cardcrawl.rooms.RestRoom;
import com.megacrit.cardcrawl.rooms.ShopRoom;
import com.megacrit.cardcrawl.rooms.TreasureRoom;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import pvp_in_the_spire.dungeon.FakeEnding;

/**
 * Rebuilds the map of the second and later PvP acts with the room layout of the first act.
 *
 * <p>{@code FakeEnding.generateMapV2} always builds the same row/column skeleton, but the actual
 * room of every node is drawn from {@code MapDescription.getRandomRoomType()}, which consumes the
 * shared {@code cardRng}. Because that RNG keeps advancing between acts, the same coordinates can
 * hold a shop in act one and an event room in act two, and the cross links between columns are
 * randomised the same way. Players reported that later acts behave differently from the first one
 * (more event rooms, vanilla fights inside those events, crash), so the first act map is recorded
 * once per run and replayed for every following act.
 *
 * <p>Only the four map room types (shop / rest / treasure / event) are recorded; the boss and
 * victory nodes are created identically by {@code MapDescription.generateMap()} every time and are
 * never touched.
 */
@SpirePatch2(clz = FakeEnding.class, method = "generateMapV2", paramtypez = {})
public class MapLayoutPatch {

    private static final int SHOP = 1;
    private static final int REST = 2;
    private static final int TREASURE = 3;
    private static final int EVENT = 4;

    private static Map<String, Integer> firstActLayout = null;
    private static Long firstActSeed = null;

    @SpirePostfixPatch
    public static void postfix(FakeEnding __instance) {
        try {
            ArrayList<ArrayList<MapRoomNode>> map = AbstractDungeon.map;
            if (map == null || map.isEmpty()) {
                return;
            }
            Long seed = Settings.seed;
            boolean recordLayout = AbstractDungeon.actNum <= 1
                    || firstActLayout == null
                    || firstActSeed == null
                    || !firstActSeed.equals(seed);
            if (recordLayout) {
                firstActLayout = record(map);
                firstActSeed = seed;
                RemoteSupport.log("recorded the first act map layout ("
                        + firstActLayout.size() + " rooms)");
                return;
            }
            int changed = apply(map, firstActLayout);
            RemoteSupport.log("act " + AbstractDungeon.actNum
                    + " now uses the first act map layout (" + changed + " rooms rebuilt)");
        } catch (Throwable t) {
            RemoteSupport.log("mirroring the first act map failed: " + t);
        }
    }

    private static Map<String, Integer> record(ArrayList<ArrayList<MapRoomNode>> map) {
        Map<String, Integer> layout = new HashMap<String, Integer>();
        for (ArrayList<MapRoomNode> row : map) {
            if (row == null) {
                continue;
            }
            for (MapRoomNode node : row) {
                if (node == null || node.room == null) {
                    continue;
                }
                int code = codeOf(node.room);
                if (code == 0) {
                    continue;
                }
                layout.put(key(node), Integer.valueOf(code));
            }
        }
        return layout;
    }

    private static int apply(ArrayList<ArrayList<MapRoomNode>> map, Map<String, Integer> layout) {
        int changed = 0;
        for (ArrayList<MapRoomNode> row : map) {
            if (row == null) {
                continue;
            }
            for (MapRoomNode node : row) {
                if (node == null || node.room == null) {
                    continue;
                }
                Integer wanted = layout.get(key(node));
                if (wanted == null) {
                    continue;
                }
                if (codeOf(node.room) == wanted.intValue()) {
                    continue;
                }
                AbstractRoom replacement = create(wanted.intValue());
                if (replacement == null) {
                    continue;
                }
                node.room = replacement;
                ++changed;
            }
        }
        return changed;
    }

    private static String key(MapRoomNode node) {
        return node.x + ":" + node.y;
    }

    private static int codeOf(AbstractRoom room) {
        if (room instanceof ShopRoom) {
            return SHOP;
        }
        if (room instanceof RestRoom) {
            return REST;
        }
        if (room instanceof TreasureRoom) {
            return TREASURE;
        }
        if (room instanceof EventRoom) {
            return EVENT;
        }
        return 0;
    }

    private static AbstractRoom create(int code) {
        switch (code) {
            case SHOP:
                return new ShopRoom();
            case REST:
                return new RestRoom();
            case TREASURE:
                return new TreasureRoom();
            case EVENT:
                return new EventRoom();
            default:
                return null;
        }
    }
}
