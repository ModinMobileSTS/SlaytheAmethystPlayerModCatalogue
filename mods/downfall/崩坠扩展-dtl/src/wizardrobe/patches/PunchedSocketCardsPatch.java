package wizardrobe.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import wizardrobe.cards.PunchedSocketsModifier;

/** Socket grid: only safe hosts are listed, and punched non-Guardian cards with empty sockets are added. */
@SpirePatch2(cls = "guardian.GuardianMod", method = "getSocketableCards", paramtypez = {})
public final class PunchedSocketCardsPatch {
    private PunchedSocketCardsPatch() {
    }

    @SpirePostfixPatch
    public static CardGroup Postfix(CardGroup __result) {
        __result.group.removeIf(card -> !PunchedSocketsModifier.isSafeHost(card));
        if (AbstractDungeon.player != null) {
            for (AbstractCard card : AbstractDungeon.player.masterDeck.group) {
                if (!PunchedSocketsModifier.isSafeHost(card)) continue;
                PunchedSocketsModifier sockets = PunchedSocketsModifier.get(card);
                if (sockets != null) {
                    sockets.sanitize(card);
                }
                if (sockets == null || !sockets.hasEmptySocket() || __result.contains(card)) continue;
                __result.addToBottom(card);
            }
        }
        return __result;
    }
}
