package hallownestnerf.patches;

import Hallownest.monsters.CityofTearsEnemies.monsterMistake;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 错误（第二层弱敌池「2_Mistakes」/强敌池「3_Mistakes」）：52~56 生命，
 * 撞一下 10 伤害，还会不断塞状态牌。
 * 三只一起出现时相当于 165 生命 + 每回合 30 伤害，明显高于原版第二层早期房间。
 * 调整后：44~48 生命，撞击 8。
 */
@SpirePatch2(clz = monsterMistake.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class, float.class})
public class MistakeNerfPatch {

    @SpirePostfixPatch
    public static void postfix(monsterMistake __instance) {
        NerfUtil.scaleHp(__instance, 0.85f);
        NerfUtil.setInt(__instance, monsterMistake.class, "Charge_DMG", 8);
        NerfUtil.setDamage(__instance, 0, 8);
    }
}
