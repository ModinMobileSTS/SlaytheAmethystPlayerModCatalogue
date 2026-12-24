package veigarlocalization;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import theTinyMasterOfEvil.VeigarMod;

@SpirePatch2(clz = VeigarMod.class, method = "receiveEditKeywords", paramtypez = {})
public class VeigarKeywordsPatch {

    @SpirePostfixPatch
    public static void postfix() {
        LocalizationHelper.loadChineseKeywords();
    }
}
