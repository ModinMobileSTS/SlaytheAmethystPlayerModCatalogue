package kaguya;

import basemod.BaseMod;
import basemod.ModLabeledToggleButton;
import basemod.ModPanel;
import com.badlogic.gdx.graphics.Color;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;

public final class KaguyaR18Patch {
    private static ModPanel patchedPanel;

    private KaguyaR18Patch() {
    }

    @SpirePatch2(clz = KaguyaInit.class, method = "loadConfig", paramtypez = {})
    public static class LoadConfigPatch {
        @SpirePostfixPatch
        public static void postfix() {
            KaguyaR18Config.load();
        }
    }

    @SpirePatch2(
        clz = BaseMod.class,
        method = "registerModBadge",
        paramtypez = {
            com.badlogic.gdx.graphics.Texture.class,
            String.class,
            String.class,
            String.class,
            ModPanel.class
        }
    )
    public static class ModPanelPatch {
        @SpirePostfixPatch
        public static void postfix(String name, ModPanel settingsPanel) {
            try {
                if (settingsPanel == null || settingsPanel == patchedPanel) {
                    return;
                }
                if (name == null || !name.contains("Kaguya")) {
                    return;
                }
                patchedPanel = settingsPanel;
                ModLabeledToggleButton toggle = new ModLabeledToggleButton(
                    "R18\u5dee\u5206",
                    350.0f,
                    450.0f,
                    Color.WHITE,
                    FontHelper.buttonLabelFont,
                    KaguyaInit.nsfw,
                    settingsPanel,
                    label -> {},
                    button -> KaguyaR18Service.apply(button.enabled)
                );
                settingsPanel.addUIElement(toggle);
                System.out.println("[Kaguya] R18 toggle added to mod panel.");
            } catch (Throwable throwable) {
                System.err.println("[Kaguya] Cannot add R18 toggle: " + throwable);
            }
        }
    }
}
