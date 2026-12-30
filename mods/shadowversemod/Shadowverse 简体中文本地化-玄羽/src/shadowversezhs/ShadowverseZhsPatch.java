package shadowversezhs;

import basemod.BaseMod;
import basemod.interfaces.EditKeywordsSubscriber;
import basemod.interfaces.EditStringsSubscriber;
import basemod.interfaces.PostInitializeSubscriber;
import com.badlogic.gdx.Gdx;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.CharacterStrings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import com.megacrit.cardcrawl.localization.UIStrings;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Shadowverse Mod 简体中文本地化补丁。
 *
 * 父模组 ShadowverseMod 只提供 localization/*-ENG.json 与 *-JPN.json，
 * 非日语环境下统一回退到英文文本。本补丁自带一份完整的简体中文文本，
 * 在 BaseMod 的字符串/关键词订阅阶段覆盖写入，从而让中文环境下所有
 * 卡牌、能力、遗物、职业与关键词都显示为中文。
 */
@SpireInitializer
public class ShadowverseZhsPatch implements EditStringsSubscriber, EditKeywordsSubscriber, PostInitializeSubscriber {

    public static final Logger logger = LogManager.getLogger(ShadowverseZhsPatch.class.getName());

    private static final String BASE = "shadowversezhs/localization/";

    public ShadowverseZhsPatch() {
        BaseMod.subscribe(this);
    }

    public static void initialize() {
        new ShadowverseZhsPatch();
    }

    /** 父模组自带完整日语本地化，因此日语环境下保持原样，其余语言使用中文文本。 */
    private static boolean zhActive() {
        return Settings.language != Settings.GameLanguage.JPN;
    }

    private static void loadStrings() {
        if (!zhActive()) {
            return;
        }
        try {
            BaseMod.loadCustomStringsFile(CardStrings.class, BASE + "cards-ZHS.json");
        } catch (Throwable t) {
            logger.warn("[ShadowverseZhs] 卡牌文本加载失败: " + t);
        }
        try {
            BaseMod.loadCustomStringsFile(PowerStrings.class, BASE + "powers-ZHS.json");
        } catch (Throwable t) {
            logger.warn("[ShadowverseZhs] 能力文本加载失败: " + t);
        }
        try {
            BaseMod.loadCustomStringsFile(RelicStrings.class, BASE + "relics-ZHS.json");
        } catch (Throwable t) {
            logger.warn("[ShadowverseZhs] 遗物文本加载失败: " + t);
        }
        try {
            BaseMod.loadCustomStringsFile(CharacterStrings.class, BASE + "char-ZHS.json");
        } catch (Throwable t) {
            logger.warn("[ShadowverseZhs] 职业文本加载失败: " + t);
        }
        try {
            BaseMod.loadCustomStringsFile(UIStrings.class, BASE + "UI-Strings-ZHS.json");
        } catch (Throwable t) {
            logger.warn("[ShadowverseZhs] 界面文本加载失败: " + t);
        }
    }

    private static void loadKeywords() {
        if (!zhActive()) {
            return;
        }
        try {
            String json = Gdx.files.internal(BASE + "keywords-ZHS.json")
                    .readString(String.valueOf(StandardCharsets.UTF_8));
            Type type = new TypeToken<Map<String, ZhsKeyword>>() {
            }.getType();
            Map<String, ZhsKeyword> map = new Gson().fromJson(json, type);
            if (map == null) {
                return;
            }
            for (Map.Entry<String, ZhsKeyword> entry : map.entrySet()) {
                ZhsKeyword keyword = entry.getValue();
                if (keyword == null || keyword.NAMES == null || keyword.NAMES.length == 0) {
                    continue;
                }
                BaseMod.addKeyword(keyword.PROPER_NAME, keyword.NAMES, keyword.DESCRIPTION);
            }
        } catch (Throwable t) {
            logger.warn("[ShadowverseZhs] 关键词加载失败: " + t);
        }
    }

    /**
     * 父模组有三处硬编码的英文选牌提示，用反射替换为中文。
     * 这三段文本被原版 HandCardSelectScreen 作为 selectionReason 拼接在
     * 「选择一张牌来」之后显示，因此这里只写动词后缀。
     */
    private static void applyActionTexts() {
        if (!zhActive()) {
            return;
        }
        setFirstActionText("Shadowverse_mod.actions.LalaAction", "清除。");
        setFirstActionText("Shadowverse_mod.actions.MarsAction", "永久升级。");
        setFirstActionText("Shadowverse_mod.actions.YuwanAction", "消耗。");
    }

    private static void setFirstActionText(String className, String text) {
        try {
            Class<?> clazz = Class.forName(className);
            Field field = clazz.getDeclaredField("TEXT");
            field.setAccessible(true);
            Object value = field.get(null);
            if (value instanceof String[]) {
                String[] texts = (String[]) value;
                if (texts.length > 0) {
                    texts[0] = text;
                }
            }
        } catch (Throwable t) {
            logger.warn("[ShadowverseZhs] 无法汉化 " + className + " 的提示文本: " + t);
        }
    }

    @Override
    public void receiveEditStrings() {
        loadStrings();
    }

    @Override
    public void receiveEditKeywords() {
        loadKeywords();
    }

    @Override
    public void receivePostInitialize() {
        // 再加载一次，避免补丁模组晚于父模组订阅时被父模组英文文本覆盖。
        loadStrings();
        loadKeywords();
        applyActionTexts();
    }

    public static class ZhsKeyword {
        public String PROPER_NAME;
        public String[] NAMES;
        public String DESCRIPTION;
    }
}
