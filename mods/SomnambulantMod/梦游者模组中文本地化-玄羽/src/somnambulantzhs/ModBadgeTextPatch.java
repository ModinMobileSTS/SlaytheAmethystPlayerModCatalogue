package somnambulantzhs;

import basemod.BaseMod;
import basemod.ModPanel;
import com.badlogic.gdx.graphics.Texture;
import com.evacipated.cardcrawl.modthespire.lib.ByRef;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;

/**
 * Translates the mod badge name/description of the parent mod (mods menu entry).
 */
@SpirePatch2(
        clz = BaseMod.class,
        method = "registerModBadge",
        paramtypez = {Texture.class, String.class, String.class, String.class, ModPanel.class}
)
public class ModBadgeTextPatch {

    private static final String EN_NAME = "Somnambulant Mod";
    private static final String EN_DESC =
            "This mod adds a new character, the Somnambulant. A sleepwalker, traumatised howler of dreams and nightmares.";

    @SpirePrefixPatch
    public static void prefix(
            @ByRef String[] name,
            @ByRef String[] author,
            @ByRef String[] desc
    ) {
        if (!SomnambulantZhs.useChinese()) {
            return;
        }
        if (name != null && EN_NAME.equals(name[0])) {
            name[0] = "梦游者";
        }
        if (desc != null && EN_DESC.equals(desc[0])) {
            desc[0] = "本模组新增一位新角色：梦游者。一位梦游者，一个受创的梦境与噩梦的嚎叫者。";
        }
    }
}
