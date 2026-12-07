package hallownestnerf.patches;

import Hallownest.monsters.CityofTearsEnemies.monsterMantisWarrior;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 螳螂战士（第二层强敌池「Warrior_and_Youth」）：60~64 生命，上挑 16 伤害、
 * 横斩 11 + 12 格挡，还会「战舞」一次 +4 力量；配合螳螂幼体时成长过快。
 * 调整后：上挑 14，战舞 +3 力量。
 */
@SpirePatch2(clz = monsterMantisWarrior.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class, float.class})
public class MantisWarriorNerfPatch {

    @SpirePostfixPatch
    public static void postfix(monsterMantisWarrior __instance) {
        NerfUtil.setInt(__instance, monsterMantisWarrior.class, "Up_DMG", 14);
        NerfUtil.setDamage(__instance, 1, 14);
        NerfUtil.setInt(__instance, monsterMantisWarrior.class, "Dance_BUFF", 3);
    }
}
