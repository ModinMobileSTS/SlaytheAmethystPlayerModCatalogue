package hallownestnerf.patches;

import Hallownest.monsters.CityofTearsEnemies.eliteSoulWarrior;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.NerfUtil;

/**
 * 灵魂战士（第二层精英）：生命 158~164 与原版精英相当，但「疾退」一次给 24 格挡，
 * 反复叠盾后拖延过久（原版第二层精英的格挡手段普遍在 12~18）。
 * 调整后：疾退 18 格挡，其余数值不变。
 */
@SpirePatch2(clz = eliteSoulWarrior.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {float.class, float.class})
public class SoulWarriorNerfPatch {

    @SpirePostfixPatch
    public static void postfix(eliteSoulWarrior __instance) {
        NerfUtil.setInt(__instance, eliteSoulWarrior.class, "Skitter_BLOCK", 18);
    }
}
