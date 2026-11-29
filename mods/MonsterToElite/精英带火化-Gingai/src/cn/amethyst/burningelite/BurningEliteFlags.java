package cn.amethyst.burningelite;

import com.megacrit.cardcrawl.core.Settings;

/**
 * 原版带火精英（燃烧精英）的火焰特效、进战强化都由
 * Settings.isFinalActAvailable（心脏是否解锁）把关。
 * 这里在调用原版逻辑期间临时放开该开关，结束后原样还原，
 * 这样即使当前存档还没解锁心脏，精英房也能正常“带火”。
 */
public final class BurningEliteFlags {
    private static boolean savedValue = false;
    private static int depth = 0;

    private BurningEliteFlags() {
    }

    public static void force() {
        if (depth == 0) {
            savedValue = Settings.isFinalActAvailable;
            if (!savedValue) {
                Settings.isFinalActAvailable = true;
            }
        }
        ++depth;
    }

    public static void release() {
        if (depth == 0) {
            return;
        }
        --depth;
        if (depth == 0) {
            Settings.isFinalActAvailable = savedValue;
        }
    }
}
