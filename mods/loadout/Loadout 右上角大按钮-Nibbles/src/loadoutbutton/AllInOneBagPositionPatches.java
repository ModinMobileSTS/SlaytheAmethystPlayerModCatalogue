package loadoutbutton;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import loadout.relics.AllInOneBag;

/**
 * 把所有修改按钮停靠位置的原版方法重新指向右上角。
 * 面板展开/收起的逻辑不变，只是按钮本体始终停在右上角。
 */
public class AllInOneBagPositionPatches {

    @SpirePatch2(clz = AllInOneBag.class, method = "initBagPos", paramtypez = {})
    public static class InitBagPosPatch {
        @SpirePostfixPatch
        public static void postfix(AllInOneBag __instance) {
            __instance.currentX = TopRightButton.hiddenX();
            __instance.targetX = TopRightButton.hiddenX();
            __instance.currentY = TopRightButton.cornerY();
            __instance.targetY = TopRightButton.cornerY();
        }
    }

    @SpirePatch2(clz = AllInOneBag.class, method = "showButton", paramtypez = {})
    public static class ShowButtonPatch {
        @SpirePostfixPatch
        public static void postfix(AllInOneBag __instance) {
            __instance.targetX = TopRightButton.cornerX();
            __instance.targetY = TopRightButton.cornerY();
        }
    }

    @SpirePatch2(clz = AllInOneBag.class, method = "showRelics", paramtypez = {})
    public static class ShowRelicsPatch {
        @SpirePostfixPatch
        public static void postfix(AllInOneBag __instance) {
            __instance.targetX = TopRightButton.cornerX();
            __instance.targetY = TopRightButton.cornerY();
        }
    }

    @SpirePatch2(clz = AllInOneBag.class, method = "hideRelics", paramtypez = {})
    public static class HideRelicsPatch {
        @SpirePostfixPatch
        public static void postfix(AllInOneBag __instance) {
            __instance.targetX = TopRightButton.cornerX();
            __instance.targetY = TopRightButton.cornerY();
        }
    }

    @SpirePatch2(clz = AllInOneBag.class, method = "hideAllRelics", paramtypez = {})
    public static class HideAllRelicsPatch {
        @SpirePostfixPatch
        public static void postfix(AllInOneBag __instance) {
            __instance.targetX = TopRightButton.hiddenX();
            __instance.targetY = TopRightButton.cornerY();
        }
    }
}
