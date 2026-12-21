package spicyshoptweaks;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.cards.AbstractCard;

/** 记录“格挡”词缀实际增加了多少格挡，用于补充描述文本。 */
@SpirePatch2(
        cls = "SpicyShops.cardMods.BlockCMod",
        method = "onInitialApplication",
        paramtypez = { AbstractCard.class }
)
public final class BlockBonusPatch {

    private BlockBonusPatch() {
    }

    @SpirePrefixPatch
    public static void Prefix(Object[] __args) {
        CardTweaks.captureBlockBefore((AbstractCard) __args[0]);
    }

    @SpirePostfixPatch
    public static void Postfix(Object[] __args) {
        CardTweaks.captureBlockAfter((AbstractCard) __args[0]);
    }
}
