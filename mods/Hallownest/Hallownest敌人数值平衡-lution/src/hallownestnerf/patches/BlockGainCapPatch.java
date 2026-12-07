package hallownestnerf.patches;

import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import hallownestnerf.BalanceScale;

/**
 * 一层格挡兜底：GainBlockAction(target, source, amount)。
 * 玩家在第一层只有初始卡组，单次获得的格挡一律压到上限以内。
 */
@SpirePatch2(clz = GainBlockAction.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {AbstractCreature.class, AbstractCreature.class, int.class})
public class BlockGainCapPatch {

    @SpirePostfixPatch
    public static void postfix(GainBlockAction __instance) {
        BalanceScale.clampBlockGain(__instance);
    }
}
