package wizardrobe.patches;

import automaton.FunctionHelper;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import wizardrobe.relics.CompileDirective;

/** Compile Directive: triggers every time the Automaton compiles a Function. */
@SpirePatch2(clz = FunctionHelper.class, method = "output", paramtypez = {})
public final class FunctionCompiledPatch {
    private FunctionCompiledPatch() {
    }

    @SpirePostfixPatch
    public static void Postfix() {
        AbstractPlayer player = AbstractDungeon.player;
        if (player == null) {
            return;
        }
        AbstractRelic relic = player.getRelic(CompileDirective.ID);
        if (relic instanceof CompileDirective) {
            ((CompileDirective) relic).onFunctionCompiled(player);
        }
    }
}
