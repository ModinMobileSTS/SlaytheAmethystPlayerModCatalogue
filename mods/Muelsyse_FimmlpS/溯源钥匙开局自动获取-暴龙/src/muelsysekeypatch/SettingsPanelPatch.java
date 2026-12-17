package muelsysekeypatch;

import Muelsyse.helpers.ModConfig;
import basemod.ModLabel;
import basemod.ModLabeledToggleButton;
import basemod.ModPanel;
import basemod.ModToggleButton;
import basemod.ReflectionHacks;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;
import java.util.function.Consumer;

/**
 * 在本体模组的「模组设置」面板（ModConfig.settingsPanel）里追加一个开关。
 * 原面板已有 4 个开关（y = 700 / 620 / 540 / 460），这里放在 y = 380。
 */
@SpirePatch2(clz = ModConfig.class, method = "initModConfigMenu", paramtypez = {})
public class SettingsPanelPatch {

    private static boolean installed = false;

    @SpirePostfixPatch
    public static void Postfix() {
        if (installed) {
            return;
        }
        ModPanel panel = ReflectionHacks.getPrivateStatic(ModConfig.class, "settingsPanel");
        if (panel == null) {
            return;
        }
        ModLabeledToggleButton toggle = new ModLabeledToggleButton(
                AutoSourceKeyConfig.getLabel(),
                350.0f,
                380.0f,
                Settings.CREAM_COLOR,
                FontHelper.charDescFont,
                AutoSourceKeyConfig.enabled,
                panel,
                new Consumer<ModLabel>() {
                    @Override
                    public void accept(ModLabel label) {
                    }
                },
                new Consumer<ModToggleButton>() {
                    @Override
                    public void accept(ModToggleButton button) {
                        AutoSourceKeyConfig.enabled = button.enabled;
                        AutoSourceKeyConfig.save();
                    }
                });
        panel.addUIElement(toggle);
        installed = true;
    }
}
