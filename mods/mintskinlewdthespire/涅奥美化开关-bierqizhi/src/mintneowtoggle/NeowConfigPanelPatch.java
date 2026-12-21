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
        settingsPanel.addUIElement(new ModLabeledToggleButton(
            "启用涅奥美化",
            400.0f,
            750.0f - 5.0f * 70.0f * Settings.scale,
            Settings.CREAM_COLOR,
            FontHelper.charDescFont,
            NeowToggleConfig.enableNeow,
            settingsPanel,
            label -> {},
            button -> {
                NeowToggleConfig.enableNeow = button.enabled;
                NeowToggleConfig.save();
            }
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
