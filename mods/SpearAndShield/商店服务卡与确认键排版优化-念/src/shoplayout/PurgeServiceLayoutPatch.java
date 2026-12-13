package shoplayout;

import com.evacipated.cardcrawl.modthespire.lib.ByRef;
import com.evacipated.cardcrawl.modthespire.lib.LineFinder;
import com.evacipated.cardcrawl.modthespire.lib.Matcher;
import com.evacipated.cardcrawl.modthespire.lib.SpireInsertLocator;
import com.evacipated.cardcrawl.modthespire.lib.SpireInsertPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.helpers.MathHelper;
import com.megacrit.cardcrawl.shop.ShopScreen;
import javassist.CtBehavior;

/**
 * Moves the vanilla card-removal service card next to the fusion service card and
 * keeps both the same size, so it no longer sits underneath the touch confirm button.
 */
@SpirePatch2(clz = ShopScreen.class, method = "updatePurgeCard", paramtypez = {})
public class PurgeServiceLayoutPatch {
    @SpireInsertPatch(locator = Locator.class)
    public static void Insert(@ByRef float[] ___purgeCardX, @ByRef float[] ___purgeCardY, float ___rugY) {
        ___purgeCardX[0] = ServiceLayout.purgeX();
        ___purgeCardY[0] = ServiceLayout.centerYPx(___rugY);
    }

    @SpirePostfixPatch
    public static void Postfix(@ByRef float[] ___purgeCardScale, boolean ___purgeHovered, boolean ___purgeAvailable) {
        boolean hovered = ___purgeHovered && ___purgeAvailable;
        float target = ServiceLayout.purgeScale(hovered);
        ___purgeCardScale[0] = MathHelper.cardScaleLerpSnap(___purgeCardScale[0], target);
    }

    public static class Locator extends SpireInsertLocator {
        @Override
        public int[] Locate(CtBehavior ctMethodToPatch) throws Exception {
            Matcher matcher = new Matcher.FieldAccessMatcher(ShopScreen.class, "purgeAvailable");
            return LineFinder.findInOrder(ctMethodToPatch, matcher);
        }
    }
}
