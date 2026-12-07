package hallownestnerf.patches;

import Hallownest.monsters.CityofTearsEnemies.monsterMisterMushroom;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 蘑菇先生（第二层强敌池）：120~125 生命，蓄力期间每回合 +1 力量、7 格挡、回 6 血，
 * 生命值高于原版第二层普通敌人上限（蛇颈龙 114），又有自愈，单人房间很难在两三回合内解决。
 * 调整后：108~113 生命，每回合回血 4。
 */
@SpirePatch2(clz = monsterMisterMushroom.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class, float.class})
public class MisterMushroomNerfPatch {

    @SpirePostfixPatch
    public static void postfix(monsterMisterMushroom __instance) {
        NerfUtil.scaleHp(__instance, 0.9f);
        NerfUtil.setInt(__instance, monsterMisterMushroom.class, "HpGain", 4);
    }
}
