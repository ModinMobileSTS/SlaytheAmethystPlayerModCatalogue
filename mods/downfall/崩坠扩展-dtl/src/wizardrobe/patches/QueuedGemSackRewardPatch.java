package wizardrobe.patches;
import com.evacipated.cardcrawl.modthespire.lib.*;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.rewards.RewardItem;
import guardian.relics.SackOfGems;
import guardian.rewards.GemRewardButRelicRng;
import wizardrobe.StartingRelicQueue;
/** In Neow, noCardsInRewards suppresses the normal extra card row.
 * Native Sack removes the last row unconditionally; restore the fifth gem only for queued grants. */
@SpirePatch2(cls="guardian.relics.SackOfGems", method="onEquip", paramtypez={})
public final class QueuedGemSackRewardPatch {
    @SpirePostfixPatch public static void Postfix(SackOfGems __instance) {
        if (!StartingRelicQueue.isActive(__instance)) return;
        for (RewardItem reward : AbstractDungeon.getCurrRoom().rewards) {
            if (reward instanceof GemRewardButRelicRng && !AbstractDungeon.combatRewardScreen.rewards.contains(reward))
                AbstractDungeon.combatRewardScreen.rewards.add(reward);
        }
        AbstractDungeon.combatRewardScreen.positionRewards();
    }
}
