package wizardrobe.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;

/** NeowEvent.pickCard is not the only consumer: every activated NeowReward
 * also polls the shared grid. Only the owning relic may consume its selection. */
@SpirePatch2(cls="com.megacrit.cardcrawl.neow.NeowReward", method="update", paramtypez={})
public final class NeowRewardGridOwnershipPatch {
    @SpirePrefixPatch
    public static SpireReturn<Void> Prefix() {
        return RelicGridPurgeSafetyPatch.ownedGrid() ? SpireReturn.Return() : SpireReturn.Continue();
    }
}
