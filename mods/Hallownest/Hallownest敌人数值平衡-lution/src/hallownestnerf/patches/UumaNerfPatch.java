package hallownestnerf.patches;

import Hallownest.monsters.GreenpathEnemies.monsterUuma;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 乌玛（第一层弱敌池「2_ Uuma」）：23~29 生命，但开局自带 3 层甲板护甲（每次受击减 3 伤害），
 * 两只一起时第一层前几个房间的多段攻击几乎打不动；后退动作还有 7 点格挡。
 * 调整后：开局甲板护甲 1 层，后退格挡 4（生命与 4/6 伤害不变）。
 */
@SpirePatch2(clz = monsterUuma.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class, float.class})
public class UumaNerfPatch {

    @SpirePostfixPatch
    public static void postfix(monsterUuma __instance) {
        NerfUtil.setInt(__instance, monsterUuma.class, "StartingPlates", 1);
        NerfUtil.setInt(__instance, monsterUuma.class, "Away_BLOCK", 4);
    }
}
