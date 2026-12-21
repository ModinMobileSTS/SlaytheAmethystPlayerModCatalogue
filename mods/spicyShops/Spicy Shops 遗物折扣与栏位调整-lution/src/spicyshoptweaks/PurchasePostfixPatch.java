package spicyshoptweaks;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.shop.StoreRelic;

/** 购买后：成功买到则获得一个药水栏位。 */
@SpirePatch2(
        cls = "com.megacrit.cardcrawl.shop.StoreRelic",
        method = "purchaseRelic",
        paramtypez = {}
)
public final class PurchasePostfixPatch {

    private PurchasePostfixPatch() {
    }

    @SpirePostfixPatch
    public static void Postfix(StoreRelic __instance) {
        PriceHelper.afterPurchase(__instance);
    }
}
