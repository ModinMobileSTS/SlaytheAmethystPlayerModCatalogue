package amethyst.pvp.remote;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.powers.AbstractPower;
import java.util.ArrayList;
import pvp_in_the_spire.patches.CharacterSelectScreenPatches;

/**
 * 修复父模组的「靴子（The Boot）」hack 把「无实体」免伤整个吃掉的问题。
 *
 * <p>父模组 {@code CharacterSelectScreenPatches$DamageChangeForBoot} 是
 * {@code AbstractPlayer.damage} 的前置补丁。只要场上有人持有「靴子」
 * （{@code SocketServer.bootNum > 0}），受伤方又正好有「无实体」且当前没有格挡，
 * 它就会把 {@code info.output} 直接改成 5，并置 {@code StopIntangible.stopFlag = true}，
 * 让原版 {@code AbstractPlayer.damage} 里那段
 * {@code if (damageAmount > 1 && hasPower("IntangiblePlayer")) damageAmount = 1;}
 * 的钳制失效。于是「无实体」这个纯免伤 buff 反而挨 5 点。
 *
 * <p>这里在它的 fix 方法返回后，按原版顺序重新钳一次：
 * 靴子先把伤害抬到 5，无实体再把它钳回 1。只改 {@code info.output}，
 * 不碰父模组的私有字段，也不影响没有「无实体」的任何情况（Boot 抬血照旧）。
 */
public final class IntangibleDamageGuard {

    private static final String[] INTANGIBLE_IDS = {"IntangiblePlayer", "Intangible"};

    private IntangibleDamageGuard() {
    }

    private static boolean hasIntangible(AbstractPlayer player) {
        if (player == null || player.powers == null) {
            return false;
        }
        ArrayList<AbstractPower> powers = player.powers;
        for (int i = 0; i < powers.size(); ++i) {
            AbstractPower power = powers.get(i);
            if (power == null || power.ID == null) {
                continue;
            }
            for (int j = 0; j < INTANGIBLE_IDS.length; ++j) {
                if (INTANGIBLE_IDS[j].equals(power.ID)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** 挂在父模组的 Boot hack 之后，把被它关掉的免伤钳制补回来。 */
    @SpirePatch2(clz = CharacterSelectScreenPatches.DamageChangeForBoot.class, method = "fix",
            paramtypez = {AbstractPlayer.class, DamageInfo.class})
    public static class RestoreIntangibleClamp {
        @SpirePostfixPatch
        public static void postfix(Object[] __args) {
            try {
                // 目标方法是静态的，且第一个形参本身就叫 __instance，只能用 __args 取参
                AbstractPlayer player = (AbstractPlayer) __args[0];
                DamageInfo info = (DamageInfo) __args[1];
                if (info == null) {
                    return;
                }
                if (!hasIntangible(player)) {
                    return;
                }
                if (info.output > 1) {
                    RemoteSupport.log("[PvP-Diag] intangible clamp restored: " + info.output + " -> 1");
                    info.output = 1;
                }
            } catch (Throwable ignored) {
                // 出任何问题都让父模组自己的逻辑继续
            }
        }
    }
}
