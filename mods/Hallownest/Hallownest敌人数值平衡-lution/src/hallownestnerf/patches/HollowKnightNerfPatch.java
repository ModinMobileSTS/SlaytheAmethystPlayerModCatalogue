package hallownestnerf.patches;

import Hallownest.monsters.KingdomsEdgeEnemies.BossHollowKnight;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 空洞骑士（第三层 Boss）：生命 450~465，正好是原版生命最高的 Boss（时光吞噬者 456）的水平，
 * 但本模组第三层已有另一个 500+ 生命的 Boss，两个都这么厚把章节拖得过长。
 * 调整后：生命 414~428，伤害与格挡不变。
 */
@SpirePatch2(clz = BossHollowKnight.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class, float.class})
public class HollowKnightNerfPatch {

    @SpirePostfixPatch
    public static void postfix(BossHollowKnight __instance) {
        NerfUtil.scaleHp(__instance, 0.92f);
    }
}
