package veigarlocalization;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import theTinyMasterOfEvil.VeigarMod;

@SpirePatch2(clz = VeigarMod.class, method = "receivePostInitialize", paramtypez = {})
public class VeigarBadgePatch {

    @SpirePostfixPatch
    public static void postfix() {
        if (LocalizationHelper.isChinese()) {
            LocalizationHelper.translateModBadge();
        }
    }
}
