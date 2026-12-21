package spicyshoptweaks;

import com.evacipated.cardcrawl.modthespire.lib.LineFinder;
import com.evacipated.cardcrawl.modthespire.lib.Matcher;
import com.evacipated.cardcrawl.modthespire.lib.SpireInsertLocator;
import com.evacipated.cardcrawl.modthespire.lib.SpireInsertPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.megacrit.cardcrawl.shop.StorePotion;

import java.util.ArrayList;

import javassist.CtBehavior;

/**
 * 记录药水在商店里的原始价格。
 * 插在 initPotions 循环体末尾（this.potions.add(potion) 之前）：
 * 此时原版的 ±5% 随机浮动已经作用在 price 上，而模组的倍率还没乘上去，
 * 所以带词缀的药水可以沿用这次随机结果。
 */
@SpirePatch2(
        cls = "com.megacrit.cardcrawl.shop.ShopScreen",
        method = "initPotions",
        paramtypez = {}
)
public final class PotionBasePricePatch {

    private PotionBasePricePatch() {
    }

    @SpireInsertPatch(locator = Locator.class, localvars = { "potion" })
    public static void Insert(StorePotion potion) {
        PriceHelper.capturePotionBasePrice(potion);
    }

    public static class Locator extends SpireInsertLocator {

        @Override
        public int[] Locate(CtBehavior ctMethodToPatch) throws Exception {
            Matcher.MethodCallMatcher matcher =
                    new Matcher.MethodCallMatcher(ArrayList.class, "add");
            return LineFinder.findInOrder(ctMethodToPatch, matcher);
        }
    }
}
