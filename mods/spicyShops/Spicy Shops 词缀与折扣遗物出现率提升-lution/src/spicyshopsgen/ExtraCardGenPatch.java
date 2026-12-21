package spicyshopsgen;

import SpicyShops.SpicyShops;
import SpicyShops.cardMods.AbstractSpicySaleCMod;
import SpicyShops.patches.SpicyCardPatches;
import basemod.helpers.CardModifierManager;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.shop.ShopScreen;

import java.util.ArrayList;

/**
 * 词缀卡牌出现数量提高。
 *
 * Spicy Shops 在 ShopScreen.init 里自己掷一次：词缀卡牌数量是
 * 1 + (roll&gt;0.49) + (roll&gt;0.74) + (roll&gt;0.9)，即 1~4 张。
 * 这里在它之后再补掷一次，把目标张数变成 2~5 张，不够就继续给剩下的卡加词缀，
 * 已经带词缀的卡不会被重复处理。
 */
@SpirePatch2(
        cls = "SpicyShops.patches.SpicyCardPatches$InitCardHook",
        method = "patch",
        paramtypez = { ShopScreen.class, ArrayList.class, ArrayList.class }
)
public final class ExtraCardGenPatch {

    private ExtraCardGenPatch() {
    }

    @SpirePostfixPatch
    public static void Postfix(Object[] __args) {
        if (__args == null || __args.length < 3) {
            return;
        }
        ArrayList<?> coloredCards = asList(__args[1]);
        ArrayList<?> colorlessCards = asList(__args[2]);

        ArrayList<AbstractCard> candidates = new ArrayList<>();
        addAll(candidates, coloredCards);
        addAll(candidates, colorlessCards);
        candidates.removeAll(SpicyCardPatches.spicyCards);

        int current = SpicyCardPatches.spicyCards.size();
        float roll = AbstractDungeon.merchantRng.random(1.0f);
        int target = GenConfig.MIN_CARD_MODS;
        if (roll > GenConfig.CARD_CHANCE_1) {
            target++;
        }
        if (roll > GenConfig.CARD_CHANCE_2) {
            target++;
        }
        if (roll > GenConfig.CARD_CHANCE_3) {
            target++;
        }
        if (target > GenConfig.MAX_CARD_MODS) {
            target = GenConfig.MAX_CARD_MODS;
        }

        int added = 0;
        while (current + added < target && !candidates.isEmpty()) {
            AbstractCard card = candidates.remove(
                    AbstractDungeon.merchantRng.random(0, candidates.size() - 1));
            ArrayList<AbstractSpicySaleCMod> applicable = applicableMods(card);
            if (applicable.isEmpty()) {
                continue;
            }
            AbstractSpicySaleCMod mod = applicable.get(
                    AbstractDungeon.merchantRng.random(0, applicable.size() - 1));
            SpicyCardPatches.spicyCards.add(card);
            CardModifierManager.addModifier(card, mod);
            card.price = (int) ((float) card.price * mod.getPriceMod(card));
            added++;
        }
    }

    private static ArrayList<AbstractSpicySaleCMod> applicableMods(AbstractCard card) {
        ArrayList<AbstractSpicySaleCMod> applicable = new ArrayList<>();
        for (AbstractSpicySaleCMod cmod : SpicyShops.cardMods) {
            if (cmod == null) {
                continue;
            }
            if (!Boolean.TRUE.equals(SpicyShops.enabledCMods.get(cmod.id()))) {
                continue;
            }
            if (!cmod.isApplicable(card)) {
                continue;
            }
            applicable.add(cmod);
        }
        return applicable;
    }

    private static ArrayList<?> asList(Object value) {
        return value instanceof ArrayList ? (ArrayList<?>) value : null;
    }

    @SuppressWarnings("unchecked")
    private static void addAll(ArrayList<AbstractCard> target, ArrayList<?> source) {
        if (source != null) {
            target.addAll((ArrayList<AbstractCard>) source);
        }
    }
}
