package coloredmapuiscale.patches;

import coloredmapuiscale.util.RoomColorCache;
import coloredmapuiscale.util.TextureDrawFinder;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireInsertLocator;
import com.evacipated.cardcrawl.modthespire.lib.SpireInsertPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.megacrit.cardcrawl.map.MapRoomNode;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import javassist.CtBehavior;

/**
 * Applies the configured icon color before every room icon draw, in both the desktop and the
 * enlarged (mobile layout) branches of {@code MapRoomNode.render}. The already-visited node circle
 * drawn later in the same method is left untouched.
 */
@SpirePatch2(clz = MapRoomNode.class, method = "render", paramtypez = {SpriteBatch.class})
public class MapRoomNodeIconColorPatch {

    @SpireInsertPatch(locator = Locator.class)
    public static void Insert(MapRoomNode __instance, SpriteBatch sb) {
        AbstractRoom room = __instance.room;
        if (room != null) {
            RoomColorCache.applyIcon(room, sb);
        }
    }

    public static class Locator extends SpireInsertLocator {
        public Locator() {
        }

        @Override
        public int[] Locate(CtBehavior ctMethodToPatch) throws Exception {
            return TextureDrawFinder.find(ctMethodToPatch, "getMapImg", 2, "AbstractRoom.getMapImg()");
        }
    }
}
