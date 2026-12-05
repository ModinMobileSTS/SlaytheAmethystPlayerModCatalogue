package wizardrobe.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import wizardrobe.StartingRelicQueue;

/** Exact installed target: NeowEvent.buttonEffect(int). Keep all native choices. */
@SpirePatch2(cls="com.megacrit.cardcrawl.neow.NeowEvent", method="buttonEffect", paramtypez={int.class})
public final class StartingQueueNeowClickPatch {
    @SpirePrefixPatch
    public static void Prefix(int ___screenNum, Object[] __args) {
        wizardrobe.StartingQueueDiagnostics.click("before", ___screenNum, (Integer) __args[0]);
        StartingRelicQueue.neowClick(___screenNum == 99 || ___screenNum == 2 && ((Integer) __args[0]) != 0);
    }
    @SpirePostfixPatch
    public static void Postfix(int ___screenNum) {
        if (___screenNum == 99) StartingRelicQueue.neowReady();
        wizardrobe.StartingQueueDiagnostics.click("after", ___screenNum, -1);
    }
}
