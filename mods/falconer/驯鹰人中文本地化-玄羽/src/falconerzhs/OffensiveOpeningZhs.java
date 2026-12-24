package falconerzhs;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import falconermod.cards.OffensiveOpening;

@SpirePatch2(clz = OffensiveOpening.class, method = "canUse", paramtypez = { AbstractPlayer.class, AbstractMonster.class })
public class OffensiveOpeningZhs {

    @SpirePostfixPatch
    public static void postfix(OffensiveOpening __instance) {
        ZhsMessage.translateCantUse(__instance);
    }
}
