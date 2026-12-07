package hallownestnerf.patches;

import Hallownest.monsters.GreenpathEnemies.BossHornet;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 大黄蜂（第一层Boss）：234~242 生命与原版一层Boss相当，但叠加了开场甲刺、12 点格挡 + 4 层甲刺、
 * 3x5 伤害 + 每段 5 格挡的风暴，以及每次受创 10 点格挡的招架，防御远超原版一层Boss。
 * 调整后：206~213 生命；开场甲刺 3 层；蛛网风暴 3 段 4 伤害 + 每段 3 格挡；
 * 尖刺 9 格挡 + 3 层甲刺；招架 7 格挡；反击 14 伤害；冲刺 2x6；针线 8 伤害。
 */
@SpirePatch2(clz = BossHornet.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class, float.class})
public class HornetNerfPatch {

    @SpirePostfixPatch
    public static void postfix(BossHornet __instance) {
        NerfUtil.scaleHp(__instance, 0.88f);

        NerfUtil.setInt(__instance, BossHornet.class, "STARTING_PLATED_THORNS", 3);

        NerfUtil.setInt(__instance, BossHornet.class, "DASH_DMG", 6);
        NerfUtil.setDamage(__instance, 0, 6);

        NerfUtil.setInt(__instance, BossHornet.class, "NEEDLE_DMG", 8);
        NerfUtil.setDamage(__instance, 1, 8);

        NerfUtil.setInt(__instance, BossHornet.class, "STORM_DMG_EACH", 4);
        NerfUtil.setDamage(__instance, 2, 4);
        NerfUtil.setInt(__instance, BossHornet.class, "STORM_BLOCK_EACH", 3);

        NerfUtil.setInt(__instance, BossHornet.class, "SPIKES_BLOCK", 9);
        NerfUtil.setInt(__instance, BossHornet.class, "SPIKES_BUFF", 3);
        NerfUtil.setInt(__instance, BossHornet.class, "Parry_BLOCK", 7);

        NerfUtil.setInt(__instance, BossHornet.class, "RIPOSTE_BASE", 14);
        NerfUtil.setDamage(__instance, 3, 14);
    }
}
