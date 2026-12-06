package amethyst.pvp.remote;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.screens.mainMenu.MainMenuScreen;
import pvp_in_the_spire.GameManager;
import pvp_in_the_spire.GlobalManager;
import pvp_in_the_spire.patches.PanelScreenPatch;
import pvp_in_the_spire.patches.connection.MeunScreenFadeout;
import pvp_in_the_spire.player_management.PlayerManager;
import pvp_in_the_spire.ui.Lobby.IpLobbyConfig;

/**
 * The mod's {@link IpLobbyConfig} was written for the "pick a character, then connect" flow, so its
 * {@code enterGame()} only flips the connection flag while the main menu is already fading out.
 *
 * <p>When the same config page is reached from the lobby button (= connect first, then configure),
 * nothing starts the run. This patch covers that case: it takes the character chosen in the config
 * page, prepares seeds and starts the regular main-menu fade out, exactly like the lobby flow does.
 */
public class IpLobbyStartPatch {

    @SpirePatch2(clz = IpLobbyConfig.class, method = "enterGame", paramtypez = {})
    public static class StartMatchFromLobbyEntry {

        @SpirePostfixPatch
        public static void postfix(IpLobbyConfig __instance) {
            MainMenuScreen menu = CardCrawlGame.mainMenuScreen;
            if (menu == null) {
                return;
            }
            if (menu.isFadingOut || menu.fadedOut) {
                // Normal flow: the character was picked before connecting, the fade is already
                // pending and continues as soon as connectOk is set.
                return;
            }
            try {
                beginRunFromConfigPage();
            } catch (Throwable t) {
                RemoteSupport.log("starting the match from the config page failed: " + t);
                t.printStackTrace();
            }
        }
    }

    private static void beginRunFromConfigPage() {
        AbstractPlayer.PlayerClass chosen = null;
        PlayerManager playerManager = GlobalManager.playerManager;
        if (playerManager != null && playerManager.selfPlayerInfo != null) {
            chosen = playerManager.selfPlayerInfo.getPlayerClass();
        }
        if (chosen == null) {
            chosen = GlobalManager.defaultClass;
        }
        if (chosen == null) {
            chosen = AbstractPlayer.PlayerClass.IRONCLAD;
        }
        CardCrawlGame.chosenCharacter = chosen;
        CardCrawlGame.loadingSave = false;
        CardCrawlGame.trial = null;
        Settings.specialSeed = null;
        Settings.isDailyRun = false;
        Settings.isTrial = false;

        GameManager.setSeed();
        // Prevents GlobalManager's generateSeeds patch from re-running initGlobal(), which would
        // drop the socket server that was just established.
        boolean previousLobbyFlag = PanelScreenPatch.lobbyFlag;
        PanelScreenPatch.lobbyFlag = true;
        try {
            AbstractDungeon.generateSeeds();
        } finally {
            PanelScreenPatch.lobbyFlag = previousLobbyFlag;
        }

        MeunScreenFadeout.connectOk = true;
        MainMenuScreen menu = CardCrawlGame.mainMenuScreen;
        menu.isFadingOut = true;
        menu.fadeOutMusic();
        RemoteSupport.log("match start requested from the direct-IP room page");
    }
}
