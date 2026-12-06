package amethyst.pvp.remote;

import com.evacipated.cardcrawl.modthespire.lib.SpireInstrumentPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import java.net.Socket;
import javassist.CannotCompileException;
import javassist.expr.ExprEditor;
import javassist.expr.MethodCall;
import pvp_in_the_spire.AutomaticSocketServer;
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

    /**
     * Small packets have to leave immediately. Without {@code TCP_NODELAY} Nagle's algorithm holds
     * every small segment back until the previous one was acknowledged, so each lockstep exchange
     * pays an extra delayed ACK (tens to hundreds of milliseconds on mobile networks) and the
     * latency shown by the mod keeps growing during the match.
     */
    @SpirePatch2(clz = AutomaticSocketServer.class, method = SpirePatch.CONSTRUCTOR,
            paramtypez = {Socket.class})
    public static class JoinedSocketTuning {

        @SpirePostfixPatch
        public static void postfix(AutomaticSocketServer __instance) {
            RemoteSupport.tuneSocket(__instance == null ? null : __instance.socket);
        }
    }

    /** Same tuning for the socket the host accepts from its own listening socket. */
    @SpirePatch2(clz = AutomaticSocketServer.class, method = SpirePatch.CONSTRUCTOR,
            paramtypez = {int.class})
    public static class HostSocketTuning {

        @SpirePostfixPatch
        public static void postfix(AutomaticSocketServer __instance) {
            RemoteSupport.tuneSocket(__instance == null ? null : __instance.socket);
        }
    }
}
