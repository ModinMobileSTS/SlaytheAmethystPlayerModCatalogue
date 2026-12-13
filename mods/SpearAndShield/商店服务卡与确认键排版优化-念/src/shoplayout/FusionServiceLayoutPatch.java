package shoplayout;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.shop.ShopScreen;

/** Places the fusion service card in the right slot while the shop is drawn. */
@SpirePatch2(clz = ShopScreen.class, method = "render", paramtypez = { SpriteBatch.class })
public class FusionServiceLayoutPatch {
    @SpirePrefixPatch
    public static void Prefix(ShopScreen __instance, float ___rugY) {
        ServiceLayout.applyFusionLayout(__instance, ___rugY);
    }
}
