package evolutionmodzhs;

import basemod.helpers.TooltipInfo;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;

/**
 * 把模组硬编码在 Java 里的自定义悬浮提示（基因球提示、铭印/随机形态提示、
 * “Adaptations”提示等）替换为中文。
 */
@SpirePatch2(clz = TooltipInfo.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {String.class, String.class})
public class TooltipInfoPatch {

    @SpirePostfixPatch
    public static void Postfix(TooltipInfo __instance) {
        if (!ZhsText.isChinese()) {
            return;
        }
        __instance.title = ZhsText.tooltipTitle(__instance.title);
        __instance.description = ZhsText.tooltipDesc(__instance.description);
    }
}
