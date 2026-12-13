package anniv8fix.patches;

import anniv8fix.BalatroProgress;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import spireQuests.quests.indi_keurodz.BalatroQuest;

/**
 * Replaces the transient static counter of the BalatroQuest ("黄金赌注") with a value that is
 * stored inside the run save file, so the "defeat 8 blind fights" progress survives quit/continue.
 */
public final class BalatroQuestPatches {

    @SpirePatch2(clz = BalatroQuest.class, method = "getBlindBattlesCompleted", paramtypez = {})
    public static class PersistentProgressPatch {
        @SpirePrefixPatch
        public static SpireReturn<Integer> prefix() {
            return SpireReturn.Return(BalatroProgress.evaluate());
        }
    }

    @SpirePatch2(clz = BalatroQuest.class, method = "onStart", paramtypez = {})
    public static class ResetOnStartPatch {
        @SpirePrefixPatch
        public static void prefix() {
            BalatroProgress.reset();
        }
    }
}
