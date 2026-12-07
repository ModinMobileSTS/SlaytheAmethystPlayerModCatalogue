package hallownestnerf.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import hallownestnerf.BalanceScale;

/**
 * 兜底：Hallownest 敌人生成时，若生命值明显超出原版同章同类型敌人的范围，
 * 压回该章上限（例如第三层普通敌人 190、精英 290、Boss 500）。
 */
@SpirePatch2(clz = AbstractMonster.class, method = "setHp", paramtypez = {int.class, int.class})
public class HpCapPatch {

    @SpirePostfixPatch
    public static void postfix(AbstractMonster __instance) {
        BalanceScale.clampHp(__instance);
    }
}
