package hallownestnerf.patches;

import Hallownest.monsters.GreenpathEnemies.monsterMosskin;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 不稳定苔藓：38~40 生命，受创时 6 格挡 + 2 力量，死亡时再对玩家造成 12 伤害，
 * 与同池的苔藓爬虫一起出现时相当于多一个隐形血包 + 一次额外重击。
 * 调整后：34~36 生命，受创格挡 5，死亡自爆 9。
 */
@SpirePatch2(clz = monsterMosskin.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class})
public class MosskinNerfPatch {

    @SpirePostfixPatch
    public static void postfix(monsterMosskin __instance) {
        NerfUtil.scaleHp(__instance, 0.9f);
        NerfUtil.setInt(__instance, monsterMosskin.class, "Death_DMG", 9);
        NerfUtil.setDamage(__instance, 0, 9);
        NerfUtil.setInt(__instance, monsterMosskin.class, "Hurt_BLOCK", 5);
    }
}
