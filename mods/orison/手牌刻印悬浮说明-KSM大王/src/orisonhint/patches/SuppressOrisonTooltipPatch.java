package orisonhint.patches;

import basemod.helpers.TooltipInfo;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import java.util.ArrayList;
import java.util.List;
import orison.core.abstracts.AbstractOrison;
import orisonhint.OrisonHintRenderer;

/**
 * While the custom hint panel is shown for the hovered hand card in combat, the
 * Orison's own tooltip is filtered out of the returned list, so the information
 * is not shown twice. Everywhere else (deck view, single card view, card
 * rewards, screens) the tooltip stays untouched.
 *
 * A Postfix is used on purpose: tooltips added by other mods are kept, only the
 * entry produced by this Orison itself is removed.
 */
@SpirePatch2(clz = AbstractOrison.class, method = "additionalTooltips", paramtypez = { AbstractCard.class })
public class SuppressOrisonTooltipPatch {

    @SpirePostfixPatch
    public static List<TooltipInfo> postfix(List<TooltipInfo> __result, AbstractOrison __instance, AbstractCard card) {
        if (__result == null || __result.isEmpty()) {
            return __result;
        }
        if (!OrisonHintRenderer.shouldUseOwnPanel(card)) {
            return __result;
        }
        String ownTitle = null;
        try {
            ownTitle = __instance.getTitle();
        } catch (Throwable ignored) {
            // fall through: if the title cannot be read keep the tooltips untouched
            return __result;
        }
        if (ownTitle == null) {
            return __result;
        }
        List<TooltipInfo> kept = new ArrayList<TooltipInfo>(__result.size());
        boolean removed = false;
        for (int i = 0; i < __result.size(); i++) {
            TooltipInfo tip = __result.get(i);
            if (tip == null) {
                continue;
            }
            if (!removed && ownTitle.equals(tip.title)) {
                removed = true;
                continue;
            }
            kept.add(tip);
        }
        if (!removed) {
            return __result;
        }
        return kept;
    }
}
