package spicyshoptweaks;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.shop.ShopScreen;
import com.megacrit.cardcrawl.shop.StoreRelic;

import java.util.ArrayList;

/** 记录商店遗物被打折前的原始价格。 */
@SpirePatch2(
        cls = "com.megacrit.cardcrawl.shop.ShopScreen",
        method = "initRelics",
        paramtypez = {}
)
public final class InitRelicsPatch {

    private InitRelicsPatch() {
    }

    @SpirePostfixPatch
    public static void Postfix(ShopScreen __instance, ArrayList<StoreRelic> ___relics) {
        PriceHelper.captureBasePrices(___relics);
    }
}
