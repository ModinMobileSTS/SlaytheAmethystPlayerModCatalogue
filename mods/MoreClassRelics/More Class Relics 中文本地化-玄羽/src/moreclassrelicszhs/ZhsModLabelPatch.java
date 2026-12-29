package moreclassrelicszhs;

import basemod.ModLabel;
import basemod.ModLabeledToggleButton;
import basemod.ModPanel;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.evacipated.cardcrawl.modthespire.lib.ByRef;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.core.Settings;
import java.util.function.Consumer;

/**
 * The mod settings panel labels of More Class Relics are hardcoded English strings.
 * Only the exact strings used by that mod are replaced, and only in Simplified Chinese.
 */
public class ZhsModLabelPatch {

    static String translate(String text) {
        if (text == null || Settings.language != Settings.GameLanguage.ZHS) {
            return text;
        }
        if ("Enable Ironclad Relics".equals(text)) {
            return "启用铁甲战士遗物";
        }
        if ("Enable Silent Relics".equals(text)) {
            return "启用静默猎手遗物";
        }
        if ("Enable Defect Relics".equals(text)) {
            return "启用故障机器人遗物";
        }
        if ("Enable Watcher Relics".equals(text)) {
            return "启用观者遗物";
        }
        if ("Must restart game to take effect".equals(text)) {
            return "必须重启游戏才能生效";
        }
        return text;
    }

    @SpirePatch2(clz = ModLabel.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {String.class, float.class, float.class, ModPanel.class, Consumer.class})
    public static class LabelCtorDefault {
        @SpirePrefixPatch
        public static void prefix(@ByRef String[] labelText) {
            labelText[0] = translate(labelText[0]);
        }
    }

    @SpirePatch2(clz = ModLabel.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {String.class, float.class, float.class, Color.class, ModPanel.class, Consumer.class})
    public static class LabelCtorColor {
        @SpirePrefixPatch
        public static void prefix(@ByRef String[] labelText) {
            labelText[0] = translate(labelText[0]);
        }
    }

    @SpirePatch2(clz = ModLabel.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {String.class, float.class, float.class, BitmapFont.class, ModPanel.class, Consumer.class})
    public static class LabelCtorFont {
        @SpirePrefixPatch
        public static void prefix(@ByRef String[] labelText) {
            labelText[0] = translate(labelText[0]);
        }
    }

    @SpirePatch2(clz = ModLabel.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {String.class, float.class, float.class, Color.class, BitmapFont.class, ModPanel.class, Consumer.class})
    public static class LabelCtorColorFont {
        @SpirePrefixPatch
        public static void prefix(@ByRef String[] labelText) {
            labelText[0] = translate(labelText[0]);
        }
    }

    /**
     * The toggle button builds its label and its click hitbox from the same string,
     * so the translation is applied before the button is constructed.
     */
    @SpirePatch2(clz = ModLabeledToggleButton.class, method = SpirePatch.CONSTRUCTOR, paramtypez = {String.class, float.class, float.class, Color.class, BitmapFont.class, boolean.class, ModPanel.class, Consumer.class, Consumer.class})
    public static class LabeledToggleButtonCtor {
        @SpirePrefixPatch
        public static void prefix(@ByRef String[] labelText) {
            labelText[0] = translate(labelText[0]);
        }
    }
}
