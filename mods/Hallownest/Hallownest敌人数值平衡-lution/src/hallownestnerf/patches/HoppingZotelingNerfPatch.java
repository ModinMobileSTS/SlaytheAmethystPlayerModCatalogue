package hallownestnerf.patches;

import Hallownest.monsters.KingdomsEdgeEnemies.minionHoppingZoteling;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 跳跃佐特灵（灰王子佐特召唤，最多 5 只）：生命 70~76，
 * 而原版首领召唤物普遍只有 25~50 生命（例如收藏家的火炬头 40）。
 * 调整后：生命 48~52，跳跃 7 伤害与塞牌效果不变。
 */
@SpirePatch2(clz = minionHoppingZoteling.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class, float.class})
public class HoppingZotelingNerfPatch {

    @SpirePostfixPatch
    public static void postfix(minionHoppingZoteling __instance) {
        NerfUtil.scaleHp(__instance, 0.68f);
    }
}
