package moreclassrelicszhs;

import basemod.patches.whatmod.WhatMod;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.core.Settings;

/**
 * BaseMod's "what mod is this from" feature prints the mod name from the ModTheSpire
 * manifest at the top of relic/power tooltips, which would stay English ("More Class
 * Relics") inside an otherwise Chinese tooltip. Only classes of the MoreClassRelics
 * package are renamed, and only in Simplified Chinese; every other mod keeps its own
 * manifest name.
 */
@SpirePatch2(clz = WhatMod.class, method = "findModName", paramtypez = {Class.class})
public class ZhsWhatModNamePatch {
    private static final String PARENT_PACKAGE_PREFIX = "MoreClassRelics.";
    private static final String ZHS_MOD_NAME = "更多职业遗物";

    @SpirePrefixPatch
    public static SpireReturn<String> prefix(Class<?> cls) {
        if (Settings.language != Settings.GameLanguage.ZHS) {
            return SpireReturn.Continue();
        }
        if (cls != null && cls.getName().startsWith(PARENT_PACKAGE_PREFIX)) {
            return SpireReturn.Return(ZHS_MOD_NAME);
        }
        return SpireReturn.Continue();
    }
}
