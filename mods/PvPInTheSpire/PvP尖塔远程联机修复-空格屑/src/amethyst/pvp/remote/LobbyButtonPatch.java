package amethyst.pvp.remote;

import basemod.ReflectionHacks;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.screens.mainMenu.MainMenuScreen;
import com.megacrit.cardcrawl.screens.mainMenu.MenuButton;
import pvp_in_the_spire.GlobalManager;
import pvp_in_the_spire.patches.MainMenuPatch;
import pvp_in_the_spire.patches.PanelScreenPatch;
import pvp_in_the_spire.patches.connection.MeunScreenFadeout;
import pvp_in_the_spire.ui.LocalConnectPage;
import pvp_in_the_spire.ui.Lobby.LobbyScreen;

/**
 * Replaces the dead Steam lobby entry ("联机大厅") with the mod's own TCP/IP room flow whenever the
 * runtime has no real Steam lobby / P2P support.
 */
public class LobbyButtonPatch {

    /** Same glyph count as the original label, so the pre-computed hitbox still fits. */
    private static final String DIRECT_IP_LABEL = "远程联机";

    @SpirePatch2(clz = MainMenuPatch.ButtonClickPatch.class, method = "fix", paramtypez = {MenuButton.class})
    public static class RouteLobbyButtonToDirectIp {

        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(Object[] __args) {
            // The parent handler is a static method whose parameter is itself called __instance,
            // so it can only be addressed through the generic argument array.
            MenuButton button = null;
            if (__args != null && __args.length > 0 && __args[0] instanceof MenuButton) {
                button = (MenuButton) __args[0];
            }
            if (button == null || button.result != MainMenuPatch.Enums.GAME_LOBBY) {
                return SpireReturn.Continue();
            }
            if (RemoteSupport.isSteamMultiplayerUsable()) {
                // A real Steam client is available: keep the original lobby behaviour untouched.
                return SpireReturn.Continue();
            }
            try {
                openDirectIpRoom();
            } catch (Throwable t) {
                RemoteSupport.log("opening the direct-IP room page failed: " + t);
                t.printStackTrace();
            }
            // Skip the Steam lobby creation entirely (matchmaking there can only fail).
            return SpireReturn.Return();
        }
    }

    private static void openDirectIpRoom() {
        // A room left earlier only dropped its reference, so its listening socket is still bound.
        RemoteSupport.releaseRoomServer();
        RemoteSupport.clearHostAddress();
        PanelScreenPatch.lobbyFlag = false;
        LobbyScreen.instance = null;

        // Creates the player manager / resets per-game state and also resets MeunScreenFadeout,
        // so the page state must be assigned afterwards.
        GlobalManager.initGlobal();

        MainMenuScreen menu = CardCrawlGame.mainMenuScreen;
        if (menu != null) {
            // NONE keeps the main menu buttons inert and stops the save-slot / settings hotspots from
            // reacting to taps that are meant for the connect page.
            menu.screen = MainMenuScreen.CurScreen.NONE;
            menu.hideMenuButtons();
        }

        MeunScreenFadeout.connectOk = false;
        MeunScreenFadeout.allowForExit = false;
        MeunScreenFadeout.localConnectPage = new LocalConnectPage();
        MeunScreenFadeout.beginInputIp = true;
        RemoteSupport.log("Steam lobby unavailable, opened the direct-IP room page instead");
    }

    @SpirePatch2(clz = LobbyScreen.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {})
    public static class LobbyScreenFallback {

        /**
         * Safety net: if the redirect above could not be applied (for example because the parent's
         * patch method was already instrumented), the Steam lobby screen is torn down right after it
         * is built and the direct-IP page is opened instead.
         */
        @SpirePostfixPatch
        public static void postfix(LobbyScreen __instance) {
            if (RemoteSupport.isSteamMultiplayerUsable()) {
                return;
            }
            if (!PanelScreenPatch.lobbyFlag && MeunScreenFadeout.localConnectPage != null) {
                // The primary redirect already opened the connect page.
                return;
            }
            try {
                openDirectIpRoom();
            } catch (Throwable t) {
                RemoteSupport.log("the lobby screen fallback failed: " + t);
                t.printStackTrace();
            }
        }
    }

    @SpirePatch2(clz = MenuButton.class, method = SpirePatch.CONSTRUCTOR,
            paramtypez = {MenuButton.ClickResult.class, int.class})
    public static class RenameLobbyButton {

        @SpirePostfixPatch
        public static void postfix(MenuButton __instance) {
            if (__instance == null || __instance.result != MainMenuPatch.Enums.GAME_LOBBY) {
                return;
            }
            if (RemoteSupport.isSteamMultiplayerUsable()) {
                return;
            }
            try {
                ReflectionHacks.setPrivate(__instance, MenuButton.class, "label", DIRECT_IP_LABEL);
            } catch (Throwable t) {
                RemoteSupport.log("relabelling the lobby button failed: " + t);
            }
        }
    }
}
