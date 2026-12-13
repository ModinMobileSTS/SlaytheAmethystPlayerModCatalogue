package anniv8fix.patches;

import anniv8fix.SpireQuestsFixMod;
import basemod.ReflectionHacks;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.map.MapEdge;
import com.megacrit.cardcrawl.map.MapRoomNode;
import com.megacrit.cardcrawl.random.Random;
import com.megacrit.cardcrawl.rooms.RestRoom;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import spireQuests.quests.AbstractQuest;
import spireQuests.quests.jackrenoson.TreasureMapQuest;
import spireQuests.util.NodeUtil;

/**
 * Fixes the "藏宝图" (TreasureMapQuest) X marker.
 *
 * The quest stores the node it started from inside a hidden SaveNodeTracker, but markNodes() reads
 * the quest's own startX/startY fields. Those are re-initialised from AbstractDungeon.getCurrMapNode()
 * whenever the quest object is rebuilt while a save is loaded - at that point the dungeon does not
 * exist yet, so the origin falls back to (0, -1) and the mark is recalculated for a random campfire
 * of the act (or not placed at all). The saved origin is therefore copied back before the marks are
 * calculated, which restores exactly the same node as before quitting.
 */
public final class TreasureMapQuestPatches {

    private static final String SAVE_NODE_TRACKER =
            "spireQuests.quests.jackrenoson.TreasureMapQuest$SaveNodeTracker";

    @SpirePatch2(
            clz = TreasureMapQuest.class,
            method = "markNodes",
            paramtypez = { ArrayList.class, Random.class }
    )
    public static class RestoreStartNodePatch {
        @SpirePrefixPatch
        public static void prefix(TreasureMapQuest __instance) {
            try {
                restoreStartNode(__instance);
            } catch (Throwable t) {
                SpireQuestsFixMod.logger.warn("Could not restore the treasure map origin node", t);
            }
        }
    }

    private static void restoreStartNode(TreasureMapQuest quest) {
        if (quest.trackers == null) {
            return;
        }
        for (AbstractQuest.Tracker tracker : quest.trackers) {
            if (tracker == null || !SAVE_NODE_TRACKER.equals(tracker.getClass().getName())) {
                continue;
            }
            Object x = ReflectionHacks.getPrivate(tracker, tracker.getClass(), "startX");
            Object y = ReflectionHacks.getPrivate(tracker, tracker.getClass(), "startY");
            if (!(x instanceof Integer) || !(y instanceof Integer)) {
                return;
            }
            ReflectionHacks.setPrivate(quest, TreasureMapQuest.class, "startX", x);
            ReflectionHacks.setPrivate(quest, TreasureMapQuest.class, "startY", y);
            return;
        }
    }

    /**
     * The quest description promises a campfire "later in this act". When there is none reachable from
     * the current node the quest can never be completed and no X is drawn at all, so it is not offered.
     */
    @SpirePatch2(clz = TreasureMapQuest.class, method = "canSpawn", paramtypez = {})
    public static class RequireCampfireAheadPatch {
        @SpirePrefixPatch
        public static SpireReturn<Boolean> prefix() {
            try {
                if (!hasCampfireAhead()) {
                    SpireQuestsFixMod.logger.info("Treasure map quest skipped: no campfire left in this act.");
                    return SpireReturn.Return(false);
                }
            } catch (Throwable t) {
                SpireQuestsFixMod.logger.warn("Could not check campfires ahead for the treasure map quest", t);
            }
            return SpireReturn.Continue();
        }
    }

    private static boolean hasCampfireAhead() {
        if (AbstractDungeon.map == null || AbstractDungeon.map.isEmpty()) {
            return true;
        }
        MapRoomNode start = AbstractDungeon.currMapNode;
        if (start == null || start.y < 0) {
            // Unknown position (e.g. Neow): the whole act is still ahead of the player.
            return true;
        }
        ArrayList<MapRoomNode> queue = new ArrayList<>();
        Set<MapRoomNode> seen = new HashSet<>();
        queue.add(start);
        while (!queue.isEmpty()) {
            MapRoomNode current = queue.remove(0);
            if (current == null || !seen.add(current)) {
                continue;
            }
            if (current != start && current.getRoom() instanceof RestRoom) {
                return true;
            }
            for (MapEdge edge : current.getEdges()) {
                MapRoomNode next = NodeUtil.getNode(edge);
                if (next != null && !seen.contains(next)) {
                    queue.add(next);
                }
            }
        }
        return false;
    }
}
