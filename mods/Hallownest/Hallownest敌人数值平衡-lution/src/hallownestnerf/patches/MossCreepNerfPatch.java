package hallownestnerf.patches;

import Hallownest.monsters.GreenpathEnemies.monsterMossCreep;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 苔藓爬虫：第一层弱势战斗池会一次出现两只，隐藏时获得 8 点格挡并且逐次递增，
 * 在开局房间里几乎打不动；刺球形态还会获得 2 层甲刺（每次受击反弹 2 点伤害）。
 * 调整后：26~30 生命，隐藏格挡 3 点，最多叠加 2 次（最高 5 点），甲刺 1 层。
 */
@SpirePatch2(clz = monsterMossCreep.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class, float.class})
public class MossCreepNerfPatch {

    @SpirePostfixPatch
    public static void postfix(monsterMossCreep __instance) {
        NerfUtil.scaleHp(__instance, 0.87f);
        NerfUtil.setInt(__instance, monsterMossCreep.class, "Hide_BLOCK", 3);
        NerfUtil.setInt(__instance, monsterMossCreep.class, "chargeMax", 2);
        NerfUtil.setInt(__instance, monsterMossCreep.class, "Spikes_VAL", 1);
    }
}
