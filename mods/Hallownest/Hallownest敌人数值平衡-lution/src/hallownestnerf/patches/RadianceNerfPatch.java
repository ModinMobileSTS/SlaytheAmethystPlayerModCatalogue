package hallownestnerf.patches;

import Hallownest.monsters.KingdomsEdgeEnemies.BossRadiance;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 辐光（第三层终局Boss）：550~600 生命，远高于原版三层Boss（时间吞噬者 456、觉醒者 300+320），
 * 而且同时拥有无敌回合、23 格挡 + 柔韧、25 点自愈和清debuff，难以在合理回合内终结。
 * 调整后：468~510 生命；自愈 16；剑墙 18 格挡 + 2 层柔韧；感染 4 层；
 * 灼日之光 40；剑雨 7；光球 9；翼击 8。
 */
@SpirePatch2(clz = BossRadiance.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {})
public class RadianceNerfPatch {

    @SpirePostfixPatch
    public static void postfix(BossRadiance __instance) {
        NerfUtil.scaleHp(__instance, 0.85f);

        NerfUtil.setInt(__instance, BossRadiance.class, "screamHeal", 16);
        NerfUtil.setInt(__instance, BossRadiance.class, "infectAmt", 4);
        NerfUtil.setInt(__instance, BossRadiance.class, "wallDef", 18);
        NerfUtil.setInt(__instance, BossRadiance.class, "wallPwr", 2);

        NerfUtil.setInt(__instance, BossRadiance.class, "swordsDmg", 7);
        NerfUtil.setDamage(__instance, 1, 7);

        NerfUtil.setInt(__instance, BossRadiance.class, "bigbeamDmg", 40);
        NerfUtil.setDamage(__instance, 2, 40);

        NerfUtil.setInt(__instance, BossRadiance.class, "ballDmg", 9);
        NerfUtil.setDamage(__instance, 3, 9);

        NerfUtil.setInt(__instance, BossRadiance.class, "wingDmg", 8);
        NerfUtil.setDamage(__instance, 4, 8);
    }
}
