package somnambulantzhs;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.screens.CharSelectInfo;
import somnambulantmod.characters.TheSomnambulant;

@SpirePatch2(clz = TheSomnambulant.class, method = "getLoadout", paramtypez = {})
public class CharacterLoadoutPatch {

    @SpirePostfixPatch
    public static void postfix(CharSelectInfo __result) {
        if (!SomnambulantZhs.useChinese() || __result == null) {
            return;
        }
        __result.name = "梦游者";
        __result.flavorText = "来自未思之地的做梦者。 NL 他们试图遗忘自己的手段所必需的创伤。";
    }
}
