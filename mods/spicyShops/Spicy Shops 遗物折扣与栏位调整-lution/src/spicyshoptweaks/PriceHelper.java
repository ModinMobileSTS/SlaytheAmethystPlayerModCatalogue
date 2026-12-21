package spicyshoptweaks;

import SpicyShops.patches.SpicyPotionPatches;
import SpicyShops.patches.SpicyRelicPatches;

import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.PowerTip;
import com.megacrit.cardcrawl.potions.PotionSlot;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.shop.StorePotion;
import com.megacrit.cardcrawl.shop.StoreRelic;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * 商店价格相关逻辑集中在这里：
 * <ul>
 *   <li>遗物：记录打折前的原始价格，按修改后的折扣重算（诅咒 0.5 折、不可辨识 2 折、药水栏位 +100）</li>
 *   <li>遗物：把“购买时失去药水栏位”改成“购买时获得一个药水栏位”，并改写提示文本</li>
 *   <li>药水：在原版 ±5% 随机浮动后的价格上乘以倍率（浓缩 1.2x、充裕 1.5x）</li>
 * </ul>
 */
public final class PriceHelper {

    private static final Logger logger = LogManager.getLogger("SpicyShopsTweaks");

    /** 附带诅咒的遗物：0.5 折，即原价的 5%（原模组为 40%） */
    private static final float CURSE_DISCOUNT = 0.05f;

    /** 不可辨识的遗物：2 折，即原价的 20%（原模组为 50%） */
    private static final float UNIDENTIFIABLE_DISCOUNT = 0.20f;

    /** 药水栏位：原模组是减 200 金，现在改成加 100 金 */
    private static final int POTION_SLOT_PRICE_DELTA = 100;

    /** 浓缩药水：1.2x（原模组 1.5x） */
    private static final float CONCENTRATED_PRICE_MULT = 1.2f;

    /** 充裕药水：1.5x（原模组 2.0x） */
    private static final float BIG_POTION_PRICE_MULT = 1.5f;

    /** 原模组三种语言里“失去药水栏位”提示的标题，用于兜底清理 */
    private static final String[] LEGACY_POTION_SLOT_HEADERS = {
            "Lose a Potion Slot",
            "Perdue d'un emplacement de potion",
            "Perte d'un emplacement de potion",
            "失去药水栏位"
    };

    /** StoreRelic -> 打折前的原始价格 */
    private static final Map<StoreRelic, Integer> basePrices = new IdentityHashMap<>();

    /** StorePotion -> 已经过原版 ±5% 随机浮动的价格 */
    private static final Map<StorePotion, Integer> potionBasePrices =
            Collections.synchronizedMap(new WeakHashMap<StorePotion, Integer>());

    private static StoreRelic pendingStore = null;
    private static AbstractRelic pendingRelic = null;
    private static boolean tipTextApplied = false;

    private PriceHelper() {
    }

    /** ShopScreen.initRelics 结束时记下每件遗物的原始价格（此时模组还没打折） */
    public static void captureBasePrices(ArrayList<StoreRelic> relics) {
        basePrices.clear();
        if (relics == null) {
            return;
        }
        for (StoreRelic relic : relics) {
            if (relic != null) {
                basePrices.put(relic, relic.price);
            }
        }
    }

    /** ShopScreen.initPotions 循环中记下每瓶药水的原始价格（含原版随机浮动） */
    public static void capturePotionBasePrice(StorePotion store) {
        if (store != null) {
            potionBasePrices.put(store, store.price);
        }
    }

    /** 根据遗物身上的 Spicy Shops 标记重新计算价格 */
    public static void refreshPrice(StoreRelic store) {
        if (store == null || store.relic == null) {
            return;
        }
        Integer base = basePrices.get(store);
        if (base == null) {
            return;
        }

        // 附带诅咒的遗物用 bonusCard 标记
        if (SpicyRelicPatches.ShopRelicFields.bonusCard.get(store) != null) {
            store.price = Math.max(1, Math.round(base * CURSE_DISCOUNT));
            return;
        }

        SpicyRelicPatches.Modifiers modifier =
                SpicyRelicPatches.SpicyRelicFields.modifier.get(store.relic);
        if (modifier == SpicyRelicPatches.Modifiers.UNIDENTIFIABLE) {
            store.price = Math.max(1, Math.round(base * UNIDENTIFIABLE_DISCOUNT));
        } else if (modifier == SpicyRelicPatches.Modifiers.POTION_SACRIFICE) {
            store.price = base + POTION_SLOT_PRICE_DELTA;
        }
    }

