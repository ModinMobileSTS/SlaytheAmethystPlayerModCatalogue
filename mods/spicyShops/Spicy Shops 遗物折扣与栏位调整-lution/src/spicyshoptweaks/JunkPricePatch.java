package spicyshoptweaks;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.cards.AbstractCard;

/** “废品”词缀：价格改为 0（免费），原模组为 0.1x。 */
@SpirePatch2(
        cls = "SpicyShops.cardMods.JunkCMod",
        method = "getPriceMod",
        paramtypez = { AbstractCard.class }
)
public final class JunkPricePatch {

    private JunkPricePatch() {
    }

    @SpirePostfixPatch
    public static float Postfix() {
        return 0.0f;
    }
}
