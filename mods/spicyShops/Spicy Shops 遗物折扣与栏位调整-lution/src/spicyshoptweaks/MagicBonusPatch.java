package spicyshoptweaks;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.cards.AbstractCard;

/** 记录“魔术数字”词缀是翻倍还是减半（减半免费），供描述文本与价格使用。 */
@SpirePatch2(
        cls = "SpicyShops.cardMods.MagicCMod",
        method = "onInitialApplication",
        paramtypez = { AbstractCard.class }
)
public final class MagicBonusPatch {

    private MagicBonusPatch() {
    }

    @SpirePrefixPatch
    public static void Prefix(Object[] __args) {
        CardTweaks.captureMagicBefore((AbstractCard) __args[0]);
    }

    @SpirePostfixPatch
    public static void Postfix(Object[] __args) {
        CardTweaks.captureMagicAfter((AbstractCard) __args[0]);
    }
}
