package hallownestnerf.patches;

import Hallownest.monsters.GreenpathEnemies.monsterAspidMother;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 阿斯匹德之母：55~65 生命，会不断产下幼崽，本体血量比原版第一层最强的普通敌人
 * （异教徒 48~54）还高。
 * 调整后：50~58 生命，幼崽数量不变。
 */
@SpirePatch2(clz = monsterAspidMother.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class, float.class})
public class AspidMotherNerfPatch {

    @SpirePostfixPatch
    public static void postfix(monsterAspidMother __instance) {
        NerfUtil.scaleHp(__instance, 0.9f);
    }
}
