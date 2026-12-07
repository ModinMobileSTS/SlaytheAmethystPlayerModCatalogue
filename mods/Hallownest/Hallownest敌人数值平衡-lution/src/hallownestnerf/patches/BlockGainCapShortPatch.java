package hallownestnerf.patches;

import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.BalanceScale;

/**
 * 一层格挡兜底：GainBlockAction(target, amount)。
 * 覆盖下一个回合格挡（NextTurnBlockPower）等只给目标、不给来源的写法。
 */
@SpirePatch2(clz = GainBlockAction.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {AbstractCreature.class, int.class})
public class BlockGainCapShortPatch {

    @SpirePostfixPatch
    public static void postfix(GainBlockAction __instance) {
        BalanceScale.clampBlockGain(__instance);
    }
}
