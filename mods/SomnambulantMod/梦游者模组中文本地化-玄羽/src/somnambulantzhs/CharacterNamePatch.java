package somnambulantzhs;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import somnambulantmod.characters.TheSomnambulant;

@SpirePatch2(clz = TheSomnambulant.class, method = "getLocalizedCharacterName", paramtypez = {})
public class CharacterNamePatch {

    @SpirePostfixPatch
    public static String postfix(String __result) {
        if (!SomnambulantZhs.useChinese()) {
            return __result;
        }
        return "梦游者";
    }
}
