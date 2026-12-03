package wizardrobe.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.cards.CardGroup;
import wizardrobe.cards.PunchedSocketsModifier;

/** Gem selection grid: gems that already carry sockets (native or punched) are never offered as ingredients. */
@SpirePatch2(cls = "guardian.GuardianMod", method = "getGemCards", paramtypez = {})
public final class SafeGemIngredientsPatch {
    private SafeGemIngredientsPatch() {
    }

    @SpirePostfixPatch
    public static CardGroup Postfix(CardGroup __result) {
        __result.group.removeIf(card -> !PunchedSocketsModifier.isSafeGem(card));
        return __result;
    }
}
