package potionszh;

import basemod.BaseMod;
import basemod.interfaces.EditStringsSubscriber;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.localization.PotionStrings;
import com.megacrit.cardcrawl.localization.UIStrings;

/**
 * 在 Bundle Of Potions 自带的简体中文字符串加载之后再覆盖一次，
 * 以修正其中未翻译或已过时的条目。
 */
@SpireInitializer
public class PotionsZhPatch implements EditStringsSubscriber {

    private static final String BASE = "resources/potionszh/localization/zhs/";

    public static void initialize() {
        new PotionsZhPatch();
    }

    public PotionsZhPatch() {
        BaseMod.subscribe(this);
    }

    @Override
    public void receiveEditStrings() {
        if (Settings.language != Settings.GameLanguage.ZHS) {
            return;
        }
        BaseMod.loadCustomStringsFile(PotionStrings.class, BASE + "PotionStrings.json");
        BaseMod.loadCustomStringsFile(UIStrings.class, BASE + "UIStrings.json");
    }
}
