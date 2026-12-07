package hallownestnerf.patches;

import Hallownest.monsters.KingdomsEdgeEnemies.monsterHornedHusk;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 有角躯壳同样是第三层数值被塞进第一层强敌池的敌人：32~36 生命、
 * 每两回合 12 点格挡，并附带 8 点伤害 + 1 层残废。
 * 只在第一层削弱：29~32 生命，格挡 7，攻击 7。第三层保持原数值。
 */
@SpirePatch2(clz = monsterHornedHusk.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class, float.class, boolean.class})
public class HornedHuskNerfPatch {

    @SpirePostfixPatch
    public static void postfix(monsterHornedHusk __instance) {
        if (!NerfUtil.inFirstAct()) {
            return;
        }
        NerfUtil.scaleHp(__instance, 0.9f);
        NerfUtil.setInt(__instance, monsterHornedHusk.class, "Attack_DMG", 7);
        NerfUtil.setDamage(__instance, 0, 7);
        NerfUtil.setInt(__instance, monsterHornedHusk.class, "Wander_BLOCK", 7);
    }
}
