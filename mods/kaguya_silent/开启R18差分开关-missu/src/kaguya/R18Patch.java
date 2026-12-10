package kaguya;

import basemod.BaseMod;
import basemod.ModLabel;
import basemod.ModLabeledToggleButton;
import basemod.ModPanel;
import basemod.ModToggleButton;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.helpers.FontHelper;
import java.util.function.Consumer;

/** Re-enables R18 variants and adds a settings-panel toggle for them. */
public final class R18Patch {
    private static boolean toggleAdded = false;

    private R18Patch() {
    }

    /** KaguyaInit.loadConfig() forces nsfw=false; restore the stored value after it runs. */
    @SpirePatch2(clz = KaguyaInit.class, method = "loadConfig", paramtypez = {})
    public static class LoadConfigPatch {
        @SpirePostfixPatch
        public static void postfix() {
            R18Config.load();
        }
    }

    /** The mod's own settings panel only has the cat-ear toggle; add the R18 one. */
    @SpirePatch2(
        clz = BaseMod.class,
        method = "registerModBadge",
        paramtypez = {Texture.class, String.class, String.class, String.class, ModPanel.class}
    )
    public static class BadgePatch {
        @SpirePostfixPatch
        public static void postfix(Texture t, String name, String author, String desc, ModPanel settingsPanel) {
            if (toggleAdded || settingsPanel == null || name == null || !name.contains("Kaguya")) {
                return;
            }
            toggleAdded = true;
            try {
                R18Config.load();
                ModLabeledToggleButton button = new ModLabeledToggleButton(
                    "启用 R18 差分（选人动画 / 战斗·商店·营火立绘）",
                    350.0f,
                    440.0f,
                    Color.WHITE,
                    FontHelper.buttonLabelFont,
                    R18Config.isEnabled(),
                    settingsPanel,
                    new Consumer<ModLabel>() {
                        @Override
                        public void accept(ModLabel label) {
                        }
                    },
                    new Consumer<ModToggleButton>() {
                        @Override
                        public void accept(ModToggleButton toggle) {
                            R18Config.setEnabled(toggle.enabled);
                        }
                    }
                );
                settingsPanel.addUIElement(button);
                System.out.println("[KaguyaR18] R18 toggle added to mod panel.");
            }
            catch (Throwable throwable) {
                System.err.println("[KaguyaR18] Cannot add toggle: " + throwable);
            }
        }
    }
}
