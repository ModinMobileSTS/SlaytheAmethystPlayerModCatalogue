package foodzh;

import basemod.BaseMod;
import basemod.interfaces.EditKeywordsSubscriber;
import basemod.interfaces.EditStringsSubscriber;
import basemod.interfaces.PostInitializeSubscriber;
import com.badlogic.gdx.Gdx;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.google.gson.Gson;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.localization.MonsterStrings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import com.megacrit.cardcrawl.localization.UIStrings;
import java.nio.charset.StandardCharsets;

@SpireInitializer
public final class FoodZhLocalization
        implements EditStringsSubscriber, EditKeywordsSubscriber, PostInitializeSubscriber {

    private static final String TARGET_MOD_ID = "bundle_of_food";
    private static final String BASE_PATH = "foodbundle_zhs/localization/zhs/";
    private static final Gson GSON = new Gson();
    private static boolean subscribed = false;

    public static void initialize() {
        if (!subscribed) {
            subscribed = true;
            BaseMod.subscribe(new FoodZhLocalization());
        }
    }

    private static boolean isChinese() {
        return Settings.language == Settings.GameLanguage.ZHS;
    }

    @Override
    public void receiveEditStrings() {
        if (isChinese()) {
            loadStrings();
        }
    }

    @Override
    public void receiveEditKeywords() {
        if (isChinese()) {
            loadKeywords();
        }
    }

    @Override
    public void receivePostInitialize() {
        if (isChinese()) {
            loadStrings();
            loadKeywords();
        }
    }

    private static void loadStrings() {
        BaseMod.loadCustomStringsFile(RelicStrings.class, BASE_PATH + "RelicStrings.json");
        BaseMod.loadCustomStringsFile(PowerStrings.class, BASE_PATH + "PowerStrings.json");
        BaseMod.loadCustomStringsFile(UIStrings.class, BASE_PATH + "UIStrings.json");
        BaseMod.loadCustomStringsFile(MonsterStrings.class, BASE_PATH + "monsters.json");
    }

    private static void loadKeywords() {
        String json = Gdx.files.internal(BASE_PATH + "Keywords.json")
                .readString(StandardCharsets.UTF_8.name());
        KeywordInfo[] keywords = GSON.fromJson(json, KeywordInfo[].class);
        if (keywords == null) {
            return;
        }
        for (KeywordInfo keyword : keywords) {
            if (keyword != null && keyword.NAMES != null && keyword.NAMES.length > 0) {
                BaseMod.addKeyword(TARGET_MOD_ID, keyword.PROPER_NAME, keyword.NAMES, keyword.DESCRIPTION);
            }
        }
    }

    private static final class KeywordInfo {
        String PROPER_NAME;
        String[] NAMES;
        String DESCRIPTION;

        private KeywordInfo() {
        }
    }
}
