package hallownestnerf.patches;

import Hallownest.monsters.CityofTearsEnemies.monsterFlukemon;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 吸虫（第二层弱敌池「Flukemon_and_Top」/强敌池「2_Flukemon」）：44~48 生命，
 * 死亡时会对玩家造成 11 点伤害；出现在开局房间时相当于无法规避的额外伤害。
 * 调整后：死亡自爆 8，其余数值不变。
 */
@SpirePatch2(clz = monsterFlukemon.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class, float.class})
public class FlukemonNerfPatch {

    @SpirePostfixPatch
    public static void postfix(monsterFlukemon __instance) {
        NerfUtil.setInt(__instance, monsterFlukemon.class, "Death_DMG", 8);
    }
}
