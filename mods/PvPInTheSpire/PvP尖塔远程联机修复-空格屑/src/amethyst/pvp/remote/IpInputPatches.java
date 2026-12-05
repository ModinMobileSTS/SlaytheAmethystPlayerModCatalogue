package amethyst.pvp.remote;

import com.badlogic.gdx.Gdx;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.input.InputHelper;
import pvp_in_the_spire.patches.connection.IpInputProcessor;
import pvp_in_the_spire.ui.LocalConnectPage;

/**
 * Makes the mod's "input your friend's IP" field usable on Android.
 *
 * <p>The field only listens to {@code keyTyped} events, which never happen on a touch device. The
 * Amethyst launcher can show its own text keyboard and returns the result as a
 * {@code \ue000<base64>\ue001} typed-character envelope, which is decoded here.
 */
public class IpInputPatches {

    private static final char MARK_START = '\ue000';
    private static final char MARK_END = '\ue001';
    private static final int MAX_PAYLOAD = 512;

    /** Area of the text box that is not covered by the "as server"/"connect" buttons. */
    private static final float TAP_MIN_X = 0.25f;
    private static final float TAP_MAX_X = 0.75f;
    private static final float TAP_MIN_Y = 0.50f;
    private static final float TAP_MAX_Y = 0.66f;

    private static String currentText(LocalConnectPage page) {
        if (page == null || page.ipInputProcessor == null || page.ipInputProcessor.inputResult == null) {
            return "";
        }
        return page.ipInputProcessor.inputResult.toString();
    }

    @SpirePatch2(clz = IpInputProcessor.class, method = "keyTyped", paramtypez = {char.class})
    public static class AndroidKeyboardTextPatch {

        private static final StringBuilder PAYLOAD = new StringBuilder();
        private static boolean reading = false;
        private static boolean discard = false;

        @SpirePrefixPatch
        public static SpireReturn<Boolean> prefix(IpInputProcessor __instance, char character) {
            if (!reading) {
                if (character != MARK_START) {
                    return SpireReturn.Continue();
                }
                PAYLOAD.setLength(0);
                reading = true;
                discard = false;
                return SpireReturn.Return(Boolean.TRUE);
            }
            if (character == MARK_END) {
                if (!discard) {
                    applyResult(__instance, PAYLOAD.toString());
                }
                PAYLOAD.setLength(0);
                reading = false;
                discard = false;
                return SpireReturn.Return(Boolean.TRUE);
            }
            if (!discard && isPayloadChar(character) && PAYLOAD.length() < MAX_PAYLOAD) {
                PAYLOAD.append(character);
            } else {
                PAYLOAD.setLength(0);
                discard = true;
            }
            return SpireReturn.Return(Boolean.TRUE);
        }

        private static void applyResult(IpInputProcessor processor, String payload) {
            String decoded = RemoteSupport.decodeKeyboardPayload(payload);
            if (decoded == null || processor == null || processor.inputResult == null) {
                return;
            }
            processor.inputResult.setLength(0);
            processor.inputResult.append(RemoteSupport.sanitizeAddress(decoded));
        }

        private static boolean isPayloadChar(char c) {
            return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')
                    || c == '+' || c == '/' || c == '=';
        }
    }

    @SpirePatch2(clz = LocalConnectPage.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {})
    public static class PageCreatedPatch {

        @SpirePostfixPatch
        public static void postfix(LocalConnectPage __instance) {
            try {
                if (__instance == null || __instance.ipInputProcessor == null) {
                    return;
                }
                String lastAddress = RemoteSupport.loadLastAddress();
                if (!lastAddress.isEmpty() && __instance.ipInputProcessor.inputResult.length() == 0) {
                    __instance.ipInputProcessor.inputResult.append(lastAddress);
                }
                // InputHelper.initialize() may have swapped the processor; the field needs its own.
                Gdx.input.setInputProcessor(__instance.ipInputProcessor);
                if (RemoteSupport.isAndroidKeyboardAvailable()) {
                    RemoteSupport.requestAddressKeyboard(currentText(__instance));
                }
            } catch (Throwable t) {
                RemoteSupport.log("preparing the IP input field failed: " + t);
            }
        }
    }

    @SpirePatch2(clz = LocalConnectPage.class, method = "update", paramtypez = {})
    public static class TapToEditAddressPatch {

        @SpirePostfixPatch
        public static void postfix(LocalConnectPage __instance) {
            try {
                if (__instance == null || __instance.configPage != null || __instance.ipInputProcessor == null) {
                    return;
                }
                if (!InputHelper.justClickedLeft) {
                    return;
                }
                int x = InputHelper.mX;
                int y = InputHelper.mY;
                if (x < (int) (TAP_MIN_X * Settings.WIDTH) || x > (int) (TAP_MAX_X * Settings.WIDTH)) {
                    return;
                }
                if (y < (int) (TAP_MIN_Y * Settings.HEIGHT) || y > (int) (TAP_MAX_Y * Settings.HEIGHT)) {
                    return;
                }
                InputHelper.justClickedLeft = false;
                Gdx.input.setInputProcessor(__instance.ipInputProcessor);
                RemoteSupport.requestAddressKeyboard(currentText(__instance));
            } catch (Throwable t) {
                RemoteSupport.log("opening the address keyboard failed: " + t);
            }
        }
    }

    @SpirePatch2(clz = LocalConnectPage.class, method = "connectOk", paramtypez = {boolean.class})
    public static class RememberAddressPatch {

        @SpirePostfixPatch
        public static void postfix(LocalConnectPage __instance, boolean isOwner) {
            if (__instance == null) {
                return;
            }
            if (isOwner) {
                return;
            }
            // Joining a room: this device is not hosting, so no address banner must be shown.
            RemoteSupport.clearHostAddress();
            RemoteSupport.saveLastAddress(currentText(__instance));
        }
    }
}
