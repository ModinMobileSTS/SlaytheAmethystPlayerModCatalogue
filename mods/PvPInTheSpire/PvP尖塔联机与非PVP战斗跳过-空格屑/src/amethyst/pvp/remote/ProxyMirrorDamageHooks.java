package amethyst.pvp.remote;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.powers.AbstractPower;
import java.util.ArrayList;
import java.util.HashMap;
import pvp_in_the_spire.character.PlayerMonster;
import pvp_in_the_spire.powers.PowerShell;

/**
 * 让「对方替身上镜像出来的 buff」真正参与伤害结算。
 *
 * <p>父模组把收到的 buff 套在替身身上时会包一层 {@link PowerShell}：它只复制
 * name / ID / amount / 图标，<b>没有重写任何伤害钩子</b>。所以
 * {@code PlayerMonster.damage} → {@code changeDamageInfo} 里那圈
 * {@code p.onAttackedToChangeDamage(...)} 对镜像 buff 全是空转，
 * 于是「减少受到的 X 点伤害」这类效果在攻击方屏幕上永远不结算，
 * 只会在受伤方自己的客户端结算 → 两边读数分叉。
 *
 * <p>这里在 {@code changeDamageInfo} 之后把壳里真正的 power 取出来
 * （{@code PowerShell.linkingPower} 是 public），再补跑一次
 * {@code onAttackedToChangeDamage}。只处理壳，普通 power 不动，
 * 所以不会和父模组原本的调用重复。
 */
public final class ProxyMirrorDamageHooks {

    private static final HashMap<String, Boolean> LOGGED = new HashMap<String, Boolean>();

    private ProxyMirrorDamageHooks() {
    }

    @SpirePatch2(clz = PlayerMonster.class, method = "changeDamageInfo",
            paramtypez = {DamageInfo.class, int.class})
    public static class ApplyShellPowerHooks {
        @SpirePostfixPatch
        public static int postfix(PlayerMonster __instance, DamageInfo info, int __result) {
            try {
                if (__instance == null || info == null || __instance.powers == null) {
                    return __result;
                }
                int damage = __result;
                ArrayList<AbstractPower> powers = __instance.powers;
                StringBuilder changed = null;
                for (int i = 0; i < powers.size(); ++i) {
                    AbstractPower real = unwrap(powers.get(i));
                    if (real == null) {
                        continue;
                    }
                    try {
                        int before = damage;
                        damage = real.onAttackedToChangeDamage(info, damage);
                        if (damage != before) {
                            if (changed == null) {
                                changed = new StringBuilder();
                            }
                            if (changed.length() > 0) {
                                changed.append(',');
                            }
                            changed.append(real.ID).append(':').append(damage - before);
                        }
                    } catch (Throwable ignored) {
                        // 单个 mod 的 buff 出错不影响其它 buff
                    }
                }
                if (damage < 0) {
                    damage = 0;
                }
                if (changed != null) {
                    String key = "mirror:" + __instance.playerTag;
                    if (LOGGED.put(key, Boolean.TRUE) == null) {
                        RemoteSupport.log("[PvP-Diag] mirror shell hooks active: playerTag="
                                + __instance.playerTag + " " + changed);
                    }
                }
                return damage;
            } catch (Throwable t) {
                return __result;
            }
        }
    }

    /** 只返回壳里的真身；普通 power 返回 null（父模组已经调用过，不能再调一次）。 */
    private static AbstractPower unwrap(AbstractPower power) {
        if (!(power instanceof PowerShell)) {
            return null;
        }
        return ((PowerShell) power).linkingPower;
    }
}
