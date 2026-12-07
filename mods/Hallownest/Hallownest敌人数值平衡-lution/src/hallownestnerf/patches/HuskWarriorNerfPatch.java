package hallownestnerf.patches;

import Hallownest.monsters.GreenpathEnemies.monsterHuskWarrior;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 躯壳战士出现在第一层弱敌池（2.0 权重）与强敌池，原本 35~45 生命、
 * 攻击 6 + 格挡 6、防御 8 格挡 + 1 力量、蓄力时获得 4 层甲板护甲。
 * 一层玩家没有破甲手段，甲板护甲层数过高时整套初始卡组都会被抵掉。
 * 调整后：约 30~38 生命，攻击 5 + 格挡 3，防御 5 格挡，蓄力甲板护甲 2 层。
 */
@SpirePatch2(clz = monsterHuskWarrior.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class})
public class HuskWarriorNerfPatch {

    @SpirePostfixPatch
    public static void postfix(monsterHuskWarrior __instance) {
        NerfUtil.scaleHp(__instance, 0.85f);
        NerfUtil.setInt(__instance, monsterHuskWarrior.class, "attdefAtt", 5);
        NerfUtil.setDamage(__instance, 0, 5);
        NerfUtil.setInt(__instance, monsterHuskWarrior.class, "attdefDef", 3);
        NerfUtil.setInt(__instance, monsterHuskWarrior.class, "flurryDamage", 3);
        NerfUtil.setDamage(__instance, 1, 3);
        NerfUtil.setInt(__instance, monsterHuskWarrior.class, "shieldVal", 5);
        NerfUtil.setInt(__instance, monsterHuskWarrior.class, "chargeBuff", 2);
    }
}
