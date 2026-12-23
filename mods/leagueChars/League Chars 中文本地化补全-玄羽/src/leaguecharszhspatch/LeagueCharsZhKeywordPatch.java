package leaguecharszhspatch;

import basemod.BaseMod;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.mod.stslib.Keyword;
import com.badlogic.gdx.Gdx;
import com.google.gson.Gson;
import com.megacrit.cardcrawl.core.Settings;
import leagueChars.LeagueCharsMod;

/**
 * 补充注册简体中文关键词（法术强度/暴击/怒气/豪意值/剑意/击飞/踏前斩/引爆），
 * 使中文卡牌描述中的 leaguechars:关键词 能被 BaseMod 正确识别、高亮并显示提示。
 */
@SpirePatch2(clz = LeagueCharsMod.class, method = "receiveEditKeywords", paramtypez = {})
public class LeagueCharsZhKeywordPatch {
    private static final String KEYWORD_FILE = "leaguecharszhspatch/localization/zhs/KeywordStrings.json";

    private static boolean isChinese() {
        return Settings.language != null
                && Settings.language.name().toLowerCase().startsWith("zh");
    }

    @SpirePostfixPatch
    public static void postfix() {
        if (!isChinese()) {
            return;
        }
        Gson gson = new Gson();
        String json = Gdx.files.internal(KEYWORD_FILE).readString("UTF-8");
        Keyword[] keywords = gson.fromJson(json, Keyword[].class);
        if (keywords == null) {
            return;
        }
        String modId = LeagueCharsMod.getModID().toLowerCase();
        for (Keyword keyword : keywords) {
            BaseMod.addKeyword(modId, keyword.PROPER_NAME, keyword.NAMES, keyword.DESCRIPTION);
        }
    }
}
