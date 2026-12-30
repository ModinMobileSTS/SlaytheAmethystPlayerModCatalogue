package blademasterzhs;

import basemod.ReflectionHacks;
import basemod.helpers.TooltipInfo;
import code.cards.AbstractStanceCard;
import code.patches.BlademasterTags;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import java.util.List;

/**
 * Same as {@link ZhsCardTooltipPatch}, but for stance cards, which also inspect their stance
 * preview cards.
 */
@SpirePatch2(clz = AbstractStanceCard.class, method = "getCustomTooltips", paramtypez = {})
public class ZhsStanceTooltipPatch {

    @SpirePostfixPatch
    public static void Postfix(AbstractStanceCard __instance, List __result) {
        if (!Zhs.isChinese() || __result == null) {
            return;
        }
        String[] tips = Zhs.tooltips();
        if (tips == null || tips.length < 14) {
            return;
        }
        String base = text(__instance);
        String wind = "";
        String lightning = "";
        try {
            AbstractStanceCard previewWind =
                    (AbstractStanceCard) ReflectionHacks.getPrivate(__instance, AbstractStanceCard.class, "PREVIEW_WIND");
            wind = text(previewWind);
            AbstractStanceCard previewLightning =
                    (AbstractStanceCard) ReflectionHacks.getPrivate(__instance, AbstractStanceCard.class, "PREVIEW_LIGHTNING");
            lightning = text(previewLightning);
        } catch (Throwable ignored) {
            // previews unavailable: fall back to the base description only
        }
        if (anyContains("]风[", base, wind, lightning)) {
            __result.add(new TooltipInfo(tips[8], tips[9]));
        }
        if (anyContains("]雷电[", base, wind, lightning)) {
            __result.add(new TooltipInfo(tips[10], tips[11]));
        }
        if (anyContains("]基础[", base, wind, lightning)) {
            __result.add(new TooltipInfo(tips[12], tips[13]));
        }
        if (!__instance.hasTag(BlademasterTags.FURY_FINISHER) && anyContains("]怒火[", base, wind, lightning)) {
            __result.add(new TooltipInfo(tips[2], tips[3]));
        }
        if (!__instance.hasTag(BlademasterTags.COMBO_FINISHER) && anyContains("]连击[", base, wind, lightning)) {
            __result.add(new TooltipInfo(tips[4], tips[5]));
        }
    }

    private static String text(AbstractStanceCard card) {
        if (card == null || card.rawDescription == null) {
            return "";
        }
        return card.rawDescription;
    }

    private static boolean anyContains(String needle, String a, String b, String c) {
        return a.contains(needle) || b.contains(needle) || c.contains(needle);
    }
}
