package wizardrobe.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import guardian.cards.AbstractGuardianCard;
import wizardrobe.cards.PunchedSocketsModifier;

/** Guards Guardian's native addGemToSocket against invalid hosts/gems, nested gems and out-of-deck inserts. */
@SpirePatch2(cls = "guardian.cards.AbstractGuardianCard", method = "addGemToSocket", paramtypez = {AbstractGuardianCard.class, boolean.class})
public final class SafeNativeSocketInsertPatch {
    private SafeNativeSocketInsertPatch() {
    }

    @SpirePrefixPatch
    public static SpireReturn<Void> Prefix(AbstractGuardianCard __instance, Object[] __args) {
        AbstractGuardianCard gem = (AbstractGuardianCard) __args[0];
        boolean remove = (Boolean) __args[1];
        boolean deckOk = !remove || AbstractDungeon.player != null
                && AbstractDungeon.player.masterDeck.contains(gem) && AbstractDungeon.player.masterDeck.contains(__instance);
        boolean allowed = PunchedSocketsModifier.isSafeHost(__instance) && PunchedSocketsModifier.isSafeGem(gem) && gem != __instance
                && __instance.socketCount != null && __instance.socketCount > 0
                && __instance.sockets != null && __instance.sockets.size() < __instance.socketCount
                && deckOk;
        if (!allowed) {
            return SpireReturn.Return();
        }
        return SpireReturn.Continue();
    }
}
