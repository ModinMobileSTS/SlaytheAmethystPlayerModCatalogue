package hallownestnerf.patches;

import Hallownest.monsters.CityofTearsEnemies.monsterMantisYouth;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 螳螂幼体（第二层弱敌池「3_Youths」/强敌池「Warrior_and_Youth」）：38~42 生命，
 * 镰刀 2x5 并叠加易伤；三只一起约 120 生命 + 每回合 30 伤害，比原版第二层早期房间硬。
 * 调整后：32~36 生命，伤害不变。
 */
@SpirePatch2(clz = monsterMantisYouth.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class, float.class})
public class MantisYouthNerfPatch {

    @SpirePostfixPatch
    public static void postfix(monsterMantisYouth __instance) {
        NerfUtil.scaleHp(__instance, 0.85f);
    }
}
