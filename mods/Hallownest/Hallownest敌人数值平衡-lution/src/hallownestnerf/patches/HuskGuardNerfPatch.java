package hallownestnerf.patches;

import Hallownest.monsters.GreenpathEnemies.monsterHuskGuard;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 躯壳守卫是第一层弱势战斗池里的单独敌人，原本 44~50 生命、每回合 7 伤害 + 7 格挡，
 * 蓄力后打出 17 点重击，强度接近原版精英。
 * 调整后：34~39 生命，攻击 6，格挡 3（原版一层最高格挡为颚虫的 5~6），重击 13。
 */
@SpirePatch2(clz = monsterHuskGuard.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class, float.class})
public class HuskGuardNerfPatch {

    @SpirePostfixPatch
    public static void postfix(monsterHuskGuard __instance) {
        NerfUtil.scaleHp(__instance, 0.78f);
        NerfUtil.setInt(__instance, monsterHuskGuard.class, "Flop_DMG", 6);
        NerfUtil.setDamage(__instance, 0, 6);
        NerfUtil.setInt(__instance, monsterHuskGuard.class, "Flop_BLOCK", 3);
        NerfUtil.setInt(__instance, monsterHuskGuard.class, "Smash_DMG", 13);
    }
}
