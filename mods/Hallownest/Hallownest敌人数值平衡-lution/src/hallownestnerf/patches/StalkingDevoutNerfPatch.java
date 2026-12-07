package hallownestnerf.patches;

import Hallownest.monsters.KingdomsEdgeEnemies.eliteStalkingDevout;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 潜行信徒（第三层精英）：生命 180~190 与原版精英相当，但同时带 30 格挡、25 反击格挡、
 * 10 回血、3x11 连斩，并召唤两只织网者，防御端远超原版精英。
 * 调整后：大格挡 30->22，反击格挡 25->18，回血 10->8，伤害不变。
 */
@SpirePatch2(clz = eliteStalkingDevout.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class})
public class StalkingDevoutNerfPatch {

    @SpirePostfixPatch
    public static void postfix(eliteStalkingDevout __instance) {
        NerfUtil.setInt(__instance, eliteStalkingDevout.class, "bigBlock", 22);
        NerfUtil.setInt(__instance, eliteStalkingDevout.class, "recoilBlock", 18);
        NerfUtil.setInt(__instance, eliteStalkingDevout.class, "bigHeal", 8);
    }
}
