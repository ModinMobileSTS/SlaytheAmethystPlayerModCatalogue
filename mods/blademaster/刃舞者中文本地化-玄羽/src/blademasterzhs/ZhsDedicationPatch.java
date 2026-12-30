package blademasterzhs;

import code.powers.DedicationPower;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;

/**
 * DedicationPower builds its description from the English stance enum name ("Basic", "Wind",
 * "Lightning"); localize that word for the Chinese description.
 */
@SpirePatch2(clz = DedicationPower.class, method = "updateDescription", paramtypez = {})
public class ZhsDedicationPatch {

    @SpirePostfixPatch
    public static void Postfix(DedicationPower __instance) {
        if (!Zhs.isChinese() || __instance.description == null) {
            return;
        }
        String desc = __instance.description;
        desc = desc.replace("Lightning", "雷电");
        desc = desc.replace("Basic", "基础");
        desc = desc.replace("Wind", "风");
        desc = desc.replace("None", "无");
        __instance.description = desc;
    }
}
