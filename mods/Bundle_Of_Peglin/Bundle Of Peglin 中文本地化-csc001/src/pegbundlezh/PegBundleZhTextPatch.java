package pegbundlezh;

import basemod.BaseMod;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import com.megacrit.cardcrawl.localization.UIStrings;
import pegbundle.PeglinBundle;

/**
 * 在 Bundle Of Peglin 载入其本地化文本后，覆盖/补充简体中文文本。
 * 只处理简体中文环境（ZHS），其他语言保持原样。
 */
@SpirePatch2(clz = PeglinBundle.class, method = "receiveEditStrings", paramtypez = {})
public class PegBundleZhTextPatch {
    private static final String BASE = "pegbundlezh/localization/zhs/";

    @SpirePostfixPatch
    public static void postfix() {
        if (Settings.language != Settings.GameLanguage.ZHS) {
            return;
        }
        BaseMod.loadCustomStringsFile(CardStrings.class, BASE + "CardStrings.json");
        BaseMod.loadCustomStringsFile(PowerStrings.class, BASE + "PowerStrings.json");
        BaseMod.loadCustomStringsFile(RelicStrings.class, BASE + "RelicStrings.json");
        BaseMod.loadCustomStringsFile(UIStrings.class, BASE + "UIStrings.json");
    }
}
