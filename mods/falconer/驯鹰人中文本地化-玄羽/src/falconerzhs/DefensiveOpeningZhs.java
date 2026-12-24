package falconerzhs;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import falconermod.cards.DefensiveOpening;

@SpirePatch2(clz = DefensiveOpening.class, method = "canUse", paramtypez = { AbstractPlayer.class, AbstractMonster.class })
public class DefensiveOpeningZhs {

    @SpirePostfixPatch
    public static void postfix(DefensiveOpening __instance) {
        ZhsMessage.translateCantUse(__instance);
    }
}
