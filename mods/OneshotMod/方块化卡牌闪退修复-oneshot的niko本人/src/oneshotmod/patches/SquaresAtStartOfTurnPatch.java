package oneshotmod.patches;

import OneshotMod.powers.Squares;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

@SpirePatch2(clz = Squares.class, method = "atStartOfTurn", paramtypez = {})
public class SquaresAtStartOfTurnPatch {

    @SpirePrefixPatch
    public static SpireReturn<Void> prefix(Squares __instance) {
        if (__instance.amount <= 0) {
            AbstractDungeon.actionManager.addToBottom(
                    new RemoveSpecificPowerAction(__instance.owner, __instance.owner, __instance));
            return SpireReturn.Return();
        }
        return SpireReturn.Continue();
    }
}
