package blademasterzhs;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;

/**
 * After the parent mod registers its English keywords, register the Chinese ones.
 */
@SpirePatch2(cls = "code.Blademaster", method = "receiveEditKeywords", paramtypez = {})
public class ZhsKeywordsPatch {

    @SpirePostfixPatch
    public static void Postfix() {
        Zhs.loadKeywords();
    }
}
