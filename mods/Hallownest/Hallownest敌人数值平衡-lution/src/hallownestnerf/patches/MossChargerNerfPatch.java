package hallownestnerf.patches;

import Hallownest.monsters.GreenpathEnemies.monsterMossCharger;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 苔藓冲锋者：开局即获得壁垒 + 6 层金属化 + 22 点格挡，破壳期间还会每回合提升力量，
 * 第一层没有任何牌组能在合理回合内打穿；壁垒让格挡永不消失，金属化层数直接累积成护甲墙。
 * 调整后：开局 8 点格挡 + 2 层金属化，冲锋伤害 5。
 */
@SpirePatch2(clz = monsterMossCharger.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class})
public class MossChargerNerfPatch {

    @SpirePostfixPatch
    public static void postfix(monsterMossCharger __instance) {
        NerfUtil.setInt(__instance, monsterMossCharger.class, "Starting_BLOCK", 8);
        NerfUtil.setInt(__instance, monsterMossCharger.class, "Starting_ARMOR", 2);
        NerfUtil.setInt(__instance, monsterMossCharger.class, "Attack_DMG", 5);
        NerfUtil.setDamage(__instance, 0, 5);
    }
}
