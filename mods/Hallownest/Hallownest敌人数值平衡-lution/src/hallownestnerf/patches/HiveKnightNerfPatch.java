package hallownestnerf.patches;

import Hallownest.monsters.KingdomsEdgeEnemies.eliteHiveKnight;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 蜂巢骑士（第三层精英）：生命 265~275，远超原版第三层精英（185 左右），
 * 同时冲撞 24 伤害、跳跃 24 格挡、还会召唤蜂群，攻防血三方面都超标。
 * 调整后：生命 190~198，冲撞 18，跳跃 18 格挡。
 */
@SpirePatch2(clz = eliteHiveKnight.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class, float.class})
public class HiveKnightNerfPatch {

    @SpirePostfixPatch
    public static void postfix(eliteHiveKnight __instance) {
        NerfUtil.scaleHp(__instance, 0.72f);
        NerfUtil.setInt(__instance, eliteHiveKnight.class, "Lunge_DMG", 18);
        NerfUtil.setDamage(__instance, 0, 18);
        NerfUtil.setInt(__instance, eliteHiveKnight.class, "Leap_BLOCK", 18);
    }
}
