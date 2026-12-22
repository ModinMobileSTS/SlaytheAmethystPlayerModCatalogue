package giantheadpatch.triad;

import bigheadmod.cards.attack.Triad_Creates_All;
import com.evacipated.cardcrawl.modthespire.lib.SpireInstrumentPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import javassist.CannotCompileException;
import javassist.expr.ExprEditor;
import javassist.expr.MethodCall;

/**
 * 把 三生万物(Triad_Creates_All).use() 里的
 * CardLibrary.getCopy(String) 调用替换为 TriadCopyHelper.copyOf(String)，
 * 从而避免卡牌未注册进 CardLibrary 时 getCopy 抛 NullPointerException。
 */
@SpirePatch2(
        clz = Triad_Creates_All.class,
        method = "use",
        paramtypez = {AbstractPlayer.class, AbstractMonster.class}
)
public class TriadCopyInstrumentPatch {

    private static final String TARGET_CLASS = "com.megacrit.cardcrawl.helpers.CardLibrary";
    private static final String TARGET_METHOD = "getCopy";
    private static final String TARGET_SIGNATURE = "(Ljava/lang/String;)Lcom/megacrit/cardcrawl/cards/AbstractCard;";

    @SpireInstrumentPatch
    public static ExprEditor Instrument() {
        return new ExprEditor() {
            @Override
            public void edit(MethodCall m) throws CannotCompileException {
                if (TARGET_CLASS.equals(m.getClassName())
                        && TARGET_METHOD.equals(m.getMethodName())
                        && TARGET_SIGNATURE.equals(m.getSignature())) {
                    m.replace("{ $_ = giantheadpatch.triad.TriadCopyHelper.copyOf($1); }");
                }
            }
        };
    }
}
