package wizardrobe.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.screens.CardRewardScreen;
import wizardrobe.relics.KnowledgeBase;

/** Knowledge Base / Seven-Star Gift: marks the extra offer as finished once its reward screen is closed. */
@SpirePatch2(clz = CardRewardScreen.class, method = "takeReward", paramtypez = {})
public final class BronzeRewardTakenPatch {
    private BronzeRewardTakenPatch() {
    }

    @SpirePostfixPatch
    public static void Postfix(CardRewardScreen __instance) {
        AbstractPlayer player = AbstractDungeon.player;
        if (player == null || __instance.rItem == null) {
            return;
        }
        for (AbstractRelic relic : player.relics) {
            if (relic instanceof KnowledgeBase) {
                ((KnowledgeBase) relic).finishOffer(__instance.rItem);
            }
        }
    }
}
