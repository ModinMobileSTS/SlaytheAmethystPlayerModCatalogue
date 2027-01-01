package loadoutbutton;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import loadout.relics.AllInOneBag;

@SpirePatch2(clz = AllInOneBag.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {})
public class AllInOneBagCtorPatch {

    @SpirePostfixPatch
    public static void postfix(AllInOneBag __instance) {
        // 用右上角方形按钮的判定框替换原来的左侧竖长标签判定框
        TopRightButton.applyHitbox(__instance);
        // 初始位置：屏幕右侧外，进入游戏后由 showButton() 滑入右上角
        __instance.currentX = TopRightButton.hiddenX();
        __instance.targetX = TopRightButton.hiddenX();
        __instance.currentY = TopRightButton.cornerY();
        __instance.targetY = TopRightButton.cornerY();
    }
}
