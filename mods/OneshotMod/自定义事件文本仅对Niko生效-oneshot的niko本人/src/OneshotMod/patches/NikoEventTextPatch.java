package OneshotMod.patches;

import OneshotMod.characters.Niko;
import com.badlogic.gdx.Gdx;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.localization.EventStrings;
import com.megacrit.cardcrawl.localization.LocalizedStrings;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

/**
 * The OneShotMod overrides the vanilla event localization (events.json) globally,
 * so every character sees the OneShot/Niko style event text. This patch makes the
 * custom event text apply only to the Niko character: for any other character it
 * returns the game's original (vanilla) event text instead.
 */
public class NikoEventTextPatch {

    private static Map<String, EventStrings> vanillaEvents = null;

    @SpirePatch2(clz = LocalizedStrings.class, method = "getEventString", paramtypez = { String.class })
    public static class GetEventStringPatch {

        @SpirePrefixPatch
        public static SpireReturn<EventStrings> prefix(LocalizedStrings __instance, String eventName) {
            // Only override for non-Niko characters. For Niko, keep the mod's
            // (already globally loaded) OneShot text untouched.
            if (!isNiko()) {
                ensureVanillaLoaded();
                EventStrings vanilla = vanillaEvents.get(eventName);
                if (vanilla != null) {
                    return SpireReturn.Return(vanilla);
                }
            }
            return SpireReturn.Continue();
        }
    }

    private static boolean isNiko() {
        return AbstractDungeon.player instanceof Niko;
    }

    private static synchronized void ensureVanillaLoaded() {
        if (vanillaEvents != null) {
            return;
        }
        try {
            String path = "localization/" + langDir() + "/events.json";
            String json = Gdx.files.internal(path).readString("UTF-8");
            Type type = new TypeToken<Map<String, EventStrings>>() {}.getType();
            vanillaEvents = new Gson().fromJson(json, type);
        } catch (Exception e) {
            // Fall back to an empty map; the original behavior is preserved.
            vanillaEvents = new HashMap<String, EventStrings>();
        }
    }

    private static String langDir() {
        if (Settings.language == Settings.GameLanguage.JPN && !Settings.isConsoleBuild) {
            return "jpn2";
        }
        return Settings.language.name().toLowerCase();
    }
}
