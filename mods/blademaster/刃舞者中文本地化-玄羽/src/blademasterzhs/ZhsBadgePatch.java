package blademasterzhs;

import basemod.BaseMod;
import basemod.ModPanel;
import com.badlogic.gdx.graphics.Texture;
import com.evacipated.cardcrawl.modthespire.lib.ByRef;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;

/**
 * Translate the mod badge description shown in the in-game mod list.
 */
@SpirePatch2(clz = BaseMod.class, method = "registerModBadge",
        paramtypez = {Texture.class, String.class, String.class, String.class, ModPanel.class})
public class ZhsBadgePatch {

    @SpirePrefixPatch
    public static void Prefix(String name, @ByRef String[] desc) {
        if (!Zhs.isChinese()) {
            return;
        }
        if ("The Bladedancer".equals(name) && "Bladed Ancer.".equals(desc[0])) {
            desc[0] = "刃舞者。";
        }
    }
}
