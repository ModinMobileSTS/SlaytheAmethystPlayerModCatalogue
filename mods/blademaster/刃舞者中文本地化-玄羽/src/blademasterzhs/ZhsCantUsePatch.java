package blademasterzhs;

import code.cards.AbstractBlademasterCard;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;

/**
 * The parent mod hardcodes two English "cannot play" messages in AbstractBlademasterCard.canUse.
 */
@SpirePatch2(clz = AbstractBlademasterCard.class, method = "canUse",
        paramtypez = {com.megacrit.cardcrawl.characters.AbstractPlayer.class,
                com.megacrit.cardcrawl.monsters.AbstractMonster.class})
public class ZhsCantUsePatch {

    @SpirePostfixPatch
    public static void Postfix(AbstractBlademasterCard __instance) {
        if (!Zhs.isChinese()) {
            return;
        }
        String message = __instance.cantUseMessage;
        if (message == null) {
            return;
        }
        if ("I'm not furious enough!".equals(message)) {
            __instance.cantUseMessage = "我的怒火还不够！";
        } else if ("I'm not.. comboing? enough!".equals(message)) {
            __instance.cantUseMessage = "我的连击……还不够！";
        }
    }
}
