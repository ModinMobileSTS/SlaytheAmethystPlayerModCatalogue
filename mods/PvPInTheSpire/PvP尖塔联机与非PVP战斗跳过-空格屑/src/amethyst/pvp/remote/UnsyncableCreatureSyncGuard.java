package amethyst.pvp.remote;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.actions.common.LoseHPAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.powers.AbstractPower;
import java.io.DataOutputStream;
import java.util.HashSet;
import java.util.Set;
import pvp_in_the_spire.character.ControlMoster;
import pvp_in_the_spire.character.PlayerMonster;
import pvp_in_the_spire.patches.ActionNetworkPatches;

/**
 * Keeps creatures the network protocol cannot describe out of the synchronisation stream.
 *
 * <p>{@code ActionNetworkPatches.creatureEncode} only understands two kinds of creatures: the local
 * player (encoded as the own player tag) and {@link PlayerMonster} (encoded as its player tag, which
 * the receiver resolves back to its own player). Every other creature - a vanilla monster from an
 * event fight, the "friend monster" ally, the legacy {@link ControlMoster} - hits the unconditional
 * cast to {@code PlayerMonster} and kills the game with a {@link ClassCastException}, for example
 * {@code Looter cannot be cast to PlayerMonster}.
 *
 * <p>Vanilla creatures are local-only anyway (the mod itself sets {@code stopSendAttack} around
 * friend monster damage), so the correct behaviour is to keep their effects on the sending side
 * instead of throwing. Each guarded packet writer below writes its own packet id as its very first
 * statement, therefore returning from the prefix drops a complete, self contained message: the
 * stream never contains a half written packet and an unpatched peer simply never receives it.
 */
public final class UnsyncableCreatureSyncGuard {

    /** Channels already reported, so a long fight cannot flood the log. */
    private static final Set<String> REPORTED = new HashSet<String>();

    private UnsyncableCreatureSyncGuard() {
    }

    /** True when the receiver can resolve this creature back to one of its own creatures. */
    private static boolean expressible(AbstractCreature creature) {
        if (creature == null || creature.isPlayer) {
            return true;
        }
        if (creature instanceof PlayerMonster) {
            return true;
        }
        // ControlMoster has no player tag of its own, so creatureEncode cannot describe it either.
        // Its health is synchronised by HealthSyncAction, so dropping the packets is safe.
        return false;
    }

    private static boolean block(String channel, AbstractCreature... creatures) {
        String offender = null;
        for (int i = 0; i < creatures.length; ++i) {
            AbstractCreature creature = creatures[i];
            if (creature == null || expressible(creature)) {
                continue;
            }
            offender = creature.getClass().getSimpleName();
            break;
        }
        if (offender == null) {
            return false;
        }
        if (REPORTED.add(channel)) {
            RemoteSupport.log("kept a " + channel + " packet local: " + offender
                    + " has no player tag on the other side");
        }
        return true;
    }

    // ------------------------------------------------------------------ packet writers

    /** Normal attack / damage received by a player (packet 10020). */
    @SpirePatch2(clz = ActionNetworkPatches.class, method = "onAttackSend",
            paramtypez = {DamageInfo.class, AbstractCreature.class})
    public static class AttackSendGuard {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(DamageInfo info, AbstractCreature target) {
            if (block("attack", target, info == null ? null : info.owner)) {
                return SpireReturn.Return();
            }
            return SpireReturn.Continue();
        }
    }

    /** Damage queued through {@code SendDamageAction} (packet 10001). */
    @SpirePatch2(clz = ActionNetworkPatches.class, method = "damageEncode",
            paramtypez = {DataOutputStream.class, DamageAction.class, DamageInfo.class})
    public static class DamageSendGuard {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(DataOutputStream streamHandle, DamageAction action,
                DamageInfo info) {
            if (block("damage", action == null ? null : action.target,
                    info == null ? null : info.owner)) {
                return SpireReturn.Return();
            }
            return SpireReturn.Continue();
        }
    }

    /** Direct block gain such as Entrench / Barricade (packet 10002). */
    @SpirePatch2(clz = ActionNetworkPatches.class, method = "directGainBlockEncode",
            paramtypez = {DataOutputStream.class, int.class, AbstractCreature.class})
    public static class GainBlockGuard {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(DataOutputStream streamHandle, int blockAmount,
                AbstractCreature target) {
            if (block("block gain", target)) {
                return SpireReturn.Return();
            }
            return SpireReturn.Continue();
        }
    }

