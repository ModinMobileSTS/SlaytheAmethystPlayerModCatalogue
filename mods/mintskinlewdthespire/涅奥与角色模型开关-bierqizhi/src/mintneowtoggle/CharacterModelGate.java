package mintneowtoggle;

import UI.MintModConfig;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.characters.Defect;
import com.megacrit.cardcrawl.characters.Ironclad;
import com.megacrit.cardcrawl.characters.TheSilent;
import com.megacrit.cardcrawl.characters.Watcher;
import lewddefect.patches.ReplaceDefectAnimation;
import lewdironclad.patches.ReplaceIronCladAnimation;
import lewdsilent.patches.ReplaceTheSilentAnimation;
import lewdwatcher.patches.ReplaceWatcherAnimation;

public class CharacterModelGate {

    @SpirePatch2(clz = ReplaceIronCladAnimation.class, method = "Postfix", paramtypez = {Ironclad.class, String.class})
    public static class IroncladGate {
        private static boolean savedEnableModel;
        private static boolean restore;

        @SpirePrefixPatch
        public static void prefix() {
            if (!CharacterModelConfig.enableIroncladModel && MintModConfig.enableModel) {
                savedEnableModel = MintModConfig.enableModel;
                MintModConfig.enableModel = false;
                restore = true;
            }
        }

        @SpirePostfixPatch
        public static void postfix() {
            if (restore) {
                MintModConfig.enableModel = savedEnableModel;
                restore = false;
            }
        }
    }

    @SpirePatch2(clz = ReplaceTheSilentAnimation.class, method = "Postfix", paramtypez = {TheSilent.class, String.class})
    public static class SilentGate {
        private static boolean savedEnableModel;
        private static boolean restore;

        @SpirePrefixPatch
        public static void prefix() {
            if (!CharacterModelConfig.enableSilentModel && MintModConfig.enableModel) {
                savedEnableModel = MintModConfig.enableModel;
                MintModConfig.enableModel = false;
                restore = true;
            }
        }

        @SpirePostfixPatch
        public static void postfix() {
            if (restore) {
                MintModConfig.enableModel = savedEnableModel;
                restore = false;
            }
        }
    }

    @SpirePatch2(clz = ReplaceDefectAnimation.class, method = "Postfix", paramtypez = {Defect.class, String.class})
    public static class DefectGate {
        private static boolean savedEnableModel;
        private static boolean restore;

        @SpirePrefixPatch
        public static void prefix() {
            if (!CharacterModelConfig.enableDefectModel && MintModConfig.enableModel) {
                savedEnableModel = MintModConfig.enableModel;
                MintModConfig.enableModel = false;
                restore = true;
            }
        }

        @SpirePostfixPatch
        public static void postfix() {
            if (restore) {
                MintModConfig.enableModel = savedEnableModel;
                restore = false;
            }
        }
    }

    @SpirePatch2(clz = ReplaceWatcherAnimation.class, method = "Postfix", paramtypez = {Watcher.class, String.class})
    public static class WatcherGate {
        private static boolean savedEnableModel;
        private static boolean restore;

        @SpirePrefixPatch
        public static void prefix() {
            if (!CharacterModelConfig.enableWatcherModel && MintModConfig.enableModel) {
                savedEnableModel = MintModConfig.enableModel;
                MintModConfig.enableModel = false;
                restore = true;
            }
        }

        @SpirePostfixPatch
        public static void postfix() {
            if (restore) {
                MintModConfig.enableModel = savedEnableModel;
                restore = false;
            }
        }
    }
}
