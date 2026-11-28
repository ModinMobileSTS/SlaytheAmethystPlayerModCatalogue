package shionmapcompat.patches;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.screens.DungeonMapScreen;
import shionmapcompat.ShionMapCompat;

/**
 * Shion's own map screen draws the boss icon at the fixed vertical position of the vanilla
 * scrolling map. The Simple Map horizontal layout removes that vertical space, so the icon ends up
 * off screen. Draw the boss icon at the horizontal boss position used by Simple Map instead.
 */
@SpirePatch2(clz = DungeonMapScreen.class, method = "render", paramtypez = {SpriteBatch.class})
public class ShionBossIconPatch {
    @SpirePostfixPatch
    public static void drawHorizontalBossIcon(DungeonMapScreen __instance, Object[] __args) {
        if (__args == null || __args.length < 1 || !(__args[0] instanceof SpriteBatch)) {
            return;
        }
        ShionMapCompat.drawBossIconOverlay(__instance, (SpriteBatch) __args[0]);
    }
}
