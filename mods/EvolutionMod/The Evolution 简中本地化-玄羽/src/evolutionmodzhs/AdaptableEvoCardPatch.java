package evolutionmodzhs;

import com.evacipated.cardcrawl.modthespire.lib.SpireInstrumentPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import evolutionmod.cards.AdaptableEvoCard;
import javassist.CannotCompileException;
import javassist.CtClass;
import javassist.NotFoundException;
import javassist.expr.ExprEditor;
import javassist.expr.MethodCall;

/**
 * 翻译适应牌描述末尾层数后缀（" NL 2 Adaptations." -> " NL 2 项适应。"）。
 * 只改 updateDescription 里的 StringBuilder.append(String) 参数。
 */
@SpirePatch2(clz = AdaptableEvoCard.class, method = "updateDescription")
public class AdaptableEvoCardPatch {

    @SpireInstrumentPatch
    public static ExprEditor instrument() {
        return new ExprEditor() {
            @Override
            public void edit(MethodCall m) throws CannotCompileException {
                if (!"java.lang.StringBuilder".equals(m.getClassName()) || !"append".equals(m.getMethodName())) {
                    return;
                }
                boolean stringArgument = false;
                try {
                    CtClass[] params = m.getMethod().getParameterTypes();
                    if (params.length == 1 && "java.lang.String".equals(params[0].getName())) {
                        stringArgument = true;
                    }
                } catch (NotFoundException e) {
                    return;
                }
                if (!stringArgument) {
                    return;
                }
                m.replace("{ $_ = $proceed(evolutionmodzhs.ZhsText.adaptSuffix($1)); }");
            }
        };
    }
}
