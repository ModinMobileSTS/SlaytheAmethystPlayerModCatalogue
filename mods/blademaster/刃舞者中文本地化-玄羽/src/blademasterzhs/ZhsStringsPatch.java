package blademasterzhs;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;

/**
 * After the parent mod loads its English string files, replace them with the Chinese ones.
 */
@SpirePatch2(cls = "code.Blademaster", method = "receiveEditStrings", paramtypez = {})
public class ZhsStringsPatch {

    @SpirePostfixPatch
    public static void Postfix() {
        if (!Zhs.isChinese()) {
            return;
        }
        Zhs.loadStrings();
    }
}
