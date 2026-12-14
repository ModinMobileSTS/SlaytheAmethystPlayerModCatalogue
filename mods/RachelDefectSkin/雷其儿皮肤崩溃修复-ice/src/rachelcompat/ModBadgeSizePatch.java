package rachelcompat;

import basemod.ModBadge;
import basemod.ModPanel;
import basemod.ReflectionHacks;
import com.badlogic.gdx.graphics.Texture;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.Hitbox;

/**
 * BaseMod draws a mod badge with the raw texture size (w/h come straight from Texture.getWidth/getHeight),
 * so a skin mod that registers a 1254x1254 avatar ends up painting a huge face that covers the mod list.
 * This patch clamps every oversized badge to the standard 40x40 badge slot (the size BaseMod itself uses
 * for its own badge), keeping the aspect ratio and rebuilding the hitbox so hovering and clicking still work.
 */
@SpirePatch2(clz = ModBadge.class, method = "<ctor>", paramtypez = {
        Texture.class, float.class, float.class, String.class, String.class, String.class, ModPanel.class })
public class ModBadgeSizePatch {
    private static final float MAX_BADGE_SIZE = 40.0f;

    @SpirePostfixPatch
    public static void postfix(ModBadge __instance, Texture t) {
        if (__instance == null || t == null) {
            return;
        }
        float width = t.getWidth();
        float height = t.getHeight();
        if (width <= MAX_BADGE_SIZE && height <= MAX_BADGE_SIZE) {
            return;
        }
        float ratio = Math.min(MAX_BADGE_SIZE / Math.max(width, 1.0f), MAX_BADGE_SIZE / Math.max(height, 1.0f));
        float newW = Math.max(1.0f, width * ratio);
        float newH = Math.max(1.0f, height * ratio);
        float x = (Float) ReflectionHacks.getPrivate(__instance, ModBadge.class, "x");
        float y = (Float) ReflectionHacks.getPrivate(__instance, ModBadge.class, "y");
        ReflectionHacks.setPrivate(__instance, ModBadge.class, "w", newW);
        ReflectionHacks.setPrivate(__instance, ModBadge.class, "h", newH);
        ReflectionHacks.setPrivate(__instance, ModBadge.class, "hb",
                new Hitbox(x, y, newW * Settings.scale, newH * Settings.scale));
    }
}
