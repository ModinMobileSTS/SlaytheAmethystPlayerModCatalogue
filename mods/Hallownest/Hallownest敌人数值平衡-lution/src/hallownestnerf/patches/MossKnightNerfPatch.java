package hallownestnerf.patches;

import Hallownest.monsters.GreenpathEnemies.eliteMossKnight;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 苔藓骑士（第一层精英）：85~95 生命本身接近原版精英，但防御姿态是 15 格挡 + 下回合 15 格挡，
 * 半血后进入「叶形态」拿到 35 点格挡 + 壁垒并持续回血，一场战斗会被拖得极长。
 * 调整后：77~86 生命，防御姿态 10 格挡（含下回合），连击 12 伤害 + 6 格挡，
 * 叶形态 20 格挡、每次回复 3 点生命。
 */
@SpirePatch2(clz = eliteMossKnight.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class})
public class MossKnightNerfPatch {

    @SpirePostfixPatch
    public static void postfix(eliteMossKnight __instance) {
        NerfUtil.scaleHp(__instance, 0.9f);
        NerfUtil.setInt(__instance, eliteMossKnight.class, "stanceDef", 10);
        NerfUtil.setInt(__instance, eliteMossKnight.class, "comboDef", 6);
        NerfUtil.setInt(__instance, eliteMossKnight.class, "comboDmg", 12);
        NerfUtil.setDamage(__instance, 0, 12);
        NerfUtil.setInt(__instance, eliteMossKnight.class, "leafBlock", 20);
        NerfUtil.setInt(__instance, eliteMossKnight.class, "leafHeal", 6);
    }
}
