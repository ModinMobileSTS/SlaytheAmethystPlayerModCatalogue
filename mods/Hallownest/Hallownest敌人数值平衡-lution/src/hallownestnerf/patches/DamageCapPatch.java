package hallownestnerf.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import hallownestnerf.BalanceScale;

/**
 * 兜底：Hallownest 敌人每回合掷意图前，把超出原版同章上限的单段攻击伤害压低
 * （一层 20 / 二层 30 / 三层 45），避免出现远超玩家血量的单段爆发。
 * 在 getMove 之前执行，因此意图上显示的伤害与实际结算一致。
 */
@SpirePatch2(clz = AbstractMonster.class, method = "rollMove", paramtypez = {})
public class DamageCapPatch {

    @SpirePrefixPatch
    public static void prefix(AbstractMonster __instance) {
        BalanceScale.clampDamage(__instance);
    }
}
