package hallownestnerf.patches;

import Hallownest.monsters.GreenpathEnemies.monsterBaldur;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 巴德尔：第一层开局池会以两只出现，缩成球时自带 5~7 点甲壳层数，
 * 滚撞时又是 5~6 点伤害 + 5~6 点格挡，两只加起来比原版开局的弱敌硬得多。
 * 调整后：15~18 生命，甲壳 3 层，蜷缩 3 格挡，滚撞 2 格挡。
 */
@SpirePatch2(clz = monsterBaldur.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class, float.class})
public class BaldurNerfPatch {

    @SpirePostfixPatch
    public static void postfix(monsterBaldur __instance) {
        NerfUtil.scaleHp(__instance, 0.82f);
        NerfUtil.setInt(__instance, monsterBaldur.class, "StartingCurls", 3);
        NerfUtil.setInt(__instance, monsterBaldur.class, "Curl_BLOCK", 3);
        NerfUtil.setInt(__instance, monsterBaldur.class, "Rollout_BLOCK", 2);
    }
}
