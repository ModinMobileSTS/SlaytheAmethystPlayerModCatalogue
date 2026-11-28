package shionmapcompat.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.map.MapEdge;
import shionmapcompat.ShionMapCompat;

/**
 * Simple Map patches the vanilla {@code MapEdge} constructor with an insert patch that returns from
 * the constructor before Shion's own insert patch (which captures the edge geometry) is reached.
 * Capturing the geometry in a prefix runs before anything else, so Shion's map edges get their
 * real position/length/rotation back and the connection lines between map nodes are drawn again.
 */
@SpirePatch2(
        clz = MapEdge.class,
        method = "<ctor>",
        paramtypez = {int.class, int.class, float.class, float.class, int.class, int.class, float.class, float.class, boolean.class}
)
public class MapEdgeDataPatch {
    @SpirePrefixPatch
    public static void capture(MapEdge __instance, Object[] __args) {
        if (__args == null || __args.length < 9) {
            return;
        }
        ShionMapCompat.captureEdgeData(__instance,
                ((Integer) __args[0]).intValue(),
                ((Integer) __args[1]).intValue(),
                ((Float) __args[2]).floatValue(),
                ((Float) __args[3]).floatValue(),
                ((Integer) __args[4]).intValue(),
                ((Integer) __args[5]).intValue(),
                ((Float) __args[6]).floatValue(),
                ((Float) __args[7]).floatValue(),
                ((Boolean) __args[8]).booleanValue());
    }
}
