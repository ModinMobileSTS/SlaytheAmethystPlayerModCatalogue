package hallownestnerf.patches;

import Hallownest.monsters.KingdomsEdgeEnemies.monsterHiveSoldier;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 蜂巢士兵（第三层强敌池「2_Soldiers_and_1_Guardian」）：58~62 生命，
 * 回旋 3x6 伤害同时每次给 20 格挡；两只一起时每回合 40 格挡，玩家很难推进。
 * 调整后：回旋格挡 14，其余数值不变。
 */
@SpirePatch2(clz = monsterHiveSoldier.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class, float.class})
public class HiveSoldierNerfPatch {

    @SpirePostfixPatch
    public static void postfix(monsterHiveSoldier __instance) {
        NerfUtil.setInt(__instance, monsterHiveSoldier.class, "Recoil_BLOCK", 14);
    }
}
