package spicyshopsgen;

import SpicyShops.SpicyShops;
import SpicyShops.patches.SpicyRelicPatches;
import SpicyShops.util.HelperClass;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.PowerTip;
import com.megacrit.cardcrawl.shop.StoreRelic;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * 在 Spicy Shops 的遗物打折逻辑之后再补几个“附带诅咒 / 不可辨识”的遗物。
 *
 * 原版每店每类只掷一次 33%，所以每店最多 1 个附带诅咒的遗物和 1 个不可辨识的遗物。
 * 这里把上限提高到 2 个，并且每次追加尝试都有 50% 的成功率。
 */
final class RelicExtras {

    /** StoreRelic -> 变成“不可辨识”之前的原始提示文本 */
    private static final Map<StoreRelic, ArrayList<PowerTip>> unidOriginalTips = new IdentityHashMap<>();

    private static Field storedPTsField;
    private static Field cruseTradeField;
    private static Field unidTradeField;
    private static boolean fieldsLookedUp = false;

    private RelicExtras() {
    }

    /** 由 SpicyRelicPatches$InitHook.patch 的后置补丁调用 */
    static void run(ArrayList<?> relicList) {
        ArrayList<StoreRelic> relics = asRelicList(relicList);
        if (relics == null || relics.isEmpty()) {
            return;
        }
        unidOriginalTips.clear();

        // 父模组刚把某个遗物变成“不可辨识”，它原本的提示文本还暂存在 storedPTs 里
        ArrayList<PowerTip> parentStored = storedPTs();
        for (StoreRelic store : relics) {
            if (store == null || store.relic == null) {
                continue;
            }
            if (modifier(store) != SpicyRelicPatches.Modifiers.UNIDENTIFIABLE) {
                continue;
            }
            ArrayList<PowerTip> copy = new ArrayList<>();
            if (parentStored != null) {
                copy.addAll(parentStored);
            }
            unidOriginalTips.put(store, copy);
        }

        int cursed = 0;
        int unidentifiable = 0;
        for (StoreRelic store : relics) {
            if (store == null || store.relic == null) {
                continue;
            }
            if (SpicyRelicPatches.ShopRelicFields.bonusCard.get(store) != null) {
                cursed++;
            }
            if (modifier(store) == SpicyRelicPatches.Modifiers.UNIDENTIFIABLE) {
                unidentifiable++;
            }
        }

        while (cursed < GenConfig.MAX_CURSED_RELICS
                && AbstractDungeon.merchantRng.randomBoolean(GenConfig.RELIC_EXTRA_CHANCE)) {
            StoreRelic store = pickCandidate(relics);
            if (store == null) {
                break;
            }
            if (!addCurse(store)) {
                break;
            }
            cursed++;
        }

        while (unidentifiable < GenConfig.MAX_UNIDENTIFIABLE_RELICS
                && AbstractDungeon.merchantRng.randomBoolean(GenConfig.RELIC_EXTRA_CHANCE)) {
            StoreRelic store = pickCandidate(relics);
            if (store == null) {
                break;
            }
            addUnidentifiable(store);
            unidentifiable++;
        }
    }

    /** 买下“不可辨识”的遗物后，把它的原始提示文本还回去 */
    static void restoreUnidentifiableTips(StoreRelic store) {
        if (store == null || store.relic == null) {
            return;
        }
        ArrayList<PowerTip> saved = unidOriginalTips.get(store);
        if (saved == null) {
            return;
        }
        if (AbstractDungeon.getCurrRoom() == null
                || !AbstractDungeon.getCurrRoom().relics.contains(store.relic)) {
            // 没买成（金币不够之类的），下次再处理
            return;
        }
        store.relic.tips.clear();
        store.relic.tips.addAll(saved);
        unidOriginalTips.remove(store);
    }

