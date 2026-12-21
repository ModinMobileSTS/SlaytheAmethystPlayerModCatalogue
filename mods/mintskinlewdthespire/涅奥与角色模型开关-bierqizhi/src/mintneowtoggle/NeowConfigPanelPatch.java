package mintneowtoggle;

import UI.MintModConfig;
import basemod.BaseMod;
import basemod.ModLabeledToggleButton;
import basemod.ModPanel;
import com.evacipated.cardcrawl.modthespire.lib.LineFinder;
import com.evacipated.cardcrawl.modthespire.lib.Matcher;
import com.evacipated.cardcrawl.modthespire.lib.SpireInsertLocator;
import com.evacipated.cardcrawl.modthespire.lib.SpireInsertPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;
import javassist.CtBehavior;

@SpirePatch2(clz = MintModConfig.class, method = "init", paramtypez = {})
public class NeowConfigPanelPatch {

    @SpireInsertPatch(locator = Locator.class, localvars = {"settingsPanel"})
    public static void insert(ModPanel settingsPanel) {
        float x = 400.0f;
        float gap = 64.0f * Settings.scale;
        float y = 750.0f - 5.0f * gap;

        settingsPanel.addUIElement(new ModLabeledToggleButton(
            "启用涅奥美化", x, y, Settings.CREAM_COLOR, FontHelper.charDescFont,
            NeowToggleConfig.enableNeow, settingsPanel,
            label -> {},
            button -> { NeowToggleConfig.enableNeow = button.enabled; NeowToggleConfig.save(); }
        ));

        settingsPanel.addUIElement(new ModLabeledToggleButton(
            "启用战士模型", x, y - gap, Settings.CREAM_COLOR, FontHelper.charDescFont,
            CharacterModelConfig.enableIroncladModel, settingsPanel,
            label -> {},
            button -> { CharacterModelConfig.enableIroncladModel = button.enabled; CharacterModelConfig.save(); }
        ));

        settingsPanel.addUIElement(new ModLabeledToggleButton(
            "启用猎人模型", x, y - 2.0f * gap, Settings.CREAM_COLOR, FontHelper.charDescFont,
            CharacterModelConfig.enableSilentModel, settingsPanel,
            label -> {},
            button -> { CharacterModelConfig.enableSilentModel = button.enabled; CharacterModelConfig.save(); }
        ));

        settingsPanel.addUIElement(new ModLabeledToggleButton(
            "启用机器人模型", x, y - 3.0f * gap, Settings.CREAM_COLOR, FontHelper.charDescFont,
            CharacterModelConfig.enableDefectModel, settingsPanel,
            label -> {},
            button -> { CharacterModelConfig.enableDefectModel = button.enabled; CharacterModelConfig.save(); }
        ));

        settingsPanel.addUIElement(new ModLabeledToggleButton(
            "启用观者模型", x, y - 4.0f * gap, Settings.CREAM_COLOR, FontHelper.charDescFont,
            CharacterModelConfig.enableWatcherModel, settingsPanel,
            label -> {},
            button -> { CharacterModelConfig.enableWatcherModel = button.enabled; CharacterModelConfig.save(); }
        ));
    }

    public static class Locator extends SpireInsertLocator {
        @Override
        public int[] Locate(CtBehavior ctMethodToPatch) throws Exception {
            Matcher matcher = new Matcher.MethodCallMatcher(BaseMod.class, "registerModBadge");
            return LineFinder.findInOrder(ctMethodToPatch, matcher);
        }
    }
}
