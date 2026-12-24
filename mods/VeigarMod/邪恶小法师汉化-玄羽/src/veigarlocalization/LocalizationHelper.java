package veigarlocalization;

import basemod.BaseMod;
import basemod.ModBadge;
import basemod.ReflectionHacks;
import com.badlogic.gdx.Gdx;
import com.google.gson.Gson;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.CharacterStrings;
import com.megacrit.cardcrawl.localization.EventStrings;
import com.megacrit.cardcrawl.localization.OrbStrings;
import com.megacrit.cardcrawl.localization.PotionStrings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import java.nio.charset.StandardCharsets;
import java.util.List;

public final class LocalizationHelper {

    public static final String MOD_ID_LOWER = "thetinymasterofevil";
    private static final String BASE = "veigarlocalizationResources/localization/zhs/";

    private static boolean stringsLoaded = false;
    private static boolean keywordsLoaded = false;

    private LocalizationHelper() {
    }

    public static boolean isChinese() {
        return Settings.language == Settings.GameLanguage.ZHS;
    }

    public static void loadChineseStrings() {
        if (stringsLoaded || !isChinese()) {
            return;
        }
        stringsLoaded = true;
        BaseMod.loadCustomStringsFile(CardStrings.class, BASE + "VeigarMod-Card-Strings.json");
        BaseMod.loadCustomStringsFile(PowerStrings.class, BASE + "VeigarMod-Power-Strings.json");
        BaseMod.loadCustomStringsFile(RelicStrings.class, BASE + "VeigarMod-Relic-Strings.json");
        BaseMod.loadCustomStringsFile(EventStrings.class, BASE + "VeigarMod-Event-Strings.json");
        BaseMod.loadCustomStringsFile(PotionStrings.class, BASE + "VeigarMod-Potion-Strings.json");
        BaseMod.loadCustomStringsFile(CharacterStrings.class, BASE + "VeigarMod-Character-Strings.json");
        BaseMod.loadCustomStringsFile(OrbStrings.class, BASE + "VeigarMod-Orb-Strings.json");
    }

    public static void loadChineseKeywords() {
        if (keywordsLoaded || !isChinese()) {
            return;
        }
        keywordsLoaded = true;
        Gson gson = new Gson();
        String json = Gdx.files.internal(BASE + "VeigarMod-Keyword-Strings.json")
                .readString(String.valueOf(StandardCharsets.UTF_8));
        KeywordEntry[] keywords = gson.fromJson(json, KeywordEntry[].class);
        if (keywords == null) {
            return;
        }
        for (KeywordEntry keyword : keywords) {
            if (keyword == null || keyword.NAMES == null || keyword.NAMES.length == 0) {
                continue;
            }
            // Re-register with the same internal names so the keyword tokens used by the
            // mod's cards keep resolving, but with Chinese title and description.
            BaseMod.addKeyword(MOD_ID_LOWER, keyword.PROPER_NAME, keyword.NAMES.clone(), keyword.DESCRIPTION);
        }
    }

    public static void translateModBadge() {
        try {
            List<?> badges = ReflectionHacks.getPrivateStatic(BaseMod.class, "modBadges");
            if (badges == null) {
                return;
            }
            for (Object badge : badges) {
                if (badge == null) {
                    continue;
                }
                String name = ReflectionHacks.getPrivate(badge, ModBadge.class, "modName");
                if ("Veigar Mod".equals(name)) {
                    ReflectionHacks.setPrivate(badge, ModBadge.class, "modName", "邪恶小法师");
                    ReflectionHacks.setPrivate(badge, ModBadge.class, "tip",
                            "Art_XL, Juki11 NL 邪恶小法师：小小的大魔王。");
                }
            }
        } catch (Throwable ignored) {
            // Badge translation is cosmetic; never break the mod load for it.
        }
    }

    private static class KeywordEntry {
        String PROPER_NAME;
        String[] NAMES;
        String DESCRIPTION;
    }
}
