package spicyshoptweaks;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.shop.ShopScreen;

/**
 * 商店初始化之前替换遗物提示文本，这样 Spicy Shops 创建提示时用的就是新文案。
 * （前缀必定先于原方法执行，而原模组的折扣逻辑在 ShopScreen.init 的后置补丁里。）
 */
@SpirePatch2(
        cls = "com.megacrit.cardcrawl.shop.ShopScreen",
        method = "init",
        paramtypez = { java.util.ArrayList.class, java.util.ArrayList.class }
)
public final class ShopInitTextPatch {

    private ShopInitTextPatch() {
    }

    @SpirePrefixPatch
    public static void Prefix(ShopScreen __instance) {
        PriceHelper.applyPotionSlotTipText();
    }
}
