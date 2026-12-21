package spicyshopsgen;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.shop.StoreRelic;

/**
 * Spicy Shops 只准备了一份“不可辨识遗物的原始提示文本”（storedPTs），
 * 一店里有多个不可辨识遗物时只能还原其中一个。
 * 这里在买下之后用我们自己记录的原始提示覆盖回去，多个遗物都能正确还原。
 */
@SpirePatch2(
        cls = "com.megacrit.cardcrawl.shop.StoreRelic",
        method = "purchaseRelic",
        paramtypez = {}
)
public final class UnidTipRestorePatch {

    private UnidTipRestorePatch() {
    }

    @SpirePostfixPatch
    public static void Postfix(StoreRelic __instance) {
        RelicExtras.restoreUnidentifiableTips(__instance);
    }
}
