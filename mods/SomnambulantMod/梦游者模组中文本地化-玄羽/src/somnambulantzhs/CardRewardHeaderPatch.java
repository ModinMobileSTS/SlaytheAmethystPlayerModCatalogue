package somnambulantzhs;

import com.evacipated.cardcrawl.modthespire.lib.ByRef;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.rewards.RewardItem;
import com.megacrit.cardcrawl.screens.CardRewardScreen;
import java.util.ArrayList;

/**
 * CampfireSleepPatch of the parent mod passes a hardcoded English reward header.
 */
@SpirePatch2(
        clz = CardRewardScreen.class,
        method = "open",
        paramtypez = {ArrayList.class, RewardItem.class, String.class}
)
public class CardRewardHeaderPatch {

    @SpirePrefixPatch
    public static void prefix(@ByRef String[] header) {
        if (!SomnambulantZhs.useChinese() || header == null) {
            return;
        }
        if ("Add a card to your deck".equals(header[0])) {
            header[0] = "将一张牌加入你的牌组";
        }
    }
}
