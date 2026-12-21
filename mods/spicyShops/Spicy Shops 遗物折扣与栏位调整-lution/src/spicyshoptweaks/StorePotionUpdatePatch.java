package spicyshoptweaks;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.shop.StorePotion;

/** 每帧把带词缀的药水价格刷新为修改后的倍率。 */
@SpirePatch2(
        cls = "com.megacrit.cardcrawl.shop.StorePotion",
        method = "update",
        paramtypez = { float.class }
)
public final class StorePotionUpdatePatch {

    private StorePotionUpdatePatch() {
    }

    @SpirePostfixPatch
    public static void Postfix(StorePotion __instance) {
        PriceHelper.refreshPotionPrice(__instance);
    }
}
