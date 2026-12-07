package amethyst.pvp.remote;

import com.badlogic.gdx.math.MathUtils;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.AbstractPower;
import java.io.DataInputStream;
import java.util.ArrayList;
import pvp_in_the_spire.GlobalManager;
import pvp_in_the_spire.character.PlayerMonster;
import pvp_in_the_spire.patches.ActionNetworkPatches;

/**
 * 让 PvP 中「减伤 / 免伤」类 buff 真正作用到受伤的一方，并让双方血条尽快对齐。
 *
 * <p>父模组的伤害流程：攻击方在自己这边算出最终伤害，把 {@code DamageInfo} 打包发出去，
 * 受伤方收到后直接扣血。而 {@code atDamageReceive} / {@code atDamageFinalReceive} 这两个
 * 目标侧减免钩子只在 {@code DamageInfo.applyPowers} 里跑，那时攻击方手上的目标只是对方的替身
 * {@code PlayerMonster}（只有父模组同步过去的那几个 buff）；真正落地扣血的
 * {@code AbstractPlayer.damage} 只跑 {@code onAttacked} 系钩子，不会跑这两个减免钩子。
 * 于是「无实体 / 减伤% / 免伤」这类图标在、数值不生效；同时攻击方屏幕上对方的血条
 * 又按替身上的数值在掉，两边数字就分叉了。
 *
 * <p>本类做三件事：
 * <ol>
 *   <li>{@code ActionNetworkPatches.damageInfoDecode} 后置：给每个从网络解出来的
 *       {@code DamageInfo} 打「来自网络」的身份标记；</li>
 *   <li>{@code AbstractPlayer.damage} / {@code PlayerMonster.damage} 前缀：命中标记时，
 *       按原版顺序对<b>受伤玩家自己</b>的 buff 依次调用 {@code atDamageReceive} 与
 *       {@code atDamageFinalReceive}，把结果写回 {@code info.output}；</li>
 *   <li>伤害落地后用 {@link BattleHealthSyncFix#pushSnapshotNow(long)} 立刻补发一次血量快照，
 *       把对方屏幕上我的血条纠正回权威值，不必等到下一次 2.5 秒定时快照。</li>
 * </ol>
 *
 * 标记按对象身份匹配、只消费一次、3 秒过期；非网络伤害完全不处理，
 * 所以单人流程不受影响。每个 buff 调用单独 try/catch。
 */
public final class DefenderDamageReductionFix {

    /** 解包到落地之间的最大间隔，超过就认为这个标记不再对应一次网络伤害。 */
    private static final long MARK_TTL_MS = 3000L;

    private static final ArrayList<DamageInfo> PENDING = new ArrayList<DamageInfo>();
    private static final ArrayList<Long> PENDING_AT = new ArrayList<Long>();

    /** 刚处理过的那条网络伤害，用于在 damage() 之后立刻补发血量快照。 */
    private static DamageInfo justApplied = null;

    private static int diagLines = 0;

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

    /** 受伤方真实玩家落地时，用自己的 buff 补算一次目标侧减免。 */
    @SpirePatch2(clz = AbstractPlayer.class, method = "damage", paramtypez = {DamageInfo.class})
    public static class ApplyDefenderPowerHooks {
        @SpirePrefixPatch
        public static void prefix(AbstractPlayer __instance, DamageInfo info) {
            try {
                if (info == null || __instance == null) {
                    return;
                }
                if (!acceptType(info)) {
                    return;
                }
                if (!consume(info)) {
                    return;
                }
                justApplied = info;
                applyReceiveHooks(__instance, info, "player");
            } catch (Throwable t) {
                // 兜底：出任何问题都让原版流程继续跑
            }
        }

        @SpirePostfixPatch
        public static void postfix(AbstractPlayer __instance, DamageInfo info) {
            try {
                if (info == null || info != justApplied) {
                    return;
                }
                justApplied = null;
                diag("player landed: hp=" + (__instance == null ? -1 : __instance.currentHealth)
                        + " block=" + (__instance == null ? -1 : __instance.currentBlock));
                BattleHealthSyncFix.pushSnapshotNow(200L);
            } catch (Throwable ignored) {
                // 快照失败不影响结算
            }
        }
    }

    /** 网络伤害落在玩家替身身上时的兜底：只有「我自己」的替身才用我的真实 buff 补算。 */
    @SpirePatch2(clz = PlayerMonster.class, method = "damage", paramtypez = {DamageInfo.class})
    public static class ApplyDefenderPowerHooksOnProxy {
        @SpirePrefixPatch
        public static void prefix(PlayerMonster __instance, DamageInfo info) {
            try {
                if (info == null || __instance == null) {
                    return;
                }
                if (!acceptType(info)) {
                    return;
                }
                if (!consume(info)) {
                    return;
                }
                justApplied = info;
                boolean mine = __instance.playerTag == GlobalManager.myPlayerTag;
                diag("proxy landed: tag=" + __instance.playerTag + " myTag="
                        + GlobalManager.myPlayerTag + " mine=" + mine
                        + " powers=" + __instance.powers.size() + " output=" + info.output);
                if (!mine) {
                    // 别人替身上的数值只用于显示，真实血量由对方自己的客户端结算
                    return;
                }
                applyReceiveHooks(__instance, info, "own proxy");
            } catch (Throwable t) {
                // 兜底
            }
        }

        @SpirePostfixPatch
        public static void postfix(PlayerMonster __instance, DamageInfo info) {
            try {
                if (info == null || info != justApplied) {
                    return;
                }
                justApplied = null;
                BattleHealthSyncFix.pushSnapshotNow(200L);
            } catch (Throwable ignored) {
                // 快照失败不影响结算
            }
        }
    }

    private static boolean acceptType(DamageInfo info) {
        // 只有真实伤害类型走目标侧减免；HP_LOSS 按原版规则本来就不吃减伤
        if (info.type == DamageInfo.DamageType.NORMAL
                || info.type == DamageInfo.DamageType.THORNS) {
            return true;
        }
        consume(info);
        return false;
    }

    /** 按原版 {@code DamageInfo.applyPowers} 的顺序，对受伤者自己的 power 补算减免。 */
    private static void applyReceiveHooks(AbstractCreature target, DamageInfo info, String path) {
        if (info.output <= 0) {
            return;
        }
        // 尽量用真实玩家身上的 buff：替身上的只是同步过来的镜像，可能不全
        ArrayList<AbstractPower> powers = null;
        if (target instanceof PlayerMonster) {
            AbstractPlayer self = AbstractDungeon.player;
            if (self != null && self.powers != null) {
                powers = self.powers;
            }
        }
        if (powers == null) {
            powers = target.powers;
        }
        if (powers == null) {
            return;
        }
        float damage = info.output;
        int count = 0;
        for (AbstractPower power : powers) {
            try {
                damage = power.atDamageReceive(damage, info.type);
                ++count;
            } catch (Throwable ignored) {
                // 单个模组 buff 出错不影响其它 buff
            }
        }
        for (AbstractPower power : powers) {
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
        diag("reduced on " + path + ": " + info.output + " -> " + finalDamage
                + " (buffs=" + count + ", type=" + info.type + ")");
        info.output = finalDamage;
        info.isModified = true;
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

    /** 诊断日志：一局最多几十行，方便实机确认伤害走的是哪条路径。 */
    private static void diag(String message) {
        if (diagLines >= 80) {
            return;
        }
        ++diagLines;
        if (diagLines == 80) {
            RemoteSupport.log("[PvP-Diag] further damage diagnostics suppressed for this session");
        }
        RemoteSupport.log("[PvP-Diag] " + message);
    }
}
