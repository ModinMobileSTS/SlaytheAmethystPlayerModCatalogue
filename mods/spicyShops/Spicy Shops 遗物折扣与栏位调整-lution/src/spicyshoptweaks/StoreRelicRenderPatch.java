package spicyshoptweaks;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.shop.StoreRelic;

/** 绘制前再确认一次价格，保证显示的就是修改后的价格。 */
@SpirePatch2(
        cls = "com.megacrit.cardcrawl.shop.StoreRelic",
        method = "render",
        paramtypez = { com.badlogic.gdx.graphics.g2d.SpriteBatch.class }
)
public final class StoreRelicRenderPatch {

    private StoreRelicRenderPatch() {
    }

    @SpirePrefixPatch
    public static void Prefix(StoreRelic __instance) {
        PriceHelper.refreshPrice(__instance);
    }
}
