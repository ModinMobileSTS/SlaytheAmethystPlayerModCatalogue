package shoplayout;

import com.evacipated.cardcrawl.modthespire.lib.SpireField;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.megacrit.cardcrawl.shop.ShopScreen;

/** Extra per-shop state used by the service-card layout. */
@SpirePatch2(clz = ShopScreen.class, method = "<class>")
public class ShopLayoutFields {
    /** Animated scale of the fusion service card (0 = not initialised yet). */
    public static SpireField<Float> fuseScale = new SpireField<Float>(() -> Float.valueOf(0.0f));
}
