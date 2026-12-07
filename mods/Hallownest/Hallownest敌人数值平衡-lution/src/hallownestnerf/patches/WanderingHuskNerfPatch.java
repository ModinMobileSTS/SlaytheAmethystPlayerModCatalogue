package hallownestnerf.patches;

import Hallownest.monsters.KingdomsEdgeEnemies.monsterWanderingHusk;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 游荡躯壳本身是第三层（王国边缘）的敌人数值，但它被放进了第一层的强敌池
 * （遭遇「Wandering_and_Horned」）。
 * 因此只在第一层（Greenpath）时削弱：27~29 生命，攻击 7，虚弱仍为 1 层。
 * 第三层保持原数值。
 */
@SpirePatch2(clz = monsterWanderingHusk.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class, float.class, boolean.class})
public class WanderingHuskNerfPatch {

    @SpirePostfixPatch
    public static void postfix(monsterWanderingHusk __instance) {
        if (!NerfUtil.inFirstAct()) {
            return;
        }
        NerfUtil.scaleHp(__instance, 0.9f);
        NerfUtil.setInt(__instance, monsterWanderingHusk.class, "Attack_DMG", 7);
        NerfUtil.setDamage(__instance, 0, 7);
    }
}
