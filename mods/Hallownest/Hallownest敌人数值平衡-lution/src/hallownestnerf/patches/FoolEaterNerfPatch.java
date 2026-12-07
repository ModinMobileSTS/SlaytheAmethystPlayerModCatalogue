package hallownestnerf.patches;

import Hallownest.monsters.GreenpathEnemies.monsterFoolEater;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 愚人吞食者：54~58 生命，每打出 3 张牌就被咬 11 点且后续每次 +2，同时每回合 +2 力量，
 * 第一层强敌里属于攻防双高的存在。
 * 调整后：46~49 生命，每次等待 +1 力量，咬击起始 9 点。
 */
@SpirePatch2(clz = monsterFoolEater.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class})
public class FoolEaterNerfPatch {

    @SpirePostfixPatch
    public static void postfix(monsterFoolEater __instance) {
        NerfUtil.scaleHp(__instance, 0.85f);
        NerfUtil.setInt(__instance, monsterFoolEater.class, "StrPerWait", 1);
        NerfUtil.setInt(__instance, monsterFoolEater.class, "Trap_DMG", 9);
        NerfUtil.setDamage(__instance, 0, 9);
    }
}
