package somnambulantzhs;

import com.megacrit.cardcrawl.core.Settings;

/**
 * Shared helper: decides whether the Chinese overlay should be applied.
 */
public final class SomnambulantZhs {

    private SomnambulantZhs() {
    }

    public static boolean useChinese() {
        return Settings.language == Settings.GameLanguage.ZHS;
    }
}
