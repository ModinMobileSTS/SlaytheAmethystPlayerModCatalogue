package amethyst.pvp.remote;

import com.badlogic.gdx.math.MathUtils;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.powers.AbstractPower;
import java.io.DataInputStream;
import java.util.ArrayList;
import pvp_in_the_spire.patches.ActionNetworkPatches;

/**
 * 让 PvP 中「减伤 / 免伤」类 buff 真正作用到受伤的一方。
 *
 * <p>父模组的伤害流程是这样的：攻击方在自己这边算出最终伤害，把 {@code DamageInfo} 打包发出去，
 * 受伤方收到后调用 {@code target.damage(info)} 直接扣血。问题在于伤害计算：
 * {@code DamageInfo.applyPowers} 里的 {@code atDamageReceive} / {@code atDamageFinalReceive}
 * 是拿<b>目标</b>身上的 power 列表算的，而攻击方手上的目标只是对方玩家的替身
 * {@code PlayerMonster}，替身上只有父模组同步过去的那几个 buff，像「无实体」「减伤 %」「免伤」
 * 这类效果并不在替身上。于是：受伤方自己的 buff 栏里图标明明在，扣血时却完全没参与计算——
 * 远程攻击按原始伤害结算（{@code AbstractPlayer.damage} 只跑 {@code onAttacked}，
 * 不会跑 {@code atDamageReceive}/{@code atDamageFinalReceive}）。
 *
 * <p>修法：把「网络收到的伤害」在受伤方的真实玩家身上补算一次目标侧减免。
 * <ul>
 *   <li>在 {@code ActionNetworkPatches.damageInfoDecode} 处给每个解出来的
 *       {@code DamageInfo} 打标记（所有网络伤害包都从这里产生）；</li>
 *   <li>在 {@code AbstractPlayer.damage} 前缀里，如果这个 {@code DamageInfo} 带标记，
 *       就按原版 {@code DamageInfo.applyPowers} 的顺序对<b>受伤玩家自己的</b> buff 依次调用
 *       {@code atDamageReceive} 与 {@code atDamageFinalReceive}，把结果写回 {@code info.output}，
 *       再交给原方法去扣格挡和血量。</li>
 * </ul>
 * 标记按对象身份精确匹配、且只消费一次（3 秒后自动过期），保证：
 * 同一个 {@code DamageInfo} 不会重复减免；本地单人流程（没有标记）完全不受影响；
 * 每个 buff 调用单独 try/catch，某个模组 buff 抛异常不会打断战斗结算。
 *
 * <p>另外，攻击方屏幕上对方的血条在这一瞬间可能还是未减免前的数值，会在
 * {@link BattleHealthSyncFix} 的 2.5 秒血量快照里被纠正回真实血量。
 */
public final class DefenderDamageReductionFix {

    /** 解包到落地之间的最大间隔，超过就认为这个标记不再对应一次网络伤害。 */
    private static final long MARK_TTL_MS = 3000L;

    private static final ArrayList<DamageInfo> PENDING = new ArrayList<DamageInfo>();
    private static final ArrayList<Long> PENDING_AT = new ArrayList<Long>();

    private static int loggedCount = 0;

    private DefenderDamageReductionFix() {
    }

    /** 所有网络传入的伤害包都会经过 damageInfoDecode，在这里打上「来自网络」的标记。 */
    @SpirePatch2(clz = ActionNetworkPatches.class, method = "damageInfoDecode",
            paramtypez = {DataInputStream.class})
    public static class MarkNetworkDamage {
        @SpirePostfixPatch
        public static void postfix(DamageInfo __result) {
            if (__result == null) {
                return;
            }
            synchronized (PENDING) {
                expireLocked();
                PENDING.add(__result);
                PENDING_AT.add(Long.valueOf(System.currentTimeMillis()));
                while (PENDING.size() > 32) {
                    PENDING.remove(0);
                    PENDING_AT.remove(0);
                }
            }
        }
    }

    /** 受伤方落地时，用自己的 buff 补算一次目标侧减免。 */
    @SpirePatch2(clz = AbstractPlayer.class, method = "damage", paramtypez = {DamageInfo.class})
    public static class ApplyDefenderPowerHooks {
        @SpirePrefixPatch
        public static void prefix(AbstractPlayer __instance, DamageInfo info) {
            try {
                if (info == null || __instance == null) {
                    return;
                }
                // 只有真实伤害类型走目标侧减免；HP_LOSS 按原版规则本来就不吃减伤
                if (info.type != DamageInfo.DamageType.NORMAL
                        && info.type != DamageInfo.DamageType.THORNS) {
                    consume(info);
                    return;
                }
                if (!consume(info)) {
                    return;
                }
                if (info.output <= 0) {
                    return;
                }
                float damage = info.output;
                for (AbstractPower power : __instance.powers) {
                    try {
                        damage = power.atDamageReceive(damage, info.type);
                    } catch (Throwable ignored) {
                        // 单个模组 buff 出错不影响其它 buff
                    }
                }
                for (AbstractPower power : __instance.powers) {
                    try {
                        damage = power.atDamageFinalReceive(damage, info.type);
                    } catch (Throwable ignored) {
                        // 同上
                    }
                }
                if (damage < 0.0f) {
                    damage = 0.0f;
                }
                int finalDamage = MathUtils.floor(damage);
                if (finalDamage == info.output) {
                    return;
                }
                if (loggedCount < 20) {
                    ++loggedCount;
                    RemoteSupport.log("incoming PvP damage " + info.output + " -> " + finalDamage
                            + " after the defender's own damage-reduction buffs");
                }
                info.output = finalDamage;
                info.isModified = true;
            } catch (Throwable t) {
                // 兜底：出任何问题都让原版流程继续跑
            }
        }
    }

    /** 标记是否是「这次网络伤害」，并保证同一个 DamageInfo 只被处理一次。 */
    private static boolean consume(DamageInfo info) {
        synchronized (PENDING) {
            expireLocked();
            for (int i = 0; i < PENDING.size(); ++i) {
                if (PENDING.get(i) == info) {
                    PENDING.remove(i);
                    PENDING_AT.remove(i);
                    return true;
                }
            }
        }
        return false;
    }

    private static void expireLocked() {
        long now = System.currentTimeMillis();
        for (int i = PENDING.size() - 1; i >= 0; --i) {
            if (now - PENDING_AT.get(i).longValue() > MARK_TTL_MS) {
                PENDING.remove(i);
                PENDING_AT.remove(i);
            }
        }
    }
}
