package amethyst.pvp.remote;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import pvp_in_the_spire.GlobalManager;
import pvp_in_the_spire.patches.connection.MeunScreenFadeout;
import pvp_in_the_spire.ui.Button.WithUpdate.BaseUpdateButton;
import pvp_in_the_spire.ui.ConfigPageModules.MultiplayerConfigPage;
import pvp_in_the_spire.ui.Lobby.IpLobbyConfig;

/**
 * Gives the direct-IP room page a working back button.
 *
 * <p>{@code IpLobbyConfig} is never given a {@code ClosePageEvent}, so the parent handler ignores
 * the back button; and even with a callback it would run {@code LobbyManager.leaveRoom()}, which
 * dereferences a Steam lobby that does not exist in the IP flow. Here the back button closes the
 * room socket, resets the lobby state and returns to the main menu instead.
 */
public class IpRoomExitPatch {

    @SpirePatch2(clz = MultiplayerConfigPage.class, method = "clickEvent",
            paramtypez = {BaseUpdateButton.class})
    public static class LeaveRoomPatch {

        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(MultiplayerConfigPage __instance, BaseUpdateButton button) {
            if (!(__instance instanceof IpLobbyConfig) || button == null
                    || button != __instance.backButton) {
                return SpireReturn.Continue();
            }
            if (RemoteSupport.isSteamMultiplayerUsable()) {
                // Real Steam lobbies keep the parent behaviour.
                return SpireReturn.Continue();
            }
            try {
                leaveRoom();
            } catch (Throwable t) {
                RemoteSupport.log("leaving the direct-IP room failed: " + t);
                t.printStackTrace();
            }
            // Never reach the parent handler: it calls LobbyManager.leaveRoom() -> NPE here.
            return SpireReturn.Return();
        }
    }

    private static void leaveRoom() {
        RemoteSupport.clearHostAddress();
        RemoteSupport.releaseRoomServer();
        if (GlobalManager.playerManager != null) {
            GlobalManager.playerManager.selfLeave();
        }
        MeunScreenFadeout.localConnectPage = null;
        MeunScreenFadeout.beginInputIp = false;
        MeunScreenFadeout.connectOk = false;
        MeunScreenFadeout.allowForExit = true;
        CardCrawlGame.startOver = true;
        CardCrawlGame.fadeToBlack(0.5f);
        RemoteSupport.log("left the direct-IP room, returning to the main menu");
    }
}
