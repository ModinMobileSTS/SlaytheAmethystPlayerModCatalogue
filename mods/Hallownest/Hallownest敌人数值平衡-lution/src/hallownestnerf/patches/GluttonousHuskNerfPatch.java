package hallownestnerf.patches;

import Hallownest.monsters.CityofTearsEnemies.monsterGluttonousHusk;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 暴食躯壳（第二层强敌池「Glutton_and_Coward」）：62~68 生命，但开局自带 4 点力量，
 * 横扫 2x7 实际变成 2x11（每回合 22 伤害），重踏 11 变 15，与同房间的怯懦躯壳叠加后伤害过高。
 * 调整后：开局力量 2（横扫 2x9、重踏 13），生命不变。
 */
@SpirePatch2(clz = monsterGluttonousHusk.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class, float.class})
public class GluttonousHuskNerfPatch {

    @SpirePostfixPatch
    public static void postfix(monsterGluttonousHusk __instance) {
        NerfUtil.setInt(__instance, monsterGluttonousHusk.class, "Starting_Strength", 2);
    }
}
