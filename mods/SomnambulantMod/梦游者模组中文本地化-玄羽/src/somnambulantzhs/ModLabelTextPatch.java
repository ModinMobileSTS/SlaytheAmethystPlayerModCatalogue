package somnambulantzhs;

import basemod.ModLabel;
import basemod.ModPanel;
import com.evacipated.cardcrawl.modthespire.lib.ByRef;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import java.util.function.Consumer;

/**
 * Translates the hardcoded English label shown on the mod's settings panel.
 */
@SpirePatch2(
        clz = ModLabel.class,
        method = "<ctor>",
        paramtypez = {String.class, float.class, float.class, ModPanel.class, Consumer.class}
)
public class ModLabelTextPatch {

    @SpirePrefixPatch
    public static void prefix(@ByRef String[] labelText) {
        if (!SomnambulantZhs.useChinese() || labelText == null) {
            return;
        }
        if ("SomnambulantMod doesn't have any settings!".equals(labelText[0])) {
            labelText[0] = "梦游者模组没有任何可调整的设置！";
        }
    }
}
