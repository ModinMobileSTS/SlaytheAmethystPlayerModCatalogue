package anniv6zhtranslation;

import basemod.BaseMod;
import basemod.interfaces.EditStringsSubscriber;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.MonsterStrings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import com.megacrit.cardcrawl.localization.UIStrings;

/**
 * 为 Spire Biomes (anniv6) 的简体中文提供补完与修正的覆盖文本。
 * 由于 BaseMod 的 loadCustomStringsFile 会按条目的 ID 整条覆盖，
 * 这里提供的每个条目都必须是完整条目。
 * 父模组的 receiveEditStrings 先执行（依赖顺序），因此本模组后加载即可覆盖。
 */
@SpireInitializer
public class ZhTranslationPatch implements EditStringsSubscriber {

    private static final String BASE = "anniv6zhtranslation/localization/zhs/";

    public ZhTranslationPatch() {
        BaseMod.subscribe(this);
    }

    public static void initialize() {
        new ZhTranslationPatch();
    }

    @Override
    public void receiveEditStrings() {
        if (Settings.language != Settings.GameLanguage.ZHS) {
            return;
        }
        BaseMod.loadCustomStringsFile(UIStrings.class, BASE + "UIstrings.json");
        BaseMod.loadCustomStringsFile(RelicStrings.class, BASE + "BrokenSpace/Relicstrings.json");
        BaseMod.loadCustomStringsFile(RelicStrings.class, BASE + "Frostlands/Relicstrings.json");
        BaseMod.loadCustomStringsFile(RelicStrings.class, BASE + "GremlinTown/Relicstrings.json");
        BaseMod.loadCustomStringsFile(CardStrings.class, BASE + "GremlinTown/Cardstrings.json");
        BaseMod.loadCustomStringsFile(CardStrings.class, BASE + "Humidity/Cardstrings.json");
        BaseMod.loadCustomStringsFile(PowerStrings.class, BASE + "Humidity/Powerstrings.json");
        BaseMod.loadCustomStringsFile(MonsterStrings.class, BASE + "Humidity/Monsterstrings.json");
    }
}
