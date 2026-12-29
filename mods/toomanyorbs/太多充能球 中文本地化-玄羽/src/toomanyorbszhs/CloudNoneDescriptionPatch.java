package toomanyorbszhs;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.core.Settings;
import toomanyorbs.orbs.Cloud;

/**
 * Cloud 充能球在尚未消耗过牌时，本体代码把英文 "None" 直接拼进描述文本。
 * 中文环境下改成 "无"。
 */
@SpirePatch2(clz = Cloud.class, method = "updateDescription", paramtypez = {})
public class CloudNoneDescriptionPatch {
    private static final String NONE = "None";

    @SpirePostfixPatch
    public static void Postfix(Cloud __instance) {
        if (Settings.language != Settings.GameLanguage.ZHS) {
            return;
        }
        if (__instance == null || __instance.description == null) {
            return;
        }
        if (__instance.description.endsWith(NONE)) {
            __instance.description = __instance.description.substring(0, __instance.description.length() - NONE.length()) + "无";
        }
    }
}
