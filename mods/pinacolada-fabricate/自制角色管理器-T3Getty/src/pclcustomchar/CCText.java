package pclcustomchar;

import com.megacrit.cardcrawl.core.Settings;

/*
 * Tiny bilingual (Chinese / English) text helper for the texts that are not shipped as localization files.
 */
public final class CCText {
    private CCText() {
    }

    private static boolean isChinese() {
        return Settings.language == Settings.GameLanguage.ZHS || Settings.language == Settings.GameLanguage.ZHT;
    }

    public static String pick(String chinese, String english) {
        return isChinese() ? chinese : english;
    }
}
