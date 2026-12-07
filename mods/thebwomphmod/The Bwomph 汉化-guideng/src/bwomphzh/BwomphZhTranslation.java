package bwomphzh;

import basemod.BaseMod;
import basemod.interfaces.EditKeywordsSubscriber;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.google.gson.Gson;

/**
 * Registers the Chinese names of the mod's custom keywords ("Bwomph" / "Bra") so the
 * translated card text still gets tooltips even when the parent mod cannot read the
 * localization files shipped by this patch.
 */
@SpireInitializer
public class BwomphZhTranslation implements EditKeywordsSubscriber {

    private static final String MOD_ID = "thebwomphmod";
    private static final String KEYWORDS_FILE = "thebwomphmod/localization/zhs/Keywords.json";

    public static void initialize() {
        BaseMod.subscribe(new BwomphZhTranslation());
    }

    @Override
    public void receiveEditKeywords() {
        if (!ZhStrings.isChinese()) {
            return;
        }
        String json = ZhStrings.read(KEYWORDS_FILE);
        if (json == null) {
            return;
        }
        BwomphZhTranslation.Keyword[] keywords;
        try {
            keywords = new Gson().fromJson(json, BwomphZhTranslation.Keyword[].class);
        } catch (Exception e) {
            return;
        }
        if (keywords == null) {
            return;
        }
        for (BwomphZhTranslation.Keyword keyword : keywords) {
            if (keyword == null || keyword.NAMES == null || keyword.NAMES.length == 0) {
                continue;
            }
            BaseMod.addKeyword(MOD_ID, keyword.PROPER_NAME, keyword.NAMES, keyword.DESCRIPTION);
        }
    }

    public static class Keyword {
        public String PROPER_NAME;
        public String[] NAMES;
        public String DESCRIPTION;
    }
}
