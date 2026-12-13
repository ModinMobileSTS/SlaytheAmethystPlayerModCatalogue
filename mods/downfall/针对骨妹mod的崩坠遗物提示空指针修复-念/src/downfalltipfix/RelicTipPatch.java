package downfalltipfix;

import com.evacipated.cardcrawl.modthespire.lib.SpireInstrumentPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import javassist.CannotCompileException;
import javassist.expr.ExprEditor;
import javassist.expr.MethodCall;

/**
 * 把 AbstractRelic.initializeTips() 中对 GameDictionary 两张表的 TreeMap.get 调用
 * 换成空安全版本，避免 parentWord 缺键时 TipHelper.capitalize(null) 崩溃。
 */
@SpirePatch2(clz = AbstractRelic.class, method = "initializeTips", paramtypez = {})
public class RelicTipPatch {

    @SpireInstrumentPatch
    public static ExprEditor instrument() {
        return new ExprEditor() {
            @Override
            public void edit(MethodCall m) throws CannotCompileException {
                if ("java.util.TreeMap".equals(m.getClassName()) && "get".equals(m.getMethodName())) {
                    m.replace("$_ = downfalltipfix.SafeKeywordLookup.lookup($0, $1);");
                }
            }
        };
    }
}
