package spicyshoptweaks;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.shop.StoreRelic;

/** 每帧把带折扣标记的遗物价格刷新成修改后的数值。 */
@SpirePatch2(
        cls = "com.megacrit.cardcrawl.shop.StoreRelic",
        method = "update",
        paramtypez = { float.class }
)
public final class StoreRelicUpdatePatch {

    private StoreRelicUpdatePatch() {
    }

    @SpirePostfixPatch
    public static void Postfix(StoreRelic __instance) {
        PriceHelper.refreshPrice(__instance);
    }
}
