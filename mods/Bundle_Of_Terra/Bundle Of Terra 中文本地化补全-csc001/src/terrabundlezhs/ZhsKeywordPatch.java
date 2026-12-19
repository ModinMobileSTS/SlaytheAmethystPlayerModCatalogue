package terrabundlezhs;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.core.Settings;
import terrabundle.TerraBundle;

@SpirePatch2(cls = "terrabundle.TerraBundle", method = "receiveEditKeywords", paramtypez = {})
public final class ZhsKeywordPatch {
    private ZhsKeywordPatch() {
    }

    @SpirePostfixPatch
    public static void Postfix(TerraBundle __instance) {
        if (Settings.language != Settings.GameLanguage.ZHS) {
            return;
        }
        ZhsKeywords.registerKeywords();
    }
}
