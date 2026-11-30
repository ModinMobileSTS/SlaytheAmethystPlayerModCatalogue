package estaliafix;

import basemod.BaseMod;
import basemod.ModBadge;
import basemod.ModPanel;
import basemod.ReflectionHacks;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.Hitbox;
import com.evacipated.cardcrawl.modthespire.lib.ByRef;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;

/**
 * 模组徽章显示修复：原模组注册徽章时贴图尺寸过大，会遮挡模组列表里的其他条目。
 * 原模组设置徽章由补丁缩为 48x48 图标，艾丝科技徽章缩为 64x64；
 * 读取原图失败时退回透明占位图。设置面板保持父模组原样，不做任何排版改动。
 */
public class ModBadgeFix {

    private static final String BADGE_NAME = "教皇 · 艾斯塔利亚";
    private static final String TECHNOLOGY_NAME = "艾丝科技";
    private static final String BADGE_IMAGE = "estalia/ui/mod_badge.png";
    private static final int SETTINGS_ICON_SIZE = 48;
    private static final int TECHNOLOGY_ICON_SIZE = 64;
    private static boolean registeringSettingsBadge;

    @SpirePatch2(clz = BaseMod.class, method = "registerModBadge",
            paramtypez = {Texture.class, String.class, String.class, String.class, ModPanel.class})
    public static class HideOversizedBadge {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(@ByRef Texture[] t, String name, String author,
                                               String desc, ModPanel settingsPanel) {
            if (BADGE_NAME.equals(name)) {
                if (registeringSettingsBadge) return SpireReturn.Continue();
                Texture icon = downscale(name, SETTINGS_ICON_SIZE);
                registeringSettingsBadge = true;
                try {
                    BaseMod.registerModBadge(icon, name, author, desc, settingsPanel);
                } finally {
                    registeringSettingsBadge = false;
                }
                return SpireReturn.Return();
            }
            if (TECHNOLOGY_NAME.equals(name)) {
                t[0] = downscale(name, TECHNOLOGY_ICON_SIZE);
            }
            return SpireReturn.Continue();
        }
    }

    @SpirePatch2(clz = ModBadge.class, method = "<ctor>",
            paramtypez = {Texture.class, float.class, float.class, String.class,
                    String.class, String.class, ModPanel.class})
    public static class SeparateBadgeHotspots {
        @SpirePostfixPatch
        public static void postfix(ModBadge __instance, Object[] __args) {
            String name = (String) __args[3];
            if (!BADGE_NAME.equals(name) && !TECHNOLOGY_NAME.equals(name)) return;
            Float badgeX = ReflectionHacks.getPrivate(__instance, ModBadge.class, "x");
            Texture texture = ReflectionHacks.getPrivate(__instance, ModBadge.class, "texture");
            ModPanel panel = ReflectionHacks.getPrivate(__instance, ModBadge.class, "modPanel");
            Hitbox hb = ReflectionHacks.getPrivate(__instance, ModBadge.class, "hb");
            if (badgeX == null || hb == null || texture == null) return;
            float newY = (TECHNOLOGY_NAME.equals(name) ? 378.0f : 306.0f) * Settings.scale;
            ReflectionHacks.setPrivate(__instance, ModBadge.class, "y", Float.valueOf(newY));
            hb.translate(badgeX.floatValue(), newY);
            System.out.println("[EstaliaFix] 设置入口 " + name + ": texture=" + texture.getWidth()
                    + "x" + texture.getHeight() + ", hitbox=" + hb.width + "x" + hb.height
                    + ", panel=" + (panel != null));
        }
    }

    private static Texture downscale(String name, int size) {
        Pixmap source = null;
        Pixmap target = null;
        try {
            Pixmap.setFilter(Pixmap.Filter.BiLinear);
            source = new Pixmap(Gdx.files.internal(BADGE_IMAGE));
            target = new Pixmap(size, size, Pixmap.Format.RGBA8888);
            target.drawPixmap(source,
                    0, 0, source.getWidth(), source.getHeight(),
                    0, 0, size, size);
            Texture icon = new Texture(target);
            System.out.println("[EstaliaFix] " + name + " 徽章头像已缩小为 " + size + "x" + size);
            return icon;
        } catch (Exception e) {
            System.out.println("[EstaliaFix] 缩小徽章头像失败，改用透明占位图: " + e);
            Pixmap fallback = new Pixmap(size, size, Pixmap.Format.RGBA8888);
            try {
                return new Texture(fallback);
            } finally {
                fallback.dispose();
            }
        } finally {
            if (source != null) source.dispose();
            if (target != null) target.dispose();
        }
    }

}
