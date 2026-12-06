package amethyst.pvp.remote;

import com.evacipated.cardcrawl.modthespire.lib.SpireInstrumentPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.AbstractPower;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.ArrayList;
import javassist.CannotCompileException;
import javassist.expr.ExprEditor;
import javassist.expr.MethodCall;
import pvp_in_the_spire.actions.FightProtocol;
import pvp_in_the_spire.character.ControlMoster;
import pvp_in_the_spire.patches.ActionNetworkPatches;

/**
 * Removes the "clear all my debuffs" crash of the team battle mode and keeps the packet dispatcher
 * from killing the game through the leftover single-monster handlers.
 *
 * <p>Clearing debuffs is sent as packet 10021 ({@code REMOVE_DEBUFF}) and the dispatcher handles it
 * with {@code ControlMoster.instance.removeAllDebuff()}. {@code ControlMoster.instance} only exists
 * in the old single-monster mode, so in a normal (team) PvP battle the handler dereferences
 * {@code null} and kills the game as soon as one side plays a debuff-clearing card - for example a
 * card of the "星尘降临" (ExampleMod) card pool. The same pattern exists for the evoke / slot /
 * make-it-die packets (10007, 10010, 10018), which a Defect style character sends all the time.
 *
 * <p>Two independent guards:
 * <ol>
 *   <li>the sender no longer emits 10021 in team mode: every debuff of the local player is sent
 *       with the already existing, tag based {@code REMOVE_POWER} packet (10031), which the parent
 *       mod handles correctly on both sides, so the mirror monster really loses those debuffs;</li>
 *   <li>the four unguarded {@code ControlMoster.instance} calls inside the dispatcher are routed
 *       through {@link GuardedControlCalls}, which skips them when the legacy monster does not
 *       exist instead of dereferencing {@code null}.</li>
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

    /**
     * Null safe versions of the four handlers that assume the legacy single-monster mode.
     *
     * <p>Never wrap the dispatcher itself: calling {@code readData} from a patch of {@code readData}
     * re-enters the patched method and recurses until the stack overflows, which silently stops all
     * packet processing.
     */
    @SpirePatch2(clz = FightProtocol.class, method = "readData",
            paramtypez = {DataInputStream.class})
    public static class ControlMosterNullGuard {
        @SpireInstrumentPatch
        public static ExprEditor instrument() {
            return new ExprEditor() {
                @Override
                public void edit(MethodCall call) throws CannotCompileException {
                    if (!"pvp_in_the_spire.character.ControlMoster".equals(call.getClassName())) {
                        return;
                    }
                    String name = call.getMethodName();
                    String signature = call.getSignature();
                    if ("evokeOrb".equals(name) && "()V".equals(signature)) {
                        call.replace("{ amethyst.pvp.remote.GuardedControlCalls.evokeOrb($0); }");
                    } else if ("makeItDie".equals(name) && "()V".equals(signature)) {
                        call.replace("{ amethyst.pvp.remote.GuardedControlCalls.makeItDie($0); }");
                    } else if ("removeAllDebuff".equals(name) && "()V".equals(signature)) {
                        call.replace("{ amethyst.pvp.remote.GuardedControlCalls.removeAllDebuff($0); }");
                    } else if ("decreaseMaxOrbSlots".equals(name) && "(I)V".equals(signature)) {
                        call.replace("{ amethyst.pvp.remote.GuardedControlCalls"
                                + ".decreaseMaxOrbSlots($0, $1); }");
                    }
                }
            };
        }
    }
}
