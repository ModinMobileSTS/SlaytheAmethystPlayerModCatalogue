package spireQuestsui;

import basemod.BaseMod;
import basemod.interfaces.EditKeywordsSubscriber;
import basemod.interfaces.PostInitializeSubscriber;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.localization.RelicStrings;

@SpireInitializer
public class BundleEnergyChineseFix implements EditKeywordsSubscriber, PostInitializeSubscriber {
    private static final String RELIC_STRINGS =
            "bundle_energy_fix/localization/zhs/RelicStrings.json";

    public static void initialize() {
        BaseMod.subscribe(new BundleEnergyChineseFix());
    }

    @Override
    public void receiveEditKeywords() {
        if (Settings.language != Settings.GameLanguage.ZHS) {
            return;
        }
        BaseMod.addKeyword(
                "bundlecore",
                "具现",
                new String[]{"具现"},
                "被指定的首领将替换尖塔顶端的腐化之心；这些任务首领比其他任务首领更难对付。");
    }

    @Override
    public void receivePostInitialize() {
        if (Settings.language != Settings.GameLanguage.ZHS) {
            return;
        }
        BaseMod.loadCustomStringsFile(RelicStrings.class, RELIC_STRINGS);
    }
}
