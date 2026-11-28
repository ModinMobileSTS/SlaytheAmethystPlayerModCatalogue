package shionmapcompat.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.screens.DungeonMapScreen;
import shionmapcompat.ShionMapCompat;

/**
 * Shion builds its own line objects from data it captures inside the vanilla {@code MapEdge}
 * constructor, but Simple Map returns from that constructor before Shion's capture runs, so the
 * lines are created with zero length and stay invisible. Once the map is built, the geometry of
 * those line objects is recomputed directly from the map nodes.
 */
@SpirePatch2(clz = DungeonMapScreen.class, method = "updateImage", paramtypez = {})
public class MapEdgeRepairPatch {
    @SpirePostfixPatch
    public static void repairShionEdges(DungeonMapScreen __instance) {
        ShionMapCompat.repairEdgeGeometry(__instance);
    }
}