    private static StoreRelic pickCandidate(ArrayList<StoreRelic> relics) {
        ArrayList<StoreRelic> candidates = new ArrayList<>();
        for (StoreRelic store : relics) {
            if (store == null || store.relic == null || store.isPurchased) {
                continue;
            }
            if (SpicyRelicPatches.ShopRelicFields.bonusCard.get(store) != null) {
                continue;
            }
            if (modifier(store) != SpicyRelicPatches.Modifiers.NONE) {
                continue;
            }
            candidates.add(store);
        }
        if (candidates.isEmpty()) {
            return null;
        }
        return candidates.get(AbstractDungeon.merchantRng.random(0, candidates.size() - 1));
    }

    private static boolean addCurse(StoreRelic store) {
        String cardId = HelperClass.getRandomItem(SpicyShops.vanillaCurses, AbstractDungeon.merchantRng);
        if (cardId == null) {
            return false;
        }
        AbstractCard curse = CardLibrary.getCard(cardId);
        if (curse == null) {
            return false;
        }
        curse = curse.makeCopy();

        SpicyRelicPatches.ShopRelicFields.bonusCard.set(store, curse);
        store.price = (int) ((float) store.price * 0.4f);

        String[] text = tradeText("cruseTrade");
        if (text != null && text.length > 1) {
            store.relic.tips.add(new PowerTip(text[0],
                    text[1] + " NL ( " + FontHelper.colorString(curse.name, "r") + " )"));
        }
        SpicyShops.logger.info(store.relic.name + " has a curse (" + curse.name
                + ") attached to it for a discount. Original cost: " + store.price);
        return true;
    }

    private static void addUnidentifiable(StoreRelic store) {
        ArrayList<PowerTip> original = new ArrayList<>(store.relic.tips);
        unidOriginalTips.put(store, original);

        SpicyRelicPatches.SpicyRelicFields.modifier.set(
                store.relic, SpicyRelicPatches.Modifiers.UNIDENTIFIABLE);
        store.price = (int) ((float) store.price * 0.5f);
        store.relic.tips.clear();

        String[] text = tradeText("unidTrade");
        if (text != null && text.length > 1) {
            store.relic.tips.add(new PowerTip(text[0], text[1]));
        }
        SpicyShops.logger.info("Nice try ;) is unidentifiable for a discount. Original cost: " + store.price);
    }

    private static SpicyRelicPatches.Modifiers modifier(StoreRelic store) {
        return SpicyRelicPatches.SpicyRelicFields.modifier.get(store.relic);
    }

    @SuppressWarnings("unchecked")
    private static ArrayList<StoreRelic> asRelicList(Object value) {
        return value instanceof ArrayList ? (ArrayList<StoreRelic>) value : null;
    }

    @SuppressWarnings("unchecked")
    private static ArrayList<PowerTip> storedPTs() {
        try {
            lookupFields();
            if (storedPTsField == null) {
                return null;
            }
            Object value = storedPTsField.get(null);
            return value instanceof ArrayList ? (ArrayList<PowerTip>) value : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String[] tradeText(String fieldName) {
        try {
            lookupFields();
            Field field = "cruseTrade".equals(fieldName) ? cruseTradeField : unidTradeField;
            if (field == null) {
                return null;
            }
            Object value = field.get(null);
            return value instanceof String[] ? (String[]) value : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void lookupFields() {
        if (fieldsLookedUp) {
            return;
        }
        fieldsLookedUp = true;
        try {
            storedPTsField = SpicyRelicPatches.class.getDeclaredField("storedPTs");
            storedPTsField.setAccessible(true);
        } catch (Throwable ignored) {
            storedPTsField = null;
        }
        try {
            cruseTradeField = SpicyRelicPatches.class.getDeclaredField("cruseTrade");
            cruseTradeField.setAccessible(true);
        } catch (Throwable ignored) {
            cruseTradeField = null;
        }
        try {
            unidTradeField = SpicyRelicPatches.class.getDeclaredField("unidTrade");
            unidTradeField.setAccessible(true);
        } catch (Throwable ignored) {
            unidTradeField = null;
        }
    }
}
