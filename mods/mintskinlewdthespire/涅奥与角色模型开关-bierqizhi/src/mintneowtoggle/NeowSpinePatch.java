package mintneowtoggle;

import MintNPCs.Neow_Spine;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.neow.NeowEvent;

public class NeowSpinePatch {

    @SpirePatch2(clz = Neow_Spine.class, method = "preload", paramtypez = {})
    public static class PreloadPatch {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix() {
            if (!NeowToggleConfig.enableNeow) {
                return SpireReturn.Return();
            }
            return SpireReturn.Continue();
        }
    }

    @SpirePatch2(clz = Neow_Spine.class, method = "replace", paramtypez = {NeowEvent.class, boolean.class})
    public static class ReplacePatch {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix() {
            if (!NeowToggleConfig.enableNeow) {
                return SpireReturn.Return();
            }
            return SpireReturn.Continue();
        }
    }
}
