package hallownestnerf.patches;

import Hallownest.monsters.KingdomsEdgeEnemies.eliteCollector;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 收藏家（第三层精英）：生命 234~242，高于原版第三层精英（185 左右），
 * 且「跳跃」每次 25 格挡并伴随召唤，很难在合理回合数内解决。
 * 调整后：生命 187~194，跳跃 18 格挡。
 */
@SpirePatch2(clz = eliteCollector.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class, float.class})
public class CollectorNerfPatch {

    @SpirePostfixPatch
    public static void postfix(eliteCollector __instance) {
        NerfUtil.scaleHp(__instance, 0.8f);
        NerfUtil.setInt(__instance, eliteCollector.class, "Hop_BLOCK", 18);
    }
}
