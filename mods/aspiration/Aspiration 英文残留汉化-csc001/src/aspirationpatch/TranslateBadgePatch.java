package aspirationpatch;

import basemod.BaseMod;
import basemod.ModPanel;
import com.badlogic.gdx.graphics.Texture;
import com.evacipated.cardcrawl.modthespire.lib.ByRef;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;

@SpirePatch2(
    clz = BaseMod.class,
    method = "registerModBadge",
    paramtypez = {Texture.class, String.class, String.class, String.class, ModPanel.class}
)
public class TranslateBadgePatch {
    @SpirePrefixPatch
    public static void prefix(String name, @ByRef String[] desc) {
        if ("Aspiration".equals(name) && "A mod, boyo.".equals(desc[0])) {
            desc[0] = "一个模组，老兄。";
        }
    }
}
