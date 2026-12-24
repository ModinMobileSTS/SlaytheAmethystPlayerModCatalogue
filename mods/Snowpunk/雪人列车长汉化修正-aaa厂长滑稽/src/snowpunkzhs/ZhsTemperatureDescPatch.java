package snowpunkzhs;

import Snowpunk.cardmods.FlaminMod;
import Snowpunk.cardmods.TemperatureMod;
import Snowpunk.patches.CardTemperatureFields;
import basemod.helpers.CardModifierManager;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.Settings;

/**
 * 重写卡牌描述最上方的「温度」行。
 *
 * 原模组只把温度关键词写进描述（如「snowpunk:酷寒 。」），层数仅靠卡面小图标里的数字体现，
 * 因此「只升级温度」的档位在中文卡面上看不出任何变化。这里把层数直接写进文本，
 * 让升级效果可见：「2 层 酷寒 。」
 */
@SpirePatch2(clz = TemperatureMod.class, method = "modifyDescription",
        paramtypez = {String.class, AbstractCard.class})
public class ZhsTemperatureDescPatch {

    @SpirePostfixPatch
    public static String postfix(String __result, String rawDescription, AbstractCard card) {
        if (Settings.language != Settings.GameLanguage.ZHS || card == null || rawDescription == null) {
            return __result;
        }
        int heat = CardTemperatureFields.getCardHeat(card);
        if (heat >= 1) {
            // 有「炽燃」改装时由 FlaminMod 自己写这一行，避免重复
            if (CardModifierManager.hasModifier(card, FlaminMod.ID)) {
                return __result;
            }
            return heat + " 层 snowpunk:炽热 。 NL " + rawDescription;
        }
        if (heat <= -1) {
            return (-heat) + " 层 snowpunk:酷寒 。 NL " + rawDescription;
        }
        return __result;
    }
}
