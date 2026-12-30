package blademasterzhs;

import basemod.helpers.TooltipInfo;
import code.cards.AbstractBlademasterCard;
import code.patches.BlademasterTags;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import java.util.List;

/**
 * The parent mod decides which custom tooltips to show by looking for English colour tags
 * ("]Wind[", "]Lightning[", "]Basic[", "]Fury[", "]Combo["). In Chinese those words are localized,
 * so add the equivalent tooltips for the Chinese tags.
 */
@SpirePatch2(clz = AbstractBlademasterCard.class, method = "getCustomTooltips", paramtypez = {})
public class ZhsCardTooltipPatch {

    @SpirePostfixPatch
    public static void Postfix(AbstractBlademasterCard __instance, List __result) {
        if (!Zhs.isChinese() || __result == null) {
            return;
        }
        String[] tips = Zhs.tooltips();
        if (tips == null || tips.length < 14) {
            return;
        }
        String desc = __instance.rawDescription;
        if (desc == null) {
            return;
        }
        if (desc.contains("]风[")) {
            __result.add(new TooltipInfo(tips[8], tips[9]));
        }
        if (desc.contains("]雷电[")) {
            __result.add(new TooltipInfo(tips[10], tips[11]));
        }
        if (desc.contains("]基础[")) {
            __result.add(new TooltipInfo(tips[12], tips[13]));
        }
        if (!__instance.hasTag(BlademasterTags.FURY_FINISHER) && desc.contains("]怒火[")) {
            __result.add(new TooltipInfo(tips[2], tips[3]));
        }
        if (!__instance.hasTag(BlademasterTags.COMBO_FINISHER) && desc.contains("]连击[")) {
            __result.add(new TooltipInfo(tips[4], tips[5]));
        }
    }
}
