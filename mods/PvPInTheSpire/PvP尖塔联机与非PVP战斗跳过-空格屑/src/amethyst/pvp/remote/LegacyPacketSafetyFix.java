package amethyst.pvp.remote;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.AbstractPower;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.ArrayList;
import pvp_in_the_spire.SocketServer;
import pvp_in_the_spire.actions.FightProtocol;
import pvp_in_the_spire.character.ControlMoster;
import pvp_in_the_spire.patches.ActionNetworkPatches;

/**
 * Removes the "clear all my debuffs" crash of the team battle mode and hardens the packet
 * dispatcher against the remaining single-monster-only handlers.
 *
 * <p>Clearing debuffs is sent as packet 10021 ({@code REMOVE_DEBUFF}) and the dispatcher handles it
 * with {@code ControlMoster.instance.removeAllDebuff()}. {@code ControlMoster.instance} only exists
 * in the old single-monster mode, so in a normal (team) PvP battle the handler dereferences
 * {@code null} and kills the game as soon as one side plays a debuff-clearing card - for example a
 * card of the "星尘降临" (ExampleMod) card pool. The same pattern exists for the evoke / slot /
 * make-it-die packets (10007, 10010, 10018).
 *
 * <p>Two independent guards:
 * <ol>
 *   <li>the sender no longer emits 10021 in team mode: every debuff of the local player is sent
 *       with the already existing, tag based {@code REMOVE_POWER} packet (10031), which the parent
 *       mod handles correctly on both sides, so the mirror monster really loses those debuffs;</li>
 *   <li>the dispatcher entries are wrapped so an unexpected {@code RuntimeException} inside a
 *       packet handler is logged instead of terminating the game.</li>
 * </ol>
 */
public final class LegacyPacketSafetyFix {

    private LegacyPacketSafetyFix() {
    }

    /** Debuff clear: send one tagged REMOVE_POWER packet per debuff instead of the legacy 10021. */
    @SpirePatch2(clz = ActionNetworkPatches.class, method = "sendRemoveDebuff",
            paramtypez = {DataOutputStream.class})
    public static class RemoveDebuffSendPatch {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(DataOutputStream streamHandle) {
            if (ControlMoster.instance != null) {
                return SpireReturn.Continue();
            }
            try {
                AbstractPlayer player = AbstractDungeon.player;
                if (player == null) {
                    return SpireReturn.Return();
                }
                int sent = 0;
                for (AbstractPower power : new ArrayList<AbstractPower>(player.powers)) {
                    if (power == null || power.type != AbstractPower.PowerType.DEBUFF) {
                        continue;
                    }
                    ActionNetworkPatches.removePowerEncode(streamHandle, player, player, power.ID);
                    ++sent;
                }
                RemoteSupport.log("cleared " + sent + " debuffs through the tagged power packets");
            } catch (Throwable t) {
                RemoteSupport.log("clearing the debuffs failed: " + t);
            }
            return SpireReturn.Return();
        }
    }

    /** Packet handlers must never be able to kill the game. */
    @SpirePatch2(clz = FightProtocol.class, method = "triggerMessage",
            paramtypez = {DataInputStream.class})
    public static class SafeTriggerMessage {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(FightProtocol __instance, DataInputStream stream) {
            try {
                __instance.readData(stream);
            } catch (Throwable t) {
                RemoteSupport.log("ignored a packet that could not be handled: " + t);
            }
            return SpireReturn.Return();
        }
    }

    /** Same guard for the socket based read entry point. */
    @SpirePatch2(clz = FightProtocol.class, method = "readData", paramtypez = {SocketServer.class})
    public static class SafeReadData {
        @SpirePrefixPatch
        public static SpireReturn<Boolean> prefix(FightProtocol __instance, SocketServer server) {
            try {
                return SpireReturn.Return(Boolean.valueOf(__instance.readData(server)));
            } catch (Throwable t) {
                RemoteSupport.log("ignored a packet that could not be handled: " + t);
                return SpireReturn.Return(Boolean.FALSE);
            }
        }
    }
}
