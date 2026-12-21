package spicyshoptweaks;

import basemod.abstracts.AbstractCardModifier;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.localization.LocalizedStrings;

/**
 * 为原本没有文字说明的词缀（格挡/伤害/魔术数字/费用 +1）补一行卡牌描述。
 * 只挂 BaseMod 的默认实现，所以自带 modifyDescription 的词缀（保留、固有、消耗、重复……）不受影响。
 */
@SpirePatch2(
        cls = "basemod.abstracts.AbstractCardModifier",
        method = "modifyDescription",
        paramtypez = { String.class, AbstractCard.class }
)
public final class ModifierDescriptionPatch {

    private ModifierDescriptionPatch() {
    }

    @SpirePostfixPatch
    public static String Postfix(AbstractCardModifier __instance, Object[] __args) {
        // 基类实现就是原样返回 rawDescription，所以这里可以安全地基于它重新拼装
        String rawDescription = (String) __args[0];
        AbstractCard card = (AbstractCard) __args[1];
        String extra = CardTweaks.extraDescription(__instance, card);
        if (extra == null) {
            return rawDescription;
        }
        return rawDescription + " NL " + extra + LocalizedStrings.PERIOD;
    }
}
