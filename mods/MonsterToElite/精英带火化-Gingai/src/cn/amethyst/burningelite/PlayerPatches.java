package cn.amethyst.burningelite;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.megacrit.cardcrawl.characters.AbstractPlayer;

/**
 * 原版在 AbstractPlayer.preBattlePrep() 里判断
 * “Settings.isFinalActAvailable && 当前节点带火” 后给精英加上强化。
 * 这里在调用期间放开开关，让未解锁心脏的存档也能拿到带火精英的强化。
 */
public final class PlayerPatches {
    private PlayerPatches() {
    }

    @SpirePatch2(clz = AbstractPlayer.class, method = "preBattlePrep", paramtypez = {})
    public static class ForceEmeraldEliteBuff {
        public static void Prefix() {
            BurningEliteFlags.force();
        }

        public static void Postfix() {
            BurningEliteFlags.release();
        }
    }
}
