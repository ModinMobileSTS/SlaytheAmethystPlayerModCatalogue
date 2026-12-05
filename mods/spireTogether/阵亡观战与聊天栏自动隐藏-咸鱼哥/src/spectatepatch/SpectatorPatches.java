package spectatepatch;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import spireTogether.patches.DeathPatches;
import spireTogether.screens.lobby.MPHostCustomizer;
import spireTogether.util.Shaders;

/**
 * Makes the mod's death ("fake death") state configurable by the host.
 *
 * DeathPatches.IsPlayerDead() is the single switch every death-state patch of the mod
 * consults, so lying to it inside the world render window restores monster intents,
 * intent damage numbers and vfx, the act 1 combat background, the local hand/health bar
 * and the combat panels, while every gameplay gate (input, turn start, shops, events,
 * rewards) keeps working exactly as before.
 */
public final class SpectatorPatches {

    private SpectatorPatches() {
    }

    @SpirePatch2(clz = DeathPatches.class, method = "IsPlayerDead", paramtypez = {})
    public static class DeathCheckOverride {
        public static SpireReturn<Boolean> Prefix() {
            if (SpectatorConfig.shouldForceAlive()) {
                return SpireReturn.Return(false);
            }
            return SpireReturn.Continue();
        }
    }

    @SpirePatch2(clz = AbstractDungeon.class, method = "render", paramtypez = { SpriteBatch.class })
    public static class RenderWindow {
        public static void Prefix(Object[] __args) {
            SpectatorConfig.beginRender();
            SpriteBatch sb = batch(__args);
            if (sb == null || !SpectatorConfig.inWorldRender) {
                return;
            }
            if (SpectatorConfig.grayscaleEnabled()) {
                if (Shaders.blackAndWhite != null) {
                    sb.setShader(Shaders.blackAndWhite);
                }
            } else if (Shaders.regular != null) {
                sb.setShader(Shaders.regular);
            }
        }

        public static void Postfix(Object[] __args) {
            SpriteBatch sb = batch(__args);
            if (sb != null && SpectatorConfig.inWorldRender && SpectatorConfig.grayscaleEnabled()
                    && Shaders.regular != null) {
                sb.setShader(Shaders.regular);
            }
            SpectatorConfig.inWorldRender = false;
        }

        private static SpriteBatch batch(Object[] args) {
            if (args != null && args.length > 0 && args[0] instanceof SpriteBatch) {
                return (SpriteBatch) args[0];
            }
            return null;
        }
    }

    /** Keeps the host's "no grayscale" choice even when the mod sets its own shader. */
    @SpirePatch2(clz = SpriteBatch.class, method = "setShader", paramtypez = { ShaderProgram.class })
    public static class MonochromeBlocker {
        public static SpireReturn<Void> Prefix(Object[] __args) {
            if (!SpectatorConfig.grayscaleEnabled() && isMonochromeShader(__args)) {
                return SpireReturn.Return();
            }
            return SpireReturn.Continue();
        }

        private static boolean isMonochromeShader(Object[] args) {
            return args != null && args.length > 0 && args[0] instanceof ShaderProgram
                    && args[0] == Shaders.blackAndWhite;
        }
    }

    /** Brings back the combat panels the mod hides on death, without the end turn button. */
    @SpirePatch2(clz = AbstractDungeon.class, method = "update", paramtypez = {})
    public static class PanelRestore {
        public static void Postfix() {
            SpectatorConfig.tickPanels();
        }
    }

    /** Adds the death page to the host customizer. */
    @SpirePatch2(clz = MPHostCustomizer.class, method = "InitSettingsScreens", paramtypez = {})
    public static class AddDeathSettingsPage {
        public static void Postfix(MPHostCustomizer __instance) {
            if (__instance == null || __instance.settingsScreens == null) {
                return;
            }
            for (Object screen : __instance.settingsScreens) {
                if (screen instanceof HostDeathSettingsScreen) {
                    return;
                }
            }
            __instance.settingsScreens.add(new HostDeathSettingsScreen());
        }
    }
}
