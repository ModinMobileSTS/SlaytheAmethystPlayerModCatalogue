package falconerzhs;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import falconermod.cards.GrandOpening;

@SpirePatch2(clz = GrandOpening.class, method = "canUse", paramtypez = { AbstractPlayer.class, AbstractMonster.class })
public class GrandOpeningZhs {

    @SpirePostfixPatch
    public static void postfix(GrandOpening __instance) {
        ZhsMessage.translateCantUse(__instance);
    }
}
