package spicyshoptweaks;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.cards.AbstractCard;

/** 记录“力量”词缀实际增加了多少伤害，用于补充描述文本。 */
@SpirePatch2(
        cls = "SpicyShops.cardMods.StrongCMod",
        method = "onInitialApplication",
        paramtypez = { AbstractCard.class }
)
public final class StrongBonusPatch {

    private StrongBonusPatch() {
    }

    @SpirePrefixPatch
    public static void Prefix(Object[] __args) {
        CardTweaks.captureDamageBefore((AbstractCard) __args[0]);
    }

    @SpirePostfixPatch
    public static void Postfix(Object[] __args) {
        CardTweaks.captureDamageAfter((AbstractCard) __args[0]);
    }
}
