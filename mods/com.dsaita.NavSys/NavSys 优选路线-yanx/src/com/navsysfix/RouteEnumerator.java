package com.navsysfix;

import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.map.MapRoomNode;
import com.megacrit.cardcrawl.neow.NeowRoom;
import com.megacrit.cardcrawl.rooms.EmptyRoom;
import com.megacrit.cardcrawl.rooms.TreasureRoomBoss;

import java.util.ArrayList;
import java.util.List;

/**
 * Depth-first enumeration of every route ahead, starting where the player is.
 *
 * Replaces NavSys' own generator, which builds partial paths from
 * java.util.Collections.singletonList and later calls remove() on whatever
 * survived - an immutable singleton that survived makes that throw
 * UnsupportedOperationException and takes the map screen down.
 *
 * The start of the search is the whole point of this class now. Earlier versions
 * fell back to "the bottom floor" whenever the current node produced no route,
 * which happens the moment the player stands on the act's last floor (there is
 * nothing above it). The result was a full act-start route being drawn again for
 * the rest of the act, so the lines looked like they never followed the player.
 * The bottom floor is only used when the act really has not started yet
 * (firstRoomChosen is false); otherwise "nothing ahead" means "nothing to
 * suggest", and the map stays clean.
 */
public final class RouteEnumerator {

    private RouteEnumerator() {
    }

    /** Full routes ahead, including the node the player is standing on. */
    public static List<List<MapRoomNode>> enumerate() {
        List<List<MapRoomNode>> paths = new ArrayList<>();
        ArrayList<ArrayList<MapRoomNode>> map = AbstractDungeon.map;
        if (map == null || map.isEmpty()) {
            return paths;
        }
        int maxDepth = map.size() + 2;

        MapRoomNode start = startNode(map);
        if (start != null) {
            collect(start, new ArrayList<MapRoomNode>(), paths, map, maxDepth);
            if (hasRoute(paths)) {
                return paths;
            }
            paths.clear();
        }

        // The bottom floor is the start only while the act has not been started
        // (no room chosen yet). It is also used when the position the game
        // reports is not on this act's map at all - right after a boss the
        // current node is still the previous act's boss until the first room of
        // the new act is entered, and that node has no children here. Without
        // this the whole first map of every act had no suggestions at all.
        //
        // Once the act is under way, "no route from here" simply means the player
        // stands on the last floor: nothing is suggested then, because redrawing
        // the act-start route is what made the lines look frozen.
        if (start == null || !AbstractDungeon.firstRoomChosen) {
            ArrayList<MapRoomNode> firstRow = map.get(0);
            if (firstRow != null) {
                for (MapRoomNode node : firstRow) {
                    if (node == null) {
                        continue;
                    }
                    collect(node, new ArrayList<MapRoomNode>(), paths, map, maxDepth);
                }
            }
        }
        return paths;
    }

    /**
     * Where the remaining route starts, or null when the act has not started.
     *
     * AbstractDungeon.currMapNode is assigned on every room transition, so it is
     * the player's floor. It is still checked for the act-start rooms (Neow, the
     * empty start node, the previous act's boss) because those mean "no position
     * on this act's map yet". If the game ever reports no current node mid-act,
     * the deepest node already walked is used instead - that is the same floor.
     */
    public static MapRoomNode startNode() {
        ArrayList<ArrayList<MapRoomNode>> map = AbstractDungeon.map;
        if (map == null || map.isEmpty()) {
            return null;
        }
        return startNode(map);
    }

    private static MapRoomNode startNode(ArrayList<ArrayList<MapRoomNode>> map) {
        MapRoomNode current = AbstractDungeon.getCurrMapNode();
        if (current != null && !isActStartRoom(current) && belongsTo(map, current)) {
            return current;
        }
        if (!AbstractDungeon.firstRoomChosen) {
            return null;
        }
        return deepestWalked(map);
    }

    /**
     * True when the node is part of this act's map.
     *
     * Checked by identity, not by coordinates: a node of a previous act's map can
     * sit on the same (x, y). Right after a boss the current node is still the
     * previous act's boss, which no node of the new map lists as a parent, so
     * looking for its children found nothing and the suggestion disappeared.
     */
    private static boolean belongsTo(ArrayList<ArrayList<MapRoomNode>> map, MapRoomNode node) {
        for (ArrayList<MapRoomNode> row : map) {
            if (row == null) {
                continue;
            }
            for (MapRoomNode candidate : row) {
                if (candidate == node) {
                    return true;
                }
            }
        }
        return false;
    }

    /** The furthest floor the player has already been on. */
    private static MapRoomNode deepestWalked(ArrayList<ArrayList<MapRoomNode>> map) {
        MapRoomNode best = null;
        for (ArrayList<MapRoomNode> row : map) {
            if (row == null) {
                continue;
            }
            for (MapRoomNode node : row) {
                if (node == null || !node.taken) {
                    continue;
                }
                if (best == null || node.y > best.y) {
                    best = node;
                }
            }
        }
        return best;
    }

    /**
     * The routes NavSys used to hand to its panel: the current node stripped
     * off, and anything shorter than two nodes dropped.
     */
    public static List<List<MapRoomNode>> trimmed() {
        MapRoomNode current = AbstractDungeon.getCurrMapNode();
        List<List<MapRoomNode>> result = new ArrayList<>();
        for (List<MapRoomNode> path : enumerate()) {
            List<MapRoomNode> copy = new ArrayList<>(path);
            if (current != null && !copy.isEmpty() && copy.get(0) == current) {
                copy.remove(0);
            }
            if (copy.size() > 1) {
                result.add(copy);
            }
        }
        return result;
    }

    /** A route worth drawing or listing needs at least two nodes. */
    public static boolean hasRoute(List<List<MapRoomNode>> paths) {
        if (paths == null) {
            return false;
        }
        for (List<MapRoomNode> path : paths) {
            if (path != null && path.size() >= 2) {
                return true;
            }
        }
        return false;
    }

    private static boolean isActStartRoom(MapRoomNode node) {
        return node.getRoom() instanceof NeowRoom
                || node.getRoom() instanceof EmptyRoom
                || node.getRoom() instanceof TreasureRoomBoss;
    }

    private static void collect(MapRoomNode node, List<MapRoomNode> trail,
                                List<List<MapRoomNode>> out,
                                ArrayList<ArrayList<MapRoomNode>> map,
                                int maxDepth) {
        if (trail.size() > maxDepth) {
            return;
        }
        trail.add(node);
        List<MapRoomNode> children = childrenOf(node, map);
        if (children.isEmpty()) {
            out.add(new ArrayList<MapRoomNode>(trail));
        } else {
            for (MapRoomNode child : children) {
                collect(child, trail, out, map, maxDepth);
            }
        }
        trail.remove(trail.size() - 1);
    }

    /** Children are the next floor's nodes that list this node as a parent. */
    private static List<MapRoomNode> childrenOf(MapRoomNode node,
                                                ArrayList<ArrayList<MapRoomNode>> map) {
        List<MapRoomNode> children = new ArrayList<>();
        for (ArrayList<MapRoomNode> row : map) {
            if (row == null) {
                continue;
            }
            for (MapRoomNode candidate : row) {
                if (candidate == null) {
                    continue;
                }
                List<MapRoomNode> parents = candidate.getParents();
                if (parents != null && parents.contains(node)) {
                    children.add(candidate);
                }
            }
            if (!children.isEmpty()) {
                return children;
            }
        }
        return children;
    }
}
