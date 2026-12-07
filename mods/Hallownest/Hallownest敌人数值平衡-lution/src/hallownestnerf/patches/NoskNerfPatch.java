package hallownestnerf.patches;

import Hallownest.monsters.CityofTearsEnemies.eliteNosk;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 诺斯克（第二层精英）：第一形态 40~50 生命，现身后第二形态 140 生命，
 * 合计约 190 生命，高于原版第二层精英（165~180），且践踏为 2x12（每回合 24 点伤害）。
 * 调整后：第二形态 120 生命，践踏 2x10。
 */
@SpirePatch2(clz = eliteNosk.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class})
public class NoskNerfPatch {

    @SpirePostfixPatch
    public static void postfix(eliteNosk __instance) {
        NerfUtil.setInt(__instance, eliteNosk.class, "newHP", 120);
        NerfUtil.setInt(__instance, eliteNosk.class, "trampleDmg", 10);
        NerfUtil.setDamage(__instance, 2, 10);
    }
}
