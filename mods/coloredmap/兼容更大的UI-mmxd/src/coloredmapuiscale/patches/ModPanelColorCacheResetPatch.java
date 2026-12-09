package coloredmapuiscale.patches;

import basemod.ModPanel;
import coloredmapuiscale.util.RoomColorCache;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;

/**
 * Colored Map only changes its colors from its own settings panel, and that panel updates every frame
 * while it is open. Dropping the cached colors here means the map rebuilds them from the preferences
 * as soon as the panel is closed, so slider edits stay live without re-reading the prefs per node.
 */
@SpirePatch2(clz = ModPanel.class, method = "update", paramtypez = {})
public class ModPanelColorCacheResetPatch {

    @SpirePostfixPatch
    public static void Postfix() {
        RoomColorCache.invalidate();
    }
}
