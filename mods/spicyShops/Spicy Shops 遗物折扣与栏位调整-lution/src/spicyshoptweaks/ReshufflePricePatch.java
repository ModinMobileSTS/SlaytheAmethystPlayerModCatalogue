package spicyshoptweaks;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.cards.AbstractCard;

/** “再洗入”词缀：价格改为原价（1x），原模组为 1.25x。 */
@SpirePatch2(
        cls = "SpicyShops.cardMods.ReshuffleCMod",
        method = "getPriceMod",
        paramtypez = { AbstractCard.class }
)
public final class ReshufflePricePatch {

    private ReshufflePricePatch() {
    }

    @SpirePostfixPatch
    public static float Postfix() {
        return 1.0f;
    }
}
