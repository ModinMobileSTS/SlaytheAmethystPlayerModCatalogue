package orisonhint.patches;

import basemod.helpers.TooltipInfo;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.cards.AbstractCard;
import java.util.Collections;
import java.util.List;
import orison.core.abstracts.AbstractOrison;
import orisonhint.OrisonHintRenderer;

/**
 * While the custom hint panel is shown for the hovered hand card in combat, the
 * vanilla tooltip of the Orison is suppressed so the information is not shown
 * twice. Everywhere else (deck view, single card view, card rewards, screens)
 * the original tooltip stays untouched.
 */
@SpirePatch2(clz = AbstractOrison.class, method = "additionalTooltips", paramtypez = { AbstractCard.class })
public class SuppressOrisonTooltipPatch {

    @SpirePrefixPatch
    public static SpireReturn<List<TooltipInfo>> prefix(AbstractCard card) {
        if (OrisonHintRenderer.shouldUseOwnPanel(card)) {
            return SpireReturn.Return(Collections.<TooltipInfo>emptyList());
        }
        return SpireReturn.Continue();
    }
}