    /** Every buff / debuff application (packet 10003). */
    @SpirePatch2(clz = ActionNetworkPatches.class, method = "applyPowerEncode",
            paramtypez = {DataOutputStream.class, ApplyPowerAction.class, AbstractPower.class})
    public static class ApplyPowerGuard {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(DataOutputStream streamHandle, ApplyPowerAction action,
                AbstractPower power) {
            if (block("power", power == null ? null : power.owner,
                    action == null ? null : action.target,
                    action == null ? null : action.source)) {
                return SpireReturn.Return();
            }
            return SpireReturn.Continue();
        }
    }

    /** Powers unknown to the mod's own power table, sent by class name (packet 10030). */
    @SpirePatch2(clz = ActionNetworkPatches.class, method = "forceEncodePower",
            paramtypez = {DataOutputStream.class, AbstractPower.class, int.class,
                    AbstractCreature.class, AbstractCreature.class, AbstractGameAction.AttackEffect.class})
    public static class ForcePowerGuard {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(DataOutputStream streamHandle, AbstractPower power,
                int amount, AbstractCreature target, AbstractCreature source,
                AbstractGameAction.AttackEffect effect) {
            if (block("unknown power", power == null ? null : power.owner, target, source)) {
                return SpireReturn.Return();
            }
            return SpireReturn.Continue();
        }
    }

    /** HP loss such as HP loss cards and poison ticks (packet 10004). */
    @SpirePatch2(clz = ActionNetworkPatches.class, method = "loseHpEncode",
            paramtypez = {DataOutputStream.class, LoseHPAction.class})
    public static class LoseHpGuard {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(DataOutputStream streamHandle, LoseHPAction action) {
            if (block("hp loss", action == null ? null : action.target,
                    action == null ? null : action.source)) {
                return SpireReturn.Return();
            }
            return SpireReturn.Continue();
        }
    }

    /** Judgement (packet 10019). */
    @SpirePatch2(clz = ActionNetworkPatches.class, method = "judgementEncode",
            paramtypez = {DataOutputStream.class, AbstractCreature.class, int.class})
    public static class JudgementGuard {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(DataOutputStream streamHandle, AbstractCreature creature,
                int cutoff) {
            if (block("judgement", creature)) {
                return SpireReturn.Return();
            }
            return SpireReturn.Continue();
        }
    }

    /** Instant kill (packet 10027). */
    @SpirePatch2(clz = ActionNetworkPatches.class, method = "instantKillEncode",
            paramtypez = {DataOutputStream.class, AbstractCreature.class})
    public static class InstantKillGuard {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(DataOutputStream streamHandle, AbstractCreature creature) {
            if (block("instant kill", creature)) {
                return SpireReturn.Return();
            }
            return SpireReturn.Continue();
        }
    }

    /** Power removal (packet 10031). */
    @SpirePatch2(clz = ActionNetworkPatches.class, method = "removePowerEncode",
            paramtypez = {DataOutputStream.class, AbstractCreature.class, AbstractCreature.class,
                    String.class})
    public static class RemovePowerGuard {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(DataOutputStream streamHandle, AbstractCreature target,
                AbstractCreature source, String powerToRemove) {
            if (block("power removal", target, source)) {
                return SpireReturn.Return();
            }
            return SpireReturn.Continue();
        }
    }

    /** Power reduction (packet 10032). */
    @SpirePatch2(clz = ActionNetworkPatches.class, method = "reducePowerEncode",
            paramtypez = {DataOutputStream.class, AbstractCreature.class, AbstractCreature.class,
                    int.class, String.class})
    public static class ReducePowerGuard {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(DataOutputStream streamHandle, AbstractCreature target,
                AbstractCreature source, int reduceAmount, String powerName) {
            if (block("power reduction", target, source)) {
                return SpireReturn.Return();
            }
            return SpireReturn.Continue();
        }
    }

    /** Remove all block (packet 10011). */
    @SpirePatch2(clz = ActionNetworkPatches.class, method = "removeAllBlockEncode",
            paramtypez = {DataOutputStream.class, AbstractCreature.class, AbstractCreature.class})
    public static class RemoveBlockGuard {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(DataOutputStream streamHandle, AbstractCreature target,
                AbstractCreature source) {
            if (block("block removal", target, source)) {
                return SpireReturn.Return();
            }
            return SpireReturn.Continue();
        }
    }
}
