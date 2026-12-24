package evolutionmodzhs;

import com.evacipated.cardcrawl.modthespire.lib.ByRef;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.screens.select.GridCardSelectScreen;

/**
 * 翻译模组选择基因界面传入的提示文本（"Choose up to N genes to Channel:" 等）。
 */
@SpirePatch2(
        clz = GridCardSelectScreen.class,
        method = "open",
        paramtypez = {CardGroup.class, int.class, boolean.class, String.class}
)
public class GridSelectPatch {

    @SpirePrefixPatch
    public static void Prefix(@ByRef String[] msg) {
        if (!ZhsText.isChinese()) {
            return;
        }
        msg[0] = ZhsText.gridMessage(msg[0]);
    }
}
