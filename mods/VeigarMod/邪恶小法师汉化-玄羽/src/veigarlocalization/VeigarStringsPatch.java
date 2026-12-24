package veigarlocalization;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import theTinyMasterOfEvil.VeigarMod;

@SpirePatch2(clz = VeigarMod.class, method = "receiveEditStrings", paramtypez = {})
public class VeigarStringsPatch {

    @SpirePostfixPatch
    public static void postfix() {
        LocalizationHelper.loadChineseStrings();
    }
}
