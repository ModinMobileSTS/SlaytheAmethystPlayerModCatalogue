package hallownestnerf.patches;

import Hallownest.monsters.GreenpathEnemies.minionFly;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 复仇苍蝇（反击蝇之王召唤，最多 4 只）：只有 9~12 生命，却能一次咬 12 点。
 * 第一层精英战里四只苍蝇同场时，单回合爆发远高于原版第一层的召唤物。
 * 调整后：咬击 9 点。
 */
@SpirePatch2(clz = minionFly.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class, float.class})
public class FlyNerfPatch {

    @SpirePostfixPatch
    public static void postfix(minionFly __instance) {
        NerfUtil.setInt(__instance, minionFly.class, "Poon_DMG", 9);
        NerfUtil.setDamage(__instance, 0, 9);
    }
}
