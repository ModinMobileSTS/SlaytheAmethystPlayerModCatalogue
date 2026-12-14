package snowpunkzhs;

import Snowpunk.SnowpunkMod;
import basemod.BaseMod;
import com.badlogic.gdx.Gdx;
import com.evacipated.cardcrawl.mod.stslib.Keyword;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.google.gson.Gson;
import com.megacrit.cardcrawl.core.Settings;

/**
 * 模组注册完关键词后，用补丁包内的中文关键词重新注册需要修正的条目
 * （BaseMod.addKeyword 会覆盖 GameDictionary 中的同名关键词）。
 */
@SpirePatch2(clz = SnowpunkMod.class, method = "receiveEditKeywords", paramtypez = {})
public class ZhsKeywordsPatch {

    private static final String FILE = "snowpunk_zhs/localization/zhs/Keywordstrings.json";

    @SpirePostfixPatch
    public static void postfix() {
        if (Settings.language != Settings.GameLanguage.ZHS) {
            return;
        }
        Keyword[] keywords;
        try {
            String json = Gdx.files.internal(FILE).readString("UTF-8");
            keywords = new Gson().fromJson(json, Keyword[].class);
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }
        if (keywords == null) {
            return;
        }
        for (Keyword keyword : keywords) {
            if (keyword == null || keyword.NAMES == null || keyword.NAMES.length == 0) {
                continue;
            }
            BaseMod.addKeyword("Snowpunk", keyword.PROPER_NAME, keyword.NAMES, keyword.DESCRIPTION);
        }
    }
}