    /**
     * 带词缀的药水价格：在原版随机浮动后的价格上乘以倍率
     * （浓缩 1.2x、充裕 1.5x），所以仍然保留 ±5% 的浮动。
     */
    public static void refreshPotionPrice(StorePotion store) {
        if (store == null || store.potion == null) {
            return;
        }
        boolean concentrated =
                SpicyPotionPatches.PotionUseField.isConcentrated.get(store.potion);
        boolean big = SpicyPotionPatches.PotionUseField.isBig.get(store.potion);
        if (!concentrated && !big) {
            return;
        }
        Integer captured = potionBasePrices.get(store);
        int base = captured != null ? captured : store.potion.getPrice();
        float multiplier = concentrated ? CONCENTRATED_PRICE_MULT : BIG_POTION_PRICE_MULT;
        store.price = Math.max(1, Math.round(base * multiplier));
    }

    /** 购买前：拦住原模组“失去药水栏位”的逻辑 */
    public static void beforePurchase(StoreRelic store) {
        pendingStore = null;
        pendingRelic = null;
        if (store == null || store.relic == null) {
            return;
        }
        if (SpicyRelicPatches.SpicyRelicFields.modifier.get(store.relic)
                != SpicyRelicPatches.Modifiers.POTION_SACRIFICE) {
            return;
        }
        // 临时改成 NONE，原模组购买逻辑里的 switch 就不会销毁药水、削减栏位了
        SpicyRelicPatches.SpicyRelicFields.modifier.set(
                store.relic, SpicyRelicPatches.Modifiers.NONE);
        pendingStore = store;
        pendingRelic = store.relic;
    }

    /** 购买后：真的买到了就加一个药水栏位，没买到则还原 */
    public static void afterPurchase(StoreRelic store) {
        if (pendingStore == null || pendingStore != store || pendingRelic == null) {
            return;
        }
        AbstractRelic relic = pendingRelic;
        pendingStore = null;
        pendingRelic = null;

        boolean bought = AbstractDungeon.getCurrRoom() != null
                && AbstractDungeon.getCurrRoom().relics.contains(relic);
        if (!bought) {
            // 金币不够，购买失败，恢复标记，下次还能正常显示
            SpicyRelicPatches.SpicyRelicFields.modifier.set(
                    relic, SpicyRelicPatches.Modifiers.POTION_SACRIFICE);
            return;
        }

        removeModifierTip(relic);

        AbstractDungeon.player.potionSlots += 1;
        AbstractDungeon.player.potions.add(
                new PotionSlot(AbstractDungeon.player.potions.size()));
    }

    private static void removeModifierTip(AbstractRelic relic) {
        if (relic == null || relic.tips == null) {
            return;
        }
        String header = potionSlotTip()[0];
        Iterator iterator = relic.tips.iterator();
        while (iterator.hasNext()) {
            Object next = iterator.next();
            if (!(next instanceof PowerTip)) {
                continue;
            }
            PowerTip tip = (PowerTip) next;
            if (tip.header == null) {
                continue;
            }
            if (tip.header.equalsIgnoreCase(header) || isLegacyPotionSlotHeader(tip.header)) {
                iterator.remove();
            }
        }
    }

    private static boolean isLegacyPotionSlotHeader(String header) {
        for (String legacy : LEGACY_POTION_SLOT_HEADERS) {
            if (legacy.equalsIgnoreCase(header)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 替换 Spicy Shops 里写死的“失去药水栏位”提示文本。
     * 该文本是 SpicyRelicPatches 的私有静态字段 potTrade，在创建提示前改掉它，
     * 原模组就会直接使用新文本，购买时的清理逻辑也仍然对得上。
     */
    public static void applyPotionSlotTipText() {
        if (tipTextApplied) {
            return;
        }
        tipTextApplied = true;
        try {
            Field field = Class.forName("SpicyShops.patches.SpicyRelicPatches")
                    .getDeclaredField("potTrade");
            field.setAccessible(true);
            Object value = field.get(null);
            if (!(value instanceof String[])) {
                return;
            }
            String[] target = (String[]) value;
            String[] text = potionSlotTip();
            if (target.length > 0) {
                target[0] = text[0];
            }
            if (target.length > 1) {
                target[1] = text[1];
            }
        } catch (Throwable t) {
            logger.warn("无法替换 Spicy Shops 的药水栏位提示文本", t);
        }
    }

    /** { 标题, 描述 } */
    private static String[] potionSlotTip() {
        if (Settings.language == Settings.GameLanguage.ZHS) {
            return new String[]{
                    "获得一个药水栏位",
                    "这件遗物更贵，但购买时会 #y额外获得一个药水栏位 。"
            };
        }
        if (Settings.language == Settings.GameLanguage.FRA) {
            return new String[]{
                    "Gagnez un emplacement",
                    "Cette relique coute plus cher, mais vous gagnez un #yEmplacement #yde #ypotion supplementaire en l'achetant."
            };
        }
        return new String[]{
                "Gain a Potion Slot",
                "This relic costs extra gold, but you will gain an additional #yPotion #ySlot when you buy it."
        };
    }
}
