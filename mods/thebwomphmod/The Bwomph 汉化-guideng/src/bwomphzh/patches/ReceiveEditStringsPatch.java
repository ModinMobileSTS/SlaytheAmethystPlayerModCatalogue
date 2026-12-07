package bwomphzh.patches;

import bwomphzh.ZhStrings;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;

/**
 * Runs right after the mod loads its own strings, which happens before any of its cards are
 * constructed, so the Chinese names and descriptions are always picked up.
 */
@SpirePatch2(
    cls = "thebwomphmod.TheBwomphMod",
    method = "receiveEditStrings",
    paramtypez = {}
)
public final class ReceiveEditStringsPatch {
    private ReceiveEditStringsPatch() {
    }

    @SpirePostfixPatch
    public static void Postfix(thebwomphmod.TheBwomphMod __instance) {
        ZhStrings.loadAll();
    }
}
