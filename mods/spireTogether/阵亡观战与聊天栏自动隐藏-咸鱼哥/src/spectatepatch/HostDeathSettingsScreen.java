package spectatepatch;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.Settings;
import spireTogether.screens.lobby.settings.AbstractSettingsScreen;
import spireTogether.ui.elements.settings.ToggleUISetting;

/**
 * Extra page for the host customizer (the "custom" game settings panel) holding the
 * death/spectator options. Values live in GameSettings.extraData so they are sent to
 * every client together with the rest of the lobby settings.
 */
public class HostDeathSettingsScreen extends AbstractSettingsScreen {

    private static boolean useChinese() {
        try {
            return Settings.language == Settings.GameLanguage.ZHS;
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Override
    public void init() {
        super.init();
        this.name = useChinese() ? "\u9635\u4ea1\u89c2\u6218" : "DEATH";

        this.AddIterable(new ToggleUISetting(
                useChinese() ? "\u9635\u4ea1\u540e\u89c2\u6218\uff08\u53ef\u89c1\u610f\u56fe/\u961f\u53cb/\u81ea\u8eab\u754c\u9762\uff09"
                             : "SPECTATE AFTER DEATH",
                75, 1080 - this.getNextLineY(), Boolean.valueOf(SpectatorConfig.hostSpectate())) {
            @Override
            public void OnValueChange(Boolean newValue) {
                SpectatorConfig.setHostSpectate(newValue != null && newValue.booleanValue());
            }

            @Override
            public String SGetSelectLine() {
                return "Toggle spectating after death. Current value: " + SpectatorConfig.hostSpectate();
            }

            @Override
            public String SGetValueChangedLine() {
                return "Set spectating after death to " + SpectatorConfig.hostSpectate();
            }
        });

        this.AddIterable(new ToggleUISetting(
                useChinese() ? "\u9635\u4ea1\u540e\u9ed1\u767d\u6ee4\u955c" : "GRAYSCALE WHEN DEAD",
                75, 1080 - this.getNextLineY(), Boolean.valueOf(SpectatorConfig.hostGrayscale())) {
            @Override
            public void OnValueChange(Boolean newValue) {
                SpectatorConfig.setHostGrayscale(newValue != null && newValue.booleanValue());
            }

            @Override
            public String SGetSelectLine() {
                return "Toggle the black and white filter when dead. Current value: " + SpectatorConfig.hostGrayscale();
            }

            @Override
            public String SGetValueChangedLine() {
                return "Set the black and white filter when dead to " + SpectatorConfig.hostGrayscale();
            }
        });
    }

    @Override
    public void UpdateIterables() {
    }

    @Override
    public void RenderIterables(SpriteBatch sb) {
    }

    @Override
    public void UpdateInputs() {
    }
}
