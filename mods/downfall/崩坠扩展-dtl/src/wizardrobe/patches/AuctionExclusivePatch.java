package wizardrobe.patches;

import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import java.util.ArrayList;
import java.util.List;
import wizardrobe.GemRules;
import wizardrobe.relics.HolePuncher;

/** Campfire Auction exclusive lot: 30% chance per auction to offer the Hole Puncher relic. */
public final class AuctionExclusivePatch {
    private static final float CHANCE = 0.3f;

    private AuctionExclusivePatch() {
    }

    public static List<?> addExclusive(List<?> __result) {
        if (!(GemRules.auctionLoaded() && GemRules.enabled(GemRules.AUCTION) && AbstractDungeon.player != null
                && AbstractDungeon.eventRng != null && AbstractDungeon.eventRng.randomBoolean(CHANCE))) {
            return __result;
        }
        return AuctionExclusivePatch.appendLot(__result);
    }

    public static List<?> appendLot(List<?> original) {
        try {
            Class<?> loot = Class.forName("campfireauction.Loot", false, AuctionExclusivePatch.class.getClassLoader());
            Class<?> itemType = Class.forName("campfireauction.Loot$Item", false, loot.getClassLoader());
            Object item = itemType.getConstructor().newInstance();
            HolePuncher relic = new HolePuncher();
            int price = ((Number) loot.getMethod("auctionRelicHidden", int.class).invoke(null, 300)).intValue();
            itemType.getField("isRelic").setBoolean(item, true);
            itemType.getField("name").set(item, relic.name);
            itemType.getField("tag").set(item, "稀有遗物 · 独家拍卖");
            itemType.getField("hiddenPrice").setInt(item, price);
            itemType.getField("relic").set(item, relic);
            ArrayList<Object> result = new ArrayList<Object>();
            if (original != null) {
                result.addAll(original);
            }
            result.add(item);
            return result;
        } catch (LinkageError | ReflectiveOperationException e) {
            System.err.println("[崩坠扩展] 篝火拍卖会接口不匹配，保留原拍品: " + e);
            return original;
        }
    }
}
