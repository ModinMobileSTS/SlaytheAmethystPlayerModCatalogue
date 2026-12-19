package pegbundlezh;

import basemod.BaseMod;
import com.badlogic.gdx.Gdx;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.google.gson.Gson;
import com.megacrit.cardcrawl.core.Settings;
import pegbundle.PeglinBundle;
import pegbundle.util.KeywordInfo;

/**
 * Bundle Of Peglin 原标题中的关键词描述存在残缺的颜色标签与机器翻译，
 * 在它注册完关键词后重新注册修正后的中文关键词。
 */
@SpirePatch2(clz = PeglinBundle.class, method = "receiveEditKeywords", paramtypez = {})
public class PegBundleZhKeywordPatch {
    private static final String KEYWORDS_PATH = "pegbundlezh/localization/zhs/Keywords.json";

    @SpirePostfixPatch
    public static void postfix() {
        if (Settings.language != Settings.GameLanguage.ZHS) {
            return;
        }
        Gson gson = new Gson();
        String json = Gdx.files.internal(KEYWORDS_PATH).readString("UTF-8");
        KeywordInfo[] keywords = gson.fromJson(json, KeywordInfo[].class);
        if (keywords == null) {
            return;
        }
        String prefix = PeglinBundle.modID.toLowerCase();
        for (KeywordInfo keyword : keywords) {
            if (keyword == null || keyword.NAMES == null || keyword.NAMES.length == 0) {
                continue;
            }
            BaseMod.addKeyword(prefix, keyword.PROPER_NAME, keyword.NAMES, keyword.DESCRIPTION);
        }
    }
}
