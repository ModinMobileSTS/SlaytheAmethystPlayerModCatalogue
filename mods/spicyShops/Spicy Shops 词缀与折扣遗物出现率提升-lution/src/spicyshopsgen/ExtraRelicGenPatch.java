package spicyshopsgen;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.shop.ShopScreen;

import java.util.ArrayList;

/**
 * 在 Spicy Shops 给遗物打折（附带诅咒 / 不可辨识）之后，再补几个同类遗物，
 * 把每店的数量上限从 1 个提高到 2 个、概率也一并提高。
 */
@SpirePatch2(
        cls = "SpicyShops.patches.SpicyRelicPatches$InitHook",
        method = "patch",
        paramtypez = { ShopScreen.class, ArrayList.class, ArrayList.class, ArrayList.class }
)
public final class ExtraRelicGenPatch {

    private ExtraRelicGenPatch() {
    }

    @SpirePostfixPatch
    public static void Postfix(Object[] __args) {
        if (__args == null || __args.length < 4) {
            return;
        }
        RelicExtras.run((ArrayList<?>) __args[3]);
    }
}
