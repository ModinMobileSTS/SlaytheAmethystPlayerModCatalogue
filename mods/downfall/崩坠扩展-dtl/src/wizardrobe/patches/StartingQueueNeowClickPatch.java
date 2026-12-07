package wizardrobe.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import wizardrobe.StartingRelicQueue;

/** Exact installed target: NeowEvent.buttonEffect(int). Keep all native choices. */
@SpirePatch2(cls="com.megacrit.cardcrawl.neow.NeowEvent", method="buttonEffect", paramtypez={int.class})
public final class StartingQueueNeowClickPatch {
    @SpirePrefixPatch
    public static SpireReturn<Void> Prefix(int ___screenNum, Object[] __args) {
        wizardrobe.StartingQueueDiagnostics.click("before", ___screenNum, (Integer) __args[0]);
        boolean leaving = ___screenNum == 99 || ___screenNum == 2 && ((Integer) __args[0]) != 0;
        StartingRelicQueue.neowClick(leaving);
        // Consume only final leave clicks. Do not let native openMap change the room
        // to COMPLETE while onEquip / card selection is still being processed.
        if (leaving && StartingRelicQueue.connected() && StartingRelicQueue.deferMap(false))
            return SpireReturn.Return();
        return SpireReturn.Continue();
    }
    @SpirePostfixPatch
    public static void Postfix(int ___screenNum) {
        if (___screenNum == 99) StartingRelicQueue.neowReady();
        wizardrobe.StartingQueueDiagnostics.click("after", ___screenNum, -1);
    }

    @SpirePatch2(cls="com.megacrit.cardcrawl.neow.NeowEvent", method="update", paramtypez={})
    public static final class ObserveFinalDialogue {
        @SpirePostfixPatch
        public static void Postfix(int ___screenNum) {
            // A resumed or reconstructed event can already be at 99 without a new
            // button transition. Read its real Neow field; never choose a reward.
            if (___screenNum == 99) StartingRelicQueue.neowClick(true);
        }
    }
}
