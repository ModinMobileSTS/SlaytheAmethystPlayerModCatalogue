package hallownestnerf.patches;

import Hallownest.monsters.KingdomsEdgeEnemies.monsterGreatHopper;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 大跳虫（第三层强敌池「2_Great」）：74~80 生命，背面 10 伤害 + 18 格挡，
 * 两只一起时每回合约 20 伤害、36 格挡，总有效血量接近精英。
 * 调整后：67~74 生命，背面格挡 13。
 */
@SpirePatch2(clz = monsterGreatHopper.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class, float.class, boolean.class})
public class GreatHopperNerfPatch {

    @SpirePostfixPatch
    public static void postfix(monsterGreatHopper __instance) {
        NerfUtil.scaleHp(__instance, 0.92f);
        NerfUtil.setInt(__instance, monsterGreatHopper.class, "BAttack_BLOCK", 13);
    }
}
