package evolutionmodzhs;

import basemod.BaseMod;
import basemod.ModPanel;
import com.badlogic.gdx.graphics.Texture;
import com.evacipated.cardcrawl.modthespire.lib.ByRef;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;

/**
 * 翻译模组信息面板（Mods 列表里显示的模组名与介绍）。
 */
@SpirePatch2(
        clz = BaseMod.class,
        method = "registerModBadge",
        paramtypez = {Texture.class, String.class, String.class, String.class, ModPanel.class}
)
public class ModBadgePatch {

    @SpirePrefixPatch
    public static void Prefix(@ByRef String[] name, @ByRef String[] desc) {
        if (!ZhsText.isChinese()) {
            return;
        }
        name[0] = ZhsText.badgeName(name[0]);
        desc[0] = ZhsText.badgeDesc(desc[0]);
    }
}
