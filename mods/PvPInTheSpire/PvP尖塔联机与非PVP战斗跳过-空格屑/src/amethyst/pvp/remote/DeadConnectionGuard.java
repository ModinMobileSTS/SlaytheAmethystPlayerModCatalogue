package amethyst.pvp.remote;

import com.evacipated.cardcrawl.modthespire.lib.SpireInstrumentPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import javassist.CannotCompileException;
import javassist.expr.ExprEditor;
import javassist.expr.MethodCall;
import pvp_in_the_spire.network.ClientHandle;

/**
 * Stops the packet storm that starts when the opponent disconnects.
 *
 * <p>{@code ClientHandle.sendByte} writes into a closed socket, catches the {@code IOException} and
 * calls {@code printStackTrace()}. That method is called from several background paths - for example
 * the latency indicator pings the opponent every 2.5 s ({@code DelayBox.render -> sendNewTest ->
 * ClientHandle.sendByte}) - so after the peer is gone every ping writes a full stack trace, which
 * floods the log, stalls the render thread and hides the real error.
 *
 * <p>Two guards:
 * <ol>
 *   <li>sends on a closed / disconnected socket are skipped and the handle is marked as ended, so
 *       the receive loop stops as well;</li>
 *   <li>the {@code printStackTrace()} call inside {@code sendByte} is replaced by a rate limited
 *       counter. The match is done by method name and signature only - {@code printStackTrace} is
 *       declared on {@code Throwable}, so matching the call's owner class (as an earlier attempt
 *       did) never matches an {@code IOException} catch block.</li>
 * </ol>
 */
public final class DeadConnectionGuard {

    private static int sendFailures = 0;
    private static long lastLogMs = 0L;

    private DeadConnectionGuard() {
    }

    /** Called instead of {@code printStackTrace()} for every failed send. */
    public static void onSendFailure(ClientHandle clientHandle) {
        try {
            ++sendFailures;
            if (clientHandle != null) {
                clientHandle.endFlag = true;
            }
            long now = System.currentTimeMillis();
            if (now - lastLogMs > 10000L) {
                lastLogMs = now;
                RemoteSupport.log("the remote peer connection dropped (" + sendFailures
                        + " failed sends so far), further sends on it are skipped");
            }
        } catch (Throwable ignored) {
            // never break the send path because of the logging
        }
    }

    @SpirePatch2(clz = ClientHandle.class, method = "sendByte", paramtypez = {byte[].class})
    public static class QuietStackTrace {
        @SpireInstrumentPatch
        public static ExprEditor instrument() {
            return new ExprEditor() {
                @Override
                public void edit(MethodCall call) throws CannotCompileException {
                    if (!"printStackTrace".equals(call.getMethodName())
                            || !"()V".equals(call.getSignature())) {
                        return;
                    }
                    call.replace("{ amethyst.pvp.remote.DeadConnectionGuard.onSendFailure(this); }");
                }
            };
        }
    }

    @SpirePatch2(clz = ClientHandle.class, method = "sendByte", paramtypez = {byte[].class})
    public static class SkipDeadSocket {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(ClientHandle __instance) {
            try {
                if (__instance == null) {
                    return SpireReturn.Return();
                }
                if (__instance.socket == null || __instance.streamHandle == null
                        || __instance.socket.isClosed() || !__instance.socket.isConnected()) {
                    __instance.endFlag = true;
                    return SpireReturn.Return();
                }
            } catch (Throwable ignored) {
                // fall through to the original send
            }
            return SpireReturn.Continue();
        }
    }
}
