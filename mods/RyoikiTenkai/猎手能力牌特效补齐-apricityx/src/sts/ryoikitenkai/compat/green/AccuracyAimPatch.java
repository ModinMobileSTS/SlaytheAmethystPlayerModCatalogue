package sts.ryoikitenkai.compat.green;
import com.evacipated.cardcrawl.modthespire.lib.*;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.cards.tempCards.Shiv;

/** Read the game's resolved target, including keyboard selection. Never change it. */
@SpirePatch2(cls="com.megacrit.cardcrawl.characters.AbstractPlayer",method="updateSingleTargetInput",paramtypez={})
public final class AccuracyAimPatch {
    @SpirePostfixPatch public static void Postfix(AbstractPlayer __instance, AbstractMonster ___hoveredMonster){
        if (__instance.inSingleTargetMode && __instance.hoveredCard instanceof Shiv && AccuracyFx.active(__instance))
            GreenEffectRegistry.aim(__instance, ___hoveredMonster);
    }
}
