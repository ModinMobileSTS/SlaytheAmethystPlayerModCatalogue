package hallownestnerf.patches;

import Hallownest.monsters.GreenpathEnemies.monsterOoma;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 欧玛（第一层强敌「1_Ooma_and_2_Uuma」的队长）：36~42 生命，
 * 每两回合浮动 8 伤害 + 8 格挡，死亡自爆 22 伤害。
 * 第一层的自爆伤害应当低于原版第一层精英的大招（16~20），
 * 调整后自爆 18、浮动 6 格挡。
 */
@SpirePatch2(clz = monsterOoma.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class, float.class})
public class OomaNerfPatch {

    @SpirePostfixPatch
    public static void postfix(monsterOoma __instance) {
        NerfUtil.setInt(__instance, monsterOoma.class, "Boom_DMG", 18);
        NerfUtil.setDamage(__instance, 1, 18);
        NerfUtil.setInt(__instance, monsterOoma.class, "Rise_BLOCK", 6);
    }
}
