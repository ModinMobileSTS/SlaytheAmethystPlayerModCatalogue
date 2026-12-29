package moreclassrelicszhs;

import MoreClassRelics.MoreClassRelicsMod;
import basemod.BaseMod;
import com.badlogic.gdx.Gdx;
import com.evacipated.cardcrawl.mod.stslib.Keyword;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.google.gson.Gson;
import com.megacrit.cardcrawl.core.Settings;

/**
 * Registers the Simplified Chinese version of the mod's "Revenge" keyword after the
 * parent mod registered the English one. The keyword is registered without a mod-id
 * prefix so the tooltip header shows the plain Chinese keyword and the description
 * body is the Chinese one.
 */
@SpirePatch2(clz = MoreClassRelicsMod.class, method = "receiveEditKeywords", paramtypez = {})
public class ZhsKeywordsPatch {
    private static final String FILE = "moreclassrelicszhs/localization/zhs/MoreClassRelics-Keyword-Strings.json";

    @SpirePostfixPatch
    public static void postfix() {
        if (Settings.language != Settings.GameLanguage.ZHS) {
            return;
        }
        try {
            String json = Gdx.files.internal(FILE).readString("UTF-8");
            Keyword[] keywords = new Gson().fromJson(json, Keyword[].class);
            if (keywords == null) {
                return;
            }
            for (Keyword keyword : keywords) {
                if (keyword != null && keyword.NAMES != null && keyword.NAMES.length > 0) {
                    BaseMod.addKeyword(keyword.PROPER_NAME, keyword.NAMES, keyword.DESCRIPTION);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
