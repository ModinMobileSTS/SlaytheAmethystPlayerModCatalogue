package blademasterzhs;

import code.cards.AbstractStanceCard;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;

/**
 * AbstractStanceCard.addConduit appends a hardcoded English "Conduit !C!" sentence and detects the
 * English "Exhaust." ending. Provide a Chinese equivalent while keeping the original behaviour for
 * every other language.
 */
@SpirePatch2(clz = AbstractStanceCard.class, method = "addConduit", paramtypez = {String.class})
public class ZhsConduitPatch {

    private static final String CONDUIT = "blademaster:引导 !blademaster:C!";
    private static final String EXHAUST_CN = "消耗 。";

    @SpirePrefixPatch
    public static SpireReturn<String> Prefix(AbstractStanceCard __instance, String description) {
        if (!Zhs.isChinese() || description == null) {
            return SpireReturn.Continue();
        }
        if (__instance.baseConduit <= 0) {
            return SpireReturn.Return(description);
        }
        if (description.endsWith(EXHAUST_CN)) {
            String head = description.substring(0, description.length() - EXHAUST_CN.length());
            return SpireReturn.Return(head + CONDUIT + " 。 NL " + EXHAUST_CN);
        }
        return SpireReturn.Return(description + " NL " + CONDUIT + " 。");
    }
}
