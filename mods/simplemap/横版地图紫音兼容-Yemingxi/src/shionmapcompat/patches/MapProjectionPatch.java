package shionmapcompat.patches;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.screens.DungeonMapScreen;
import shionmapcompat.ShionMapCompat;

/**
 * Swaps Shion's perspective map projection for the plain screen projection while Simple Map's
 * horizontal layout is active, so the map keeps a rectangular layout and no node ends up outside of
 * the screen.
 */
@SpirePatch2(clz = DungeonMapScreen.class, method = "render", paramtypez = {SpriteBatch.class})
public class MapProjectionPatch {
    @SpirePrefixPatch
    public static void useFlatProjection(DungeonMapScreen __instance, Object[] __args) {
        if (__args == null || __args.length < 1 || !(__args[0] instanceof SpriteBatch)) {
            return;
        }
        ShionMapCompat.applyFlatMapProjection(__instance, (SpriteBatch) __args[0]);
    }
}
