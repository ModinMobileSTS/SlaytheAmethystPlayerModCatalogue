package spectatepatch;

import com.megacrit.cardcrawl.core.OverlayMenu;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import spireTogether.SpireTogetherMod;
import spireTogether.network.P2P.P2PManager;
import spireTogether.network.objects.settings.GameSettings;
import spireTogether.patches.DeathPatches;
import spireTogether.screens.lobby.MPHostPresetsScreen;
import spireTogether.util.SerializablePair;

/**
 * Host side options and runtime state for the "spectate after death" feature.
 *
 * Both options are stored inside GameSettings.extraData, so they travel with the
 * rest of the host settings to every client and are persisted by GameSettingsSave.
 */
public final class SpectatorConfig {

    public static final String SPECTATE_SETTING_ID = "spireTogether:spectateAfterDeath";
    public static final String GRAYSCALE_SETTING_ID = "spireTogether:grayscaleWhenDead";
    public static final boolean DEFAULT_SPECTATE = true;
    public static final boolean DEFAULT_GRAYSCALE = false;

    /** True while the world is being rendered and the local player is spectating. */
    public static boolean inWorldRender = false;
    /** Temporarily makes the mod believe the player is alive, for our own calls into gated mod code. */
    public static boolean forceAlive = false;

    private SpectatorConfig() {
    }

    private static Boolean readExtra(GameSettings settings, String id) {
        if (settings == null || settings.extraData == null) {
            return null;
        }
        Object raw = settings.extraData.get(id);
        if (!(raw instanceof SerializablePair)) {
            return null;
        }
        Object value = ((SerializablePair) raw).getKey();
        if (!(value instanceof Boolean)) {
            return null;
        }
        return (Boolean) value;
    }

    private static boolean read(GameSettings settings, String id, boolean fallback) {
        Boolean value = readExtra(settings, id);
        return value == null ? fallback : value.booleanValue();
    }

    private static GameSettings runningSettings() {
        try {
            if (P2PManager.data != null) {
                return P2PManager.data.settings;
            }
        } catch (Throwable ignored) {
            // not in a session yet
        }
        return null;
    }

    /** The settings object the host edits in the lobby customizer before hosting. */
    public static GameSettings hostSettings() {
        try {
            return MPHostPresetsScreen.settings;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean spectateEnabled() {
        GameSettings running = runningSettings();
        if (running != null) {
            return read(running, SPECTATE_SETTING_ID, DEFAULT_SPECTATE);
        }
        return read(hostSettings(), SPECTATE_SETTING_ID, DEFAULT_SPECTATE);
    }

    public static boolean grayscaleEnabled() {
        GameSettings running = runningSettings();
        if (running != null) {
            return read(running, GRAYSCALE_SETTING_ID, DEFAULT_GRAYSCALE);
        }
        return read(hostSettings(), GRAYSCALE_SETTING_ID, DEFAULT_GRAYSCALE);
    }

    public static boolean hostSpectate() {
        return read(hostSettings(), SPECTATE_SETTING_ID, DEFAULT_SPECTATE);
    }

    public static boolean hostGrayscale() {
        return read(hostSettings(), GRAYSCALE_SETTING_ID, DEFAULT_GRAYSCALE);
    }

    public static void setHostSpectate(boolean value) {
        writeToHost(SPECTATE_SETTING_ID, value);
    }

    public static void setHostGrayscale(boolean value) {
        writeToHost(GRAYSCALE_SETTING_ID, value);
    }

    private static void writeToHost(String id, boolean value) {
        GameSettings settings = hostSettings();
        if (settings != null) {
            settings.setSetting(id, Boolean.valueOf(value), true);
        }
    }

    /**
     * Called by the patch on DeathPatches.IsPlayerDead: while true the mod's own
     * death gating (render suppression, black and white shader, hidden UI) is bypassed.
     */
    public static boolean shouldForceAlive() {
        return forceAlive || inWorldRender;
    }

    /** True when the mod would treat the local player as dead right now. */
    public static boolean isGatedSpectator() {
        try {
            return SpireTogetherMod.isConnected && DeathPatches.IsPlayerDead();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Opens the render window; inside it the mod's death render gating is disabled. */
    public static void beginRender() {
        inWorldRender = spectateEnabled() && isGatedSpectator();
    }

    /** Called every frame; re-shows the combat panels the mod hid on death. */
    public static void tickPanels() {
        if (!spectateEnabled() || !isGatedSpectator()) {
            return;
        }
        AbstractRoom room = AbstractDungeon.getCurrRoom();
        if (room == null || room.phase != AbstractRoom.RoomPhase.COMBAT) {
            return;
        }
        OverlayMenu menu = AbstractDungeon.overlayMenu;
        if (menu == null) {
            return;
        }
        if (!menu.combatPanelsShown) {
            forceAlive = true;
            try {
                menu.showCombatPanels();
            } catch (Throwable ignored) {
                // never break the frame because of the cosmetic restore
            } finally {
                forceAlive = false;
            }
        }
        // A spectator does not take turns: keep the end turn button out of reach.
        menu.endTurnButton.hide();
    }
}
