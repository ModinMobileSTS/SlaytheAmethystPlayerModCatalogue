package somnambulantzhs;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import somnambulantmod.characters.TheSomnambulant;

@SpirePatch2(
        clz = TheSomnambulant.class,
        method = "getTitle",
        paramtypez = {AbstractPlayer.PlayerClass.class}
)
public class CharacterTitlePatch {

    @SpirePostfixPatch
    public static String postfix(String __result) {
        if (!SomnambulantZhs.useChinese()) {
            return __result;
        }
        return "梦游者";
    }
}
