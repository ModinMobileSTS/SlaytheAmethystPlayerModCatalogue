package wizardrobe.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.rooms.RestRoom;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardBrieflyEffect;
import guardian.GuardianMod;
import guardian.cards.AbstractGuardianCard;
import guardian.vfx.SocketGemEffect;
import wizardrobe.cards.PunchedSocketsModifier;

/**
 * Routes the vanilla gem-socketing flow: validates every insertion (native or punched) and lets gems
 * be socketed into punched non-Guardian cards. Invalid attempts restart the gem selection instead of crashing.
 */
@SpirePatch2(cls = "guardian.vfx.SocketGemEffect", method = "update", paramtypez = {})
public final class PunchedSocketInsertPatch {
    private PunchedSocketInsertPatch() {
    }

    @SpirePrefixPatch
    public static void Prefix(SocketGemEffect __instance) {
        if (AbstractDungeon.isScreenUp || !__instance.socketSelect && !__instance.confirmSelect || AbstractDungeon.gridSelectScreen.selectedCards.isEmpty()) {
            return;
        }
        AbstractCard card = AbstractDungeon.gridSelectScreen.selectedCards.get(0);
        PunchedSocketsModifier sockets = PunchedSocketsModifier.get(card);
        if (sockets != null) {
            sockets.sanitize(card);
        }
        if (!(PunchedSocketsModifier.isSafeHost(card) && PunchedSocketsModifier.isSafeGem(__instance.gemChosen) && card != __instance.gemChosen
                && AbstractDungeon.player != null && AbstractDungeon.player.masterDeck.contains(card) && AbstractDungeon.player.masterDeck.contains(__instance.gemChosen))) {
            PunchedSocketInsertPatch.retry(__instance);
            return;
        }
        if (sockets != null && sockets.hasEmptySocket()) {
            if (!sockets.insert(card, __instance.gemChosen)) {
                PunchedSocketInsertPatch.retry(__instance);
                return;
            }
            AbstractDungeon.effectsQueue.add(new ShowCardBrieflyEffect(card.makeStatEquivalentCopy()));
            if (AbstractDungeon.getCurrRoom() instanceof RestRoom) {
                ((RestRoom) AbstractDungeon.getCurrRoom()).fadeIn();
            }
            AbstractDungeon.gridSelectScreen.selectedCards.clear();
            GuardianMod.gridScreenForSockets = false;
            __instance.socketSelect = false;
            __instance.confirmSelect = false;
            return;
        }
        if (!(card instanceof AbstractGuardianCard)) {
            PunchedSocketInsertPatch.retry(__instance);
            return;
        }
        AbstractGuardianCard nativeCard = (AbstractGuardianCard) card;
        if (nativeCard.socketCount == null || nativeCard.sockets == null || nativeCard.socketCount <= nativeCard.sockets.size()) {
            PunchedSocketInsertPatch.retry(__instance);
        }
    }

    private static void retry(SocketGemEffect effect) {
        AbstractDungeon.gridSelectScreen.selectedCards.clear();
        effect.socketSelect = false;
        effect.confirmSelect = false;
        effect.gemChosen = null;
        GuardianMod.gridScreenForSockets = false;
        CardGroup gems = GuardianMod.getGemCards();
        GuardianMod.gridScreenForGems = effect.gemSelect = !gems.isEmpty();
        if (effect.gemSelect) {
            AbstractDungeon.gridSelectScreen.open(gems, 1, SocketGemEffect.TEXT[3], false, false, true, false);
        }
    }
}
