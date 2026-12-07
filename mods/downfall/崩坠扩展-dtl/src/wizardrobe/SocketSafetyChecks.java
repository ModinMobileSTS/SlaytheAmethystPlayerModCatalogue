package wizardrobe;

import basemod.helpers.CardModifierManager;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.cards.curses.Regret;
import com.megacrit.cardcrawl.cards.red.Strike_Red;
import com.megacrit.cardcrawl.cards.status.Burn;
import com.megacrit.cardcrawl.helpers.BlightHelper;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import guardian.GuardianMod;
import guardian.cards.AbstractGuardianCard;
import guardian.cards.Strike_Guardian;
import java.util.ArrayList;
import java.util.List;
import wizardrobe.blights.GemHunter;
import wizardrobe.cards.PunchedSocketsModifier;
import wizardrobe.patches.AuctionExclusivePatch;
import wizardrobe.relics.HolePuncher;
import wizardrobe.relics.KnowledgeBase;
import wizardrobe.relics.SevenStarGift;

/** Startup self-checks: fail fast (instead of silently misbehaving) if socket or Gem Hunter rules regress. */
final class SocketSafetyChecks {
    private SocketSafetyChecks() {
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException("Socket safety regression: " + message);
        }
    }

    static void run() {
        Regret curse = new Regret();
        Burn status = new Burn();
        AbstractCard gem = CardLibrary.getCard("Guardian:Gem_Red").makeCopy();
        check(!PunchedSocketsModifier.canPunch(curse), "curse accepted");
        check(!PunchedSocketsModifier.canPunch(status), "status accepted");
        check(!PunchedSocketsModifier.canPunch(gem), "gem accepted");
        check(PunchedSocketsModifier.isSafeGem(gem), "plain gem rejected");
        Strike_Red unplayable = new Strike_Red();
        unplayable.cost = -2;
        check(!PunchedSocketsModifier.canPunch(unplayable), "unplayable accepted");
        Strike_Red strike = new Strike_Red();
        for (int i = 0; i < 5; ++i) {
            check(PunchedSocketsModifier.punch(strike), "legal punch rejected");
        }
        check(!PunchedSocketsModifier.punch(strike), "sixth punch accepted");
        PunchedSocketsModifier mod = PunchedSocketsModifier.get(strike);
        mod.gems.add(GuardianMod.socketTypes.RED);
        AbstractCard copy = strike.makeStatEquivalentCopy();
        PunchedSocketsModifier copied = PunchedSocketsModifier.get(copy);
        check(copied != null && copied.punches == 5 && copied.gems.size() == 1, "copy lost socket state");
        copied.gems.clear();
        check(mod.gems.size() == 1, "copy shared gem list");
        PunchedSocketsModifier legacy = new PunchedSocketsModifier();
        legacy.punches = 1;
        legacy.gems.add(GuardianMod.socketTypes.RED);
        CardModifierManager.modifiers(gem).add(legacy);
        check(!PunchedSocketsModifier.isSafeGem(gem), "nested gem ingredient accepted");
        check(!mod.insert(strike, (AbstractGuardianCard) gem), "nested insert accepted");
        check(!mod.insert(gem, (AbstractGuardianCard) gem), "self insert accepted");
        CardGroup oldDeck = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
        oldDeck.addToBottom(gem);
        PunchedSocketsModifier.repairGroup(oldDeck);
        check(PunchedSocketsModifier.get(gem) == null && legacy.punches == 0 && legacy.gems.isEmpty(), "legacy gem modifier not cleaned");
        check(PunchedSocketsModifier.isSafeGem(gem), "cleaned gem unusable");
        mod.punches = 1;
        mod.gems.add(GuardianMod.socketTypes.RED);
        check(GemRules.hasGem(strike), "punched gem not detected");
        check(!GemRules.hasGem(copy), "empty punched sockets counted as gems");
        check(GemRules.multiplier(strike) == GemRules.GEM_MULTIPLIER && GemRules.multiplier(copy) == GemRules.NO_GEM_MULTIPLIER, "gem hunter multipliers incorrect");
        // Ceiling rounding: 5*0.7=3.5 -> 4, 6*0.7=4.2 -> 5, 6*1.3=7.8 -> 8, and exact products must not overshoot.
        check(GemRules.scaled(5.0f, copy) == 4.0f, "ungemmed ceiling rounding incorrect");
        check(GemRules.scaled(6.0f, copy) == 5.0f, "ungemmed ceiling rounding incorrect (6)");
        check(GemRules.scaled(6.0f, strike) == 8.0f, "gemmed ceiling rounding incorrect");
        check(GemRules.scaled(10.0f, strike) == 13.0f, "gemmed float rounding overshoot");
        check(GemRules.scaled(10.0f, copy) == 7.0f, "ungemmed float rounding overshoot");
        check(GemRules.scaled(0.0f, copy) == 0.0f && GemRules.scaled(-3.0f, copy) == -3.0f, "zero/negative damage altered");
        Strike_Guardian nativeCard = new Strike_Guardian();
        check(!GemRules.hasGem(nativeCard), "unsocketed native card counted as gemmed");
        nativeCard.sockets.add(GuardianMod.socketTypes.RED);
        check(GemRules.hasGem(nativeCard), "native gem not detected");
        check(BlightHelper.getBlight(GemHunter.ID) instanceof GemHunter, "gem hunter save/load factory missing");
        check(BlightHelper.getBlight(wizardrobe.blights.Gemification.ID) instanceof wizardrobe.blights.Gemification, "gemification factory missing");
        for (int n = 2; n <= 5; n++) {
            PunchedSocketsModifier.punch(strike);
            mod.gems.add(GuardianMod.socketTypes.RED);
            check(GemRules.gemCount(strike) == n, "gem count " + n);
            check(GemRules.scaled(10f, strike) == 13 && GemRules.scaled(10f, strike, false, true) == 10 + n
                    && GemRules.scaled(10f, strike, true, true) == 13 + n, "gem damage " + n);
        }
        nativeCard.sockets.add(GuardianMod.socketTypes.BLUE);
        check(GemRules.gemCount(nativeCard) == 2, "native gem count");
        check(GemRules.scaled(10f, nativeCard) == 13 && GemRules.scaled(10f, nativeCard, true, true) == 15, "native gem multiplier");
        for (int n = 0; n < 5; n++) nativeCard.sockets.add(GuardianMod.socketTypes.RED);
        check(GemRules.scaled(10f, nativeCard, true, true) == 18, "damage cap");
        com.megacrit.cardcrawl.cards.red.Defend_Red skill = new com.megacrit.cardcrawl.cards.red.Defend_Red();
        for (int n = 1; n <= 5; n++) {
            PunchedSocketsModifier.punch(skill);
            PunchedSocketsModifier.get(skill).gems.add(GuardianMod.socketTypes.RED);
            check(GemFeatures.gemBlock(skill) == n * 3, "skill block " + n);
        }
        check(GemRules.scaled(10f, skill, false, true) == 10 && GemRules.scaled(10f, skill, true, true) == 13,
                "skill received attack-only gem bonus");
        skill.type = AbstractCard.CardType.POWER;
        check(GemRules.scaled(10f, skill, false, true) == 10 && GemRules.scaled(10f, skill, true, true) == 13,
                "power received attack-only gem bonus");
        check(GemFeatures.gemBlock(skill) == 30, "power block cap");
        skill.type = AbstractCard.CardType.ATTACK;
        check(GemFeatures.gemBlock(skill) == 0, "attack block");
        check(com.megacrit.cardcrawl.helpers.ModHelper.getMod(GemRules.HUNTER) != null, "hunter modifier factory");
        check(com.megacrit.cardcrawl.helpers.ModHelper.getMod(GemRules.GEM_POWER) != null, "gem power modifier factory");
        if (GemRules.auctionLoaded()) {
            List lots = AuctionExclusivePatch.appendLot(new ArrayList());
            check(lots.size() == 1, "exclusive auction lot construction failed");
            try {
                Object relic = lots.get(0).getClass().getField("relic").get(lots.get(0));
                check(relic instanceof HolePuncher, "auction lot is not hole puncher");
                int price = lots.get(0).getClass().getField("hiddenPrice").getInt(lots.get(0));
                check(price >= 202 && price <= 281, "auction hidden price not halved: " + price);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        }
        System.out.println("[wizardrobe] GemFeatureChecks PASSED: empty/native/punched gems, independent hunter and attack-only gem power bonuses, ceiling rounding, blight factory, optional auction lot");
        SevenStarGift gift = new SevenStarGift();
        check(gift.savedType() == KnowledgeBase.SavedOffer.class, "gift save type unavailable");
        System.out.println("[wizardrobe] SocketSafetyChecks PASSED: invalid hosts, nesting, self-insert, cap, copy, legacy cleanup, gift save type");
    }
}
