package amethyst.pvp.remote;

import com.evacipated.cardcrawl.modthespire.lib.SpireInstrumentPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import javassist.CannotCompileException;
import javassist.expr.ExprEditor;
import javassist.expr.MethodCall;
import pvp_in_the_spire.GlobalManager;
import pvp_in_the_spire.screens.Buttons.ConnectButton;

/**
 * Two bytecode level fixes that are required for cross-network (internet) play:
 *
 * <ul>
 *   <li>the client only waited 30 ms for the TCP handshake, which is shorter than a normal
 *       internet round trip;</li>
 *   <li>the emulated Steam runtime reports a running Steam client with one fixed offline Steam
 *       ID, so every device would compute the same player tag and the peers could not be told
 *       apart. The random per-instance tag branch is used instead.</li>
 * </ul>
 */
public class NetworkTuningPatches {

    @SpirePatch2(clz = ConnectButton.class, method = "clickEvent", paramtypez = {})
    public static class ConnectTimeoutPatch {

        @SpireInstrumentPatch
        public static ExprEditor Instrument() {
            return new ExprEditor() {
                @Override
                public void edit(MethodCall call) throws CannotCompileException {
                    if ("java.net.Socket".equals(call.getClassName()) && "connect".equals(call.getMethodName())) {
                        call.replace("{ amethyst.pvp.remote.RemoteSupport.connectWithLongerTimeout($0, $1); }");
                    }
                }
            };
        }
    }

    @SpirePatch2(clz = GlobalManager.class, method = "initGameGlobal", paramtypez = {})
    public static class SteamIdentityPatch {

        @SpireInstrumentPatch
        public static ExprEditor Instrument() {
            return new ExprEditor() {
                @Override
                public void edit(MethodCall call) throws CannotCompileException {
                    if ("com.codedisaster.steamworks.SteamAPI".equals(call.getClassName())
                            && "isSteamRunning".equals(call.getMethodName())) {
                        call.replace("{ $_ = amethyst.pvp.remote.RemoteSupport.isSteamMultiplayerUsable(); }");
                    }
                }
            };
        }
    }
}
