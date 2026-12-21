package spicyshopsgen;

import SpicyShops.patches.SpicyPotionPatches;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.potions.AbstractPotion;
import com.megacrit.cardcrawl.shop.ShopScreen;
import com.megacrit.cardcrawl.shop.StorePotion;

import java.lang.reflect.Method;
import java.util.ArrayList;

/**
 * 词缀药水出现概率提高。
 *
 * Spicy Shops 对每瓶药水掷一次 roll=random(1.0)，roll&gt;0.75 才会带词缀（25%），
 * 其中 roll&lt;0.9 且可浓缩的是“浓缩”，否则是“充裕”。
 * 这里对还没带词缀的药水再掷一次，概率 50%；如果整店一瓶都没有，则保底随机一瓶。
 */
@SpirePatch2(
        cls = "SpicyShops.patches.SpicyPotionPatches$PotionModifierGen",
        method = "patch",
        paramtypez = { ShopScreen.class, ArrayList.class }
)
public final class ExtraPotionGenPatch {

    /** Spicy Shops 的 private static boolean canBeConcentrated(AbstractPotion) */
    private static Method canBeConcentratedMethod;
    private static boolean canBeConcentratedLookedUp = false;

    private ExtraPotionGenPatch() {
    }

    @SpirePostfixPatch
    public static void Postfix(Object[] __args) {
        if (__args == null || __args.length < 2) {
            return;
        }
        Object arg = __args[1];
        if (!(arg instanceof ArrayList)) {
            return;
        }
        ArrayList<?> potions = (ArrayList<?>) arg;
        if (potions.isEmpty()) {
            return;
        }

        boolean any = false;
        for (Object entry : potions) {
            if (!(entry instanceof StorePotion)) {
                continue;
            }
            StorePotion store = (StorePotion) entry;
            if (store.potion == null) {
                continue;
            }
            if (hasModifier(store.potion)) {
                any = true;
                continue;
            }
            if (AbstractDungeon.merchantRng.random(1.0f) < GenConfig.POTION_EXTRA_CHANCE) {
                applyModifier(store);
                any = true;
            }
        }

        // 保底：整店至少一瓶带词缀
        if (!any) {
            Object entry = potions.get(AbstractDungeon.merchantRng.random(0, potions.size() - 1));
            if (entry instanceof StorePotion && ((StorePotion) entry).potion != null) {
                applyModifier((StorePotion) entry);
            }
        }
    }

    private static boolean hasModifier(AbstractPotion potion) {
        return Boolean.TRUE.equals(SpicyPotionPatches.PotionUseField.isConcentrated.get(potion))
                || Boolean.TRUE.equals(SpicyPotionPatches.PotionUseField.isBig.get(potion));
    }

    private static void applyModifier(StorePotion store) {
        boolean concentrated = canBeConcentrated(store.potion)
                && AbstractDungeon.merchantRng.random(1.0f) < GenConfig.POTION_CONCENTRATED_CHANCE;
        if (concentrated) {
            store.price = (int) ((float) store.price * 1.5f);
            SpicyPotionPatches.PotionUseField.isConcentrated.set(store.potion, true);
            store.potion.initializeData();
        } else {
            store.price = (int) ((float) store.price * 2.0f);
            SpicyPotionPatches.PotionUseField.isBig.set(store.potion, true);
        }
    }

    private static boolean canBeConcentrated(AbstractPotion potion) {
        try {
            if (!canBeConcentratedLookedUp) {
                canBeConcentratedLookedUp = true;
                canBeConcentratedMethod = Class
                        .forName("SpicyShops.patches.SpicyPotionPatches$PotionModifierGen")
                        .getDeclaredMethod("canBeConcentrated", AbstractPotion.class);
                canBeConcentratedMethod.setAccessible(true);
            }
            if (canBeConcentratedMethod == null) {
                return false;
            }
            return Boolean.TRUE.equals(canBeConcentratedMethod.invoke(null, potion));
        } catch (Throwable ignored) {
            return false;
        }
    }
}
