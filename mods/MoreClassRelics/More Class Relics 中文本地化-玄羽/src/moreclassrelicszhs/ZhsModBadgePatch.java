package moreclassrelicszhs;

import basemod.BaseMod;
import basemod.ModPanel;
import com.badlogic.gdx.graphics.Texture;
import com.evacipated.cardcrawl.modthespire.lib.ByRef;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.core.Settings;

/**
 * Translates the hardcoded English mod description registered by More Class Relics
 * for the in-game mod badge list. Only that exact description is replaced.
 */
@SpirePatch2(clz = BaseMod.class, method = "registerModBadge", paramtypez = {Texture.class, String.class, String.class, String.class, ModPanel.class})
public class ZhsModBadgePatch {

    @SpirePrefixPatch
    public static void prefix(@ByRef String[] desc) {
        if (Settings.language != Settings.GameLanguage.ZHS) {
            return;
        }
        if ("Mix of new class specific relics".equals(desc[0])) {
            desc[0] = "混合了各职业专属新遗物的内容模组";
        }
    }
}
