package hallownestnerf.patches;

import Hallownest.monsters.KingdomsEdgeEnemies.minionWingedZoteling;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 飞翼佐特灵（灰王子佐特召唤）：生命 66~70，同样远高于原版首领召唤物（25~50）。
 * 调整后：生命 46~49，镰刀 3x4 与飞行效果不变。
 */
@SpirePatch2(clz = minionWingedZoteling.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class, float.class})
public class WingedZotelingNerfPatch {

    @SpirePostfixPatch
    public static void postfix(minionWingedZoteling __instance) {
        NerfUtil.scaleHp(__instance, 0.7f);
    }
}
