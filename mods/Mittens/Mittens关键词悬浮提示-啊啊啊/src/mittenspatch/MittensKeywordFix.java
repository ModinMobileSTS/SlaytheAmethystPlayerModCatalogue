package mittenspatch;

import basemod.BaseMod;
import basemod.interfaces.EditKeywordsSubscriber;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.google.gson.Gson;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.GameDictionary;
import com.megacrit.cardcrawl.localization.CardStrings;
import java.util.HashMap;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Fixes keyword tooltips for Mittens Mod terms so they behave like vanilla Block:
 * highlighted in the card description box with a hover explanation.
 *
 * The parent mod always registers the English KeywordStrings, so the Chinese
 * terms (激光笔/挤奶/黑猫/牛奶/毛线球) never get tooltips under ZHS. It also uses
 * non-breaking spaces in the English multi-word keyword names but regular spaces
 * in the English card text, so "Laser Pointer", "Make Milk" and "Black Cat"
 * never match as a single keyword token.
 */
@SpireInitializer
public class MittensKeywordFix implements EditKeywordsSubscriber {

    private static final Logger logger = LogManager.getLogger(MittensKeywordFix.class.getName());

    public MittensKeywordFix() {
        BaseMod.subscribe(this);
    }

    public static void initialize() {
        new MittensKeywordFix();
    }

    @Override
    public void receiveEditKeywords() {
        // Runs after every mod's receiveEditStrings, so these card strings
        // override the parent's descriptions before cards are constructed.
        // Only touch the English text when English is actually active; in ZHS
        // the parent loaded the Chinese CardStrings and we must not overwrite
        // those entries with English text.
        if (Settings.language != Settings.GameLanguage.ZHS) {
            overrideEnglishCardStrings();
            logger.info("Mittens keyword fix: overrode English multi-word card descriptions (language=" + Settings.language + ")");
        }

        // The parent only registers the English KeywordStrings. Register the
        // Chinese names as well so the ZHS card descriptions highlight these
        // terms like the vanilla Block keyword. Registering them unconditionally
        // is harmless in English mode and keeps the fix language-independent.
        BaseMod.addKeyword("激光笔", new String[]{"激光笔"}, "每回合开始时额外抽牌。");
        BaseMod.addKeyword("挤奶", new String[]{"挤奶"}, "每回合开始时获得牛奶。");
        BaseMod.addKeyword("黑猫", new String[]{"黑猫"}, "每回合开始时额外抽牌并获得能量。");
        BaseMod.addKeyword("牛奶", new String[]{"牛奶"}, "提升攻击的伤害和获得的格挡值。");
        BaseMod.addKeyword("毛线球", new String[]{"毛线球"}, "替代牛奶消耗。");

        logger.info("Mittens keyword fix: Chinese keywords -> 激光笔=" + GameDictionary.keywords.containsKey("激光笔")
                + ", 挤奶=" + GameDictionary.keywords.containsKey("挤奶")
                + ", 黑猫=" + GameDictionary.keywords.containsKey("黑猫")
                + ", 牛奶=" + GameDictionary.keywords.containsKey("牛奶")
                + ", 毛线球=" + GameDictionary.keywords.containsKey("毛线球"));
    }

    /**
     * The English card text uses regular spaces for multi-word keywords, but the
     * registered keyword names use non-breaking spaces. Re-insert the same
     * descriptions with non-breaking spaces so the whole phrase is detected as a
     * single keyword token and rendered with a hover tooltip.
     */
    private static void overrideEnglishCardStrings() {
        Map<String, CardStrings> overrides = new HashMap<String, CardStrings>();

        overrides.put("mittens_mod:LaserPointer", cardStrings(
                "Laser Pointer",
                "Applies !M! laser\u00a0pointer.",
                null));

        overrides.put("mittens_mod:flexible", cardStrings(
                "Flexible",
                "Apply 1 laser\u00a0pointer and !M! dexterity and strength.",
                null));

        overrides.put("mittens_mod:MakeMilk", cardStrings(
                "Make Milk",
                "Gain !M! make\u00a0milk and !B! block. NL Exhaust.",
                null));

        overrides.put("mittens_mod:MilkStick", cardStrings(
                "Milk Stick",
                "Apply !M! make\u00a0milk.",
                "Innate. NL Apply !M! make\u00a0milk."));

        overrides.put("mittens_mod:BlackCat", cardStrings(
                "Black Cat",
                "Apply 1 black\u00a0cat. NL Unlucky. FOR FOES!",
                null));

        overrides.put("mittens_mod:MakeMoreMilk", cardStrings(
                "Make More Milk",
                "Adds !M! make\u00a0milk.",
                null));

        BaseMod.loadCustomStrings(CardStrings.class, new Gson().toJson(overrides));
    }

    private static CardStrings cardStrings(String name, String description, String upgradeDescription) {
        CardStrings cardStrings = new CardStrings();
        cardStrings.NAME = name;
        cardStrings.DESCRIPTION = description;
        cardStrings.UPGRADE_DESCRIPTION = upgradeDescription;
        return cardStrings;
    }
}
