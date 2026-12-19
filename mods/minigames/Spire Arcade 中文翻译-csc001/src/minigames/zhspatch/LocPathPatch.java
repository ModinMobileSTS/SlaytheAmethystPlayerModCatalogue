package minigames.zhspatch;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.core.Settings;
import Minigames.Minigames;

@SpirePatch2(clz = Minigames.class, method = "locPath", paramtypez = {})
public class LocPathPatch {
    @SpirePrefixPatch
    public static SpireReturn<String> prefix() {
        if (Settings.language == Settings.GameLanguage.ZHS) {
            return SpireReturn.Return("zhs");
        }
        return SpireReturn.Continue();
    }
}
