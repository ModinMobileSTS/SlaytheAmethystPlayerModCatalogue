package kaguya;

import basemod.BaseMod;
import basemod.ModLabel;
import basemod.ModLabeledToggleButton;
import basemod.ModPanel;
import com.badlogic.gdx.graphics.Color;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;

public final class KaguyaR18Patch {
    private static final String HINT_MISSING =
        "\u672a\u68c0\u6d4b\u5230 R18 \u7d20\u6750\uff0c\u5f53\u524d\u56de\u9000\u4e3a\u666e\u901a/\u732b\u8033\u5dee\u5206";
    private static final String HINT_PRESENT = "\u5df2\u68c0\u6d4b\u5230 R18 \u7d20\u6750";
    private static final String TOOLTIP =
        "\u9700\u8981\u7d20\u6750\u5305\u5305\u542b select_nsfw\u3001idle_r18\u3001merchant_r18\u3001rest_r18\u3001scenes_r18 \u76ee\u5f55";

    private static ModPanel patchedPanel;
    private static ModLabel hintLabel;

    private KaguyaR18Patch() {
    }

    static void refreshHint() {
        ModLabel label = hintLabel;
        if (label == null) {
            return;
        }
        try {
            boolean available = KaguyaR18Resolver.hasR18Assets();
            label.text = available ? HINT_PRESENT : HINT_MISSING;
            label.color = available ? Color.WHITE : Color.ORANGE;
        } catch (Throwable ignored) {
        }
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
                    TOOLTIP,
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
                ModLabel hint = new ModLabel(
                    HINT_MISSING,
                    390.0f,
                    412.0f,
                    Color.ORANGE,
                    FontHelper.buttonLabelFont,
                    settingsPanel,
                    label -> {}
                );
                settingsPanel.addUIElement(hint);
                hintLabel = hint;
                refreshHint();
                System.out.println("[Kaguya] R18 toggle added to mod panel.");
            } catch (Throwable throwable) {
                System.err.println("[Kaguya] Cannot add R18 toggle: " + throwable);
            }
        }
    }
}
