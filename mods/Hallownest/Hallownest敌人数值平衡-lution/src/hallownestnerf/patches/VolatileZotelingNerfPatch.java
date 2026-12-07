package hallownestnerf.patches;

import Hallownest.monsters.KingdomsEdgeEnemies.minionVolatileZoteling;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 爆裂佐特灵（灰王子佐特召唤）：死亡时对玩家造成 30 点爆炸伤害，
 * 一次召唤多只时等于强制吃下远超原版单段攻击的伤害。
 * 调整后：爆炸 16，生命不变。
 */
@SpirePatch2(clz = minionVolatileZoteling.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class, float.class})
public class VolatileZotelingNerfPatch {

    @SpirePostfixPatch
    public static void postfix(minionVolatileZoteling __instance) {
        NerfUtil.setInt(__instance, minionVolatileZoteling.class, "Boom_DMG", 16);
        NerfUtil.setDamage(__instance, 0, 16);
    }
}
