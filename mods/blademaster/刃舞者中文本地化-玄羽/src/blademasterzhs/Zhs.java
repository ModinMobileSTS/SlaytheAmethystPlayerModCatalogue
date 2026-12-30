package blademasterzhs;

import basemod.BaseMod;
import com.badlogic.gdx.Gdx;
import com.google.gson.Gson;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.CharacterStrings;
import com.megacrit.cardcrawl.localization.PotionStrings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import com.megacrit.cardcrawl.localization.UIStrings;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Shared helpers for the Simplified Chinese localization of "The Bladedancer: Reforged".
 */
public final class Zhs {

    public static final String MOD_ID = "blademaster";
    public static final String RES = "blademasterZhsResources/localization/zhs/";
    public static final String TOOLTIP_CARD_ID = "blademaster:AbstractBlademasterCard";

    private static final Logger LOGGER = LogManager.getLogger(Zhs.class.getName());

    private static String[] cachedTooltips = null;

    private Zhs() {
    }

    public static boolean isChinese() {
        try {
            return Settings.language == Settings.GameLanguage.ZHS || Settings.language == Settings.GameLanguage.ZHT;
        } catch (Throwable t) {
            return false;
        }
    }

    public static void loadStrings() {
        try {
            BaseMod.loadCustomStringsFile(CardStrings.class, RES + "Cardstrings.json");
        } catch (Throwable t) {
            LOGGER.warn("[blademaster-zhs] Failed to load card strings", t);
        }
        try {
            BaseMod.loadCustomStringsFile(RelicStrings.class, RES + "Relicstrings.json");
        } catch (Throwable t) {
            LOGGER.warn("[blademaster-zhs] Failed to load relic strings", t);
        }
        try {
            BaseMod.loadCustomStringsFile(CharacterStrings.class, RES + "Charstrings.json");
        } catch (Throwable t) {
            LOGGER.warn("[blademaster-zhs] Failed to load character strings", t);
        }
        try {
            BaseMod.loadCustomStringsFile(PowerStrings.class, RES + "Powerstrings.json");
        } catch (Throwable t) {
            LOGGER.warn("[blademaster-zhs] Failed to load power strings", t);
        }
        try {
            BaseMod.loadCustomStringsFile(PotionStrings.class, RES + "Potionstrings.json");
        } catch (Throwable t) {
            LOGGER.warn("[blademaster-zhs] Failed to load potion strings", t);
        }
        try {
            BaseMod.loadCustomStringsFile(UIStrings.class, RES + "UIstrings.json");
        } catch (Throwable t) {
            LOGGER.warn("[blademaster-zhs] Failed to load UI strings", t);
        }
        cachedTooltips = null;
    }

    public static void loadKeywords() {
        if (!isChinese()) {
            return;
        }
        try {
            String json = Gdx.files.internal(RES + "Keywordstrings.json").readString("UTF-8");
            KeywordEntry[] entries = new Gson().fromJson(json, KeywordEntry[].class);
            if (entries == null) {
                return;
            }
            for (KeywordEntry entry : entries) {
                if (entry == null || entry.NAMES == null || entry.NAMES.length == 0 || entry.DESCRIPTION == null) {
                    continue;
                }
                BaseMod.addKeyword(MOD_ID, entry.PROPER_NAME, entry.NAMES, entry.DESCRIPTION);
            }
        } catch (Throwable t) {
            LOGGER.warn("[blademaster-zhs] Failed to load Chinese keywords", t);
        }
    }

    /** Tooltip texts stored in the dummy tooltip card entry (14 entries). */
    public static String[] tooltips() {
        if (cachedTooltips != null) {
            return cachedTooltips;
        }
        try {
            CardStrings strings = CardCrawlGame.languagePack.getCardStrings(TOOLTIP_CARD_ID);
            if (strings == null || strings.EXTENDED_DESCRIPTION == null) {
                return null;
            }
            cachedTooltips = strings.EXTENDED_DESCRIPTION;
        } catch (Throwable t) {
            return null;
        }
        return cachedTooltips;
    }

    public static class KeywordEntry {
        public String PROPER_NAME;
        public String[] NAMES;
        public String DESCRIPTION;
    }
}
