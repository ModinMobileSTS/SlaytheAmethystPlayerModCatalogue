package somnambulantzhs;

import com.evacipated.cardcrawl.modthespire.lib.ByRef;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.screens.select.HandCardSelectScreen;

/**
 * The parent mod passes hardcoded English prompts to the hand card select screen
 * (Obsess / Blind Spot actions).
 */
@SpirePatch2(
        clz = HandCardSelectScreen.class,
        method = "open",
        paramtypez = {String.class, int.class, boolean.class, boolean.class, boolean.class, boolean.class}
)
public class HandCardSelectTextPatch {

    @SpirePrefixPatch
    public static void prefix(@ByRef String[] msg) {
        if (!SomnambulantZhs.useChinese() || msg == null || msg[0] == null) {
            return;
        }
        if ("Exhaust and add to Deck".equals(msg[0])) {
            msg[0] = "消耗并加入牌组";
        } else if ("Exhaust and play next time you Dream".equals(msg[0])) {
            msg[0] = "消耗，并在下次打出梦境时打出";
        }
    }
}
