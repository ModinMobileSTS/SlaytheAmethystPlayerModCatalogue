package sts.ryoikitenkai.compat.green;
import com.evacipated.cardcrawl.modthespire.lib.*;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

@SpirePatch2(cls="com.megacrit.cardcrawl.cards.tempCards.Shiv",method="use",paramtypez={AbstractPlayer.class,AbstractMonster.class})
public final class ShivHitPatch {
    @SpirePostfixPatch public static void Postfix(Object[] __args){
        AbstractPlayer p=(AbstractPlayer)__args[0]; AbstractMonster m=(AbstractMonster)__args[1];
        if(AccuracyFx.active(p) && m!=null && !m.isDeadOrEscaped())GreenEffectRegistry.queue(new AccuracyStrikeEffect(p,m));
    }
}
