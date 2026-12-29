package moreclassrelicszhs;

import MoreClassRelics.MoreClassRelicsMod;
import basemod.BaseMod;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * More Class Relics only ships English localization and loads it unconditionally,
 * so the English text is shown even when the game language is Simplified Chinese.
 * This postfix loads the Chinese relic/power strings right after the parent mod's
 * own strings, overriding the same string IDs for Chinese players.
 */
@SpirePatch2(clz = MoreClassRelicsMod.class, method = "receiveEditStrings", paramtypez = {})
public class ZhsStringsPatch {
    private static final Logger logger = LogManager.getLogger("MoreClassRelicsZhs");
    private static final String BASE = "moreclassrelicszhs/localization/zhs/";

    @SpirePostfixPatch
    public static void postfix() {
        if (Settings.language != Settings.GameLanguage.ZHS) {
            return;
        }
        try {
            BaseMod.loadCustomStringsFile(PowerStrings.class, BASE + "MoreClassRelics-Power-Strings.json");
            BaseMod.loadCustomStringsFile(RelicStrings.class, BASE + "MoreClassRelics-Relic-Strings.json");
        } catch (Exception e) {
            // Never break mod loading because of localization resources; keep the English text instead.
            logger.warn("Failed to load More Class Relics Chinese localization: " + e.getMessage());
        }
    }
}
