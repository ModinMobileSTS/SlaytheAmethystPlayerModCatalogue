package downfalltipfix;

import basemod.BaseMod;
import basemod.interfaces.PostInitializeSubscriber;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;

@SpireInitializer
public class DownfallTipFixMod implements PostInitializeSubscriber {

    public static void initialize() {
        BaseMod.subscribe(new DownfallTipFixMod());
    }

    @Override
    public void receivePostInitialize() {
        SafeKeywordLookup.healKeywordDictionary();
        PotionTipPatch.ensureTempHpKeyword();
    }
}
