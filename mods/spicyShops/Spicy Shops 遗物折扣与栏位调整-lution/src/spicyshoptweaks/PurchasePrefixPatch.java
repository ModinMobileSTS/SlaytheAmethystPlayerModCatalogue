package spicyshoptweaks;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.shop.StoreRelic;

/** 购买前屏蔽原模组“失去药水栏位”的处理。 */
@SpirePatch2(
        cls = "com.megacrit.cardcrawl.shop.StoreRelic",
        method = "purchaseRelic",
        paramtypez = {}
)
public final class PurchasePrefixPatch {

    private PurchasePrefixPatch() {
    }

    @SpirePrefixPatch
    public static void Prefix(StoreRelic __instance) {
        PriceHelper.beforePurchase(__instance);
    }
}
