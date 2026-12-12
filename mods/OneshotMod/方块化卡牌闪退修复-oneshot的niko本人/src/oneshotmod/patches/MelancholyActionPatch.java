package oneshotmod.patches;

import OneshotMod.actions.MelancholyAction;
import OneshotMod.actions.SquaresSound;
import OneshotMod.powers.Squares;
import com.evacipated.cardcrawl.modthespire.lib.ByRef;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;

@SpirePatch2(clz = MelancholyAction.class, method = "update", paramtypez = {})
public class MelancholyActionPatch {

    @SpirePrefixPatch
    public static SpireReturn<Void> prefix(MelancholyAction __instance,
                                           float ___duration,
                                           float ___startingDuration,
                                           @ByRef boolean[] ___isDone) {
        if (___duration == ___startingDuration) {
            for (AbstractMonster mo : AbstractDungeon.getCurrRoom().monsters.monsters) {
                AbstractPower squares = mo.getPower("OneshotMod:Squares");
                if (squares != null && squares.amount > 0) {
                    int count = squares.amount;
                    AbstractDungeon.actionManager.addToBottom(new SquaresSound());
                    AbstractDungeon.actionManager.addToBottom(
                            new ApplyPowerAction(mo, AbstractDungeon.player, new Squares(mo, count), count, true));
                }
            }
            ___isDone[0] = true;
        }
        return SpireReturn.Return();
    }
}
