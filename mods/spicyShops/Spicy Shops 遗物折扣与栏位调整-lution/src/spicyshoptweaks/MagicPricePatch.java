package spicyshoptweaks;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * “魔术数字”词缀：价格改为 0.75x（原模组 2x）；
 * 若这张牌升级会降低魔术数字（词缀其实是减半），则免费。
 */
@SpirePatch2(
        cls = "SpicyShops.cardMods.MagicCMod",
        method = "getPriceMod",
        paramtypez = { AbstractCard.class }
)
public final class MagicPricePatch {

    private MagicPricePatch() {
    }

    @SpirePostfixPatch
    public static float Postfix(Object[] __args) {
        AbstractCard card = (AbstractCard) __args[0];
        return CardTweaks.magicReduced(card) ? 0.0f : 0.75f;
    }
}
