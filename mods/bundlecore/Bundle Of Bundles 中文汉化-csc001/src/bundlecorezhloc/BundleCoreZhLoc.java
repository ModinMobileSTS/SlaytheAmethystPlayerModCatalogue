package bundlecorezhloc;

import basemod.BaseMod;
import basemod.interfaces.EditKeywordsSubscriber;
import basemod.interfaces.EditStringsSubscriber;
import com.badlogic.gdx.Gdx;
import com.evacipated.cardcrawl.mod.stslib.Keyword;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.google.gson.Gson;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.MonsterStrings;
import com.megacrit.cardcrawl.localization.OrbStrings;
import com.megacrit.cardcrawl.localization.PotionStrings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import com.megacrit.cardcrawl.localization.TutorialStrings;
import com.megacrit.cardcrawl.localization.UIStrings;
import java.nio.charset.StandardCharsets;

/**
 * Bundle Of Bundles (bundlecore) 简体中文汉化。
 *
 * 原模组在 zhs 语言下会先加载 eng 再加载 zhs，且 zhs 文件只翻译了一部分，
 * 因此大量条目会回退显示英文。本补丁在 bundlecore 之后注册，
 * 仅在游戏语言为 ZHS 时重新加载完整的简体中文字符串与关键词，覆盖同名 ID。
 */
@SpireInitializer
public class BundleCoreZhLoc implements EditStringsSubscriber, EditKeywordsSubscriber {

    public static final String MOD_ID = "bundlecorezhloc";
    private static final String LOC_ROOT = MOD_ID + "/localization/zhs/";

    public BundleCoreZhLoc() {
        BaseMod.subscribe(this);
    }

    public static void initialize() {
        new BundleCoreZhLoc();
    }

    private static boolean isZh() {
        return Settings.language == Settings.GameLanguage.ZHS;
    }

    private static String path(String file) {
        return LOC_ROOT + file;
    }

    @Override
    public void receiveEditStrings() {
        if (!isZh()) {
            return;
        }
        BaseMod.loadCustomStringsFile(CardStrings.class, path("CardStrings.json"));
        BaseMod.loadCustomStringsFile(OrbStrings.class, path("OrbStrings.json"));
        BaseMod.loadCustomStringsFile(PotionStrings.class, path("PotionStrings.json"));
        BaseMod.loadCustomStringsFile(PowerStrings.class, path("PowerStrings.json"));
        BaseMod.loadCustomStringsFile(RelicStrings.class, path("RelicStrings.json"));
        BaseMod.loadCustomStringsFile(UIStrings.class, path("UIStrings.json"));
        BaseMod.loadCustomStringsFile(MonsterStrings.class, path("monsters.json"));
        BaseMod.loadCustomStringsFile(TutorialStrings.class, path("TutorialStrings.json"));
    }

    @Override
    public void receiveEditKeywords() {
        if (!isZh()) {
            return;
        }
        Gson gson = new Gson();
        String json = Gdx.files.internal(path("Keywords.json")).readString(StandardCharsets.UTF_8.toString());
        Keyword[] keywords = gson.fromJson(json, Keyword[].class);
        if (keywords == null) {
            return;
        }
        for (Keyword keyword : keywords) {
            // 与原模组使用相同的 modID 前缀，使关键词名称为 bundlecore:xxx 并覆盖原描述
            BaseMod.addKeyword("bundlecore", keyword.PROPER_NAME, keyword.NAMES, keyword.DESCRIPTION);
        }
    }
}
