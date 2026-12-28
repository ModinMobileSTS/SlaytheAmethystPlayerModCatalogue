package bundlefoodtimefix;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.powers.AbstractPower;

import java.lang.reflect.Field;

/**
 * bundlecore 的「掐表」（bundlecore.powers.PhysicalTimeWarpPower）会在玩家回合开始若干秒后强制结束玩家回合，
 * 该秒数上限保存在它自己的私有字段 baseTimeLimit 中（每次回合开始被重置为状态层数）。
 *
 * 本补丁把该上限放大 100 倍：baseTimeLimit 直接决定掐表何时触发，所以在它每帧
 * update(int) 之前（本补丁挂在父类 AbstractPower.update 的入口处，掐表自身 update 的第一步就是
 * super.update(slot)）把 baseTimeLimit 重设为 层数 x 100，这样时序判断读到的永远是放大后的值。
 *
 * bundlecore 不在补丁的编译类路径上，因此目标类型用类名匹配，字段用反射读写；
 * 其它任何状态都不会被这个补丁影响，amount（状态图标上的层数）也保持不变。
 */
public class PhysicalTimeWarpTimeLimitPatch {

    /** 时限倍数：原来的 100 倍。 */
    public static final int MULTIPLIER = 100;

    /** bundlecore 掐表状态的类名。 */
    private static final String TARGET_CLASS = "bundlecore.powers.PhysicalTimeWarpPower";

    /** 掐表状态的私有字段：每次回合允许的秒数。 */
    private static final String LIMIT_FIELD = "baseTimeLimit";

    private static Field limitField;

    private static boolean reflectionBroken;

    @SpirePatch2(clz = AbstractPower.class, method = "update", paramtypez = {int.class})
    public static class PowerUpdatePatch {
        @SpirePrefixPatch
        public static void Prefix(AbstractPower __instance) {
            widen(__instance);
        }
    }

    private static void widen(AbstractPower power) {
        if (power == null || reflectionBroken) {
            return;
        }
        if (!TARGET_CLASS.equals(power.getClass().getName())) {
            return;
        }
        int amount = power.amount;
        if (amount <= 0) {
            // 原版层数为 0 或负数时表示“立刻结束回合”，这里保持原样。
            return;
        }
        long scaled = (long) amount * MULTIPLIER;
        float widened = scaled > Integer.MAX_VALUE ? (float) Integer.MAX_VALUE : (float) scaled;
        try {
            Field field = limitField;
            if (field == null) {
                field = power.getClass().getDeclaredField(LIMIT_FIELD);
                field.setAccessible(true);
                limitField = field;
            }
            if (field.getFloat(power) != widened) {
                field.setFloat(power, widened);
            }
        } catch (Throwable t) {
            // 字段缺失或类型变化时退回原版行为，而不是让战斗崩溃。
            reflectionBroken = true;
            t.printStackTrace();
        }
    }
}
