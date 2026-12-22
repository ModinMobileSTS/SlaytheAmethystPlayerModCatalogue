package timeflowdoublepatch;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import outerwildsmod.relics.NomaiStatue;

/**
 * 「时间流逝」加倍。
 *
 * 挪麦雕像的 addCounter(int) 是所有「时间流逝」的来源：
 * 进入房间 +1、战斗胜利 +1、获得卡牌 +1（日志 +3）。
 * 原方法已经把 counter 增加 num 并封顶在 22；这里在它之后再叠加一次同样的 num，
 * 于是上述增量变成 +2 / +2 / +2（日志 +6），到 22 的节奏随之加倍。
 */
@SpirePatch2(
    cls = "outerwildsmod.relics.NomaiStatue",
    method = "addCounter",
    paramtypez = { int.class }
)
public final class NomaiStatueAddCounterPatch {
    private NomaiStatueAddCounterPatch() {
    }

    @SpirePostfixPatch
    public static void Postfix(NomaiStatue __instance, Object[] __args) {
        int num = ((Integer) __args[0]).intValue();
        if (num <= 0 || __instance.counter >= 22) {
            return;
        }
        __instance.counter = Math.min(22, __instance.counter + num);
        if (__instance.counter >= 22) {
            __instance.beginLongPulse();
        }
    }
}
