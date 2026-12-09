package randomforesight.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.vfx.FastCardObtainEffect;
import randomforesight.NeowState;

/**
 * 撤回祝福后，正在播放的「快速获得卡牌」特效同样要作废：
 * 否则已经回退的祝福仍会把那张牌塞回卡组。
 *
 * <p>{@code NeowState.isDropped(effect)} 记录了被撤回作废的特效实例，直接结束它们即可；
 * 判断失败时保持原版行为（{@link SpireReturn#Continue()}）。</p>
 */
@SpirePatch2(clz = FastCardObtainEffect.class, method = "update", paramtypez = {})
public class FastCardObtainPatch {

    @SpirePrefixPatch
    public static SpireReturn<Void> Prefix(FastCardObtainEffect __instance) {
        try {
            if (NeowState.isDropped(__instance)) {
                __instance.isDone = true;
                return SpireReturn.Return(null);
            }
        } catch (Throwable ignored) {
        }
        return SpireReturn.Continue();
    }
}
