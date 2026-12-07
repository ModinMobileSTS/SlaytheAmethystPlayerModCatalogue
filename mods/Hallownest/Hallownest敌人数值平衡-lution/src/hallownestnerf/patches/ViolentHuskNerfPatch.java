package hallownestnerf.patches;

import Hallownest.monsters.KingdomsEdgeEnemies.monsterViolentHusk;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 凶暴躯壳（第三层强敌池「Slobbering_and_Violent」）：生命 175~185，
 * 单体已接近精英水平，死亡时还会造成 30 点爆炸伤害。
 * 调整后：生命 126~133，冲锋 11 伤害，死亡爆炸 18。
 */
@SpirePatch2(clz = monsterViolentHusk.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class})
public class ViolentHuskNerfPatch {

    @SpirePostfixPatch
    public static void postfix(monsterViolentHusk __instance) {
        NerfUtil.scaleHp(__instance, 0.72f);
        NerfUtil.setInt(__instance, monsterViolentHusk.class, "popDmg", 18);
        NerfUtil.setInt(__instance, monsterViolentHusk.class, "chargeDmg", 11);
        NerfUtil.setDamage(__instance, 1, 11);
    }
}
