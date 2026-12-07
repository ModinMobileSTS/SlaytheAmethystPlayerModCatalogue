package hallownestnerf.patches;

import Hallownest.monsters.KingdomsEdgeEnemies.monsterSlobberingHusk;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 黏滑躯壳（第三层强敌池「Slobbering_and_Violent」）：生命 200~225，
 * 和同房间的凶暴躯壳（175~185）合计接近 400 生命，远超原版第三层普通房间；
 * 两者死亡时还会各对玩家造成 30 点爆炸伤害（合计 60，超过原版任何单段攻击）。
 * 调整后：生命 130~146，跳跃 11 伤害，死亡爆炸 18。
 */
@SpirePatch2(clz = monsterSlobberingHusk.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class})
public class SlobberingHuskNerfPatch {

    @SpirePostfixPatch
    public static void postfix(monsterSlobberingHusk __instance) {
        NerfUtil.scaleHp(__instance, 0.65f);
        NerfUtil.setInt(__instance, monsterSlobberingHusk.class, "popDmg", 18);
        NerfUtil.setInt(__instance, monsterSlobberingHusk.class, "hopDmg", 11);
        NerfUtil.setDamage(__instance, 1, 11);
    }
}
