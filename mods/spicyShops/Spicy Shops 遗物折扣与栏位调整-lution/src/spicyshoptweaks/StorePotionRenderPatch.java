package spicyshoptweaks;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.shop.StorePotion;

/** 绘制前再确认一次药水价格。 */
@SpirePatch2(
        cls = "com.megacrit.cardcrawl.shop.StorePotion",
        method = "render",
        paramtypez = { com.badlogic.gdx.graphics.g2d.SpriteBatch.class }
)
public final class StorePotionRenderPatch {

    private StorePotionRenderPatch() {
    }

    @SpirePrefixPatch
    public static void Prefix(StorePotion __instance) {
        PriceHelper.refreshPotionPrice(__instance);
    }
}
