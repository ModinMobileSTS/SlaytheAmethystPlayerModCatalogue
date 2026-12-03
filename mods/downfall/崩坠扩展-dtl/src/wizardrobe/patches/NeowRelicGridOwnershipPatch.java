package wizardrobe.patches;
import com.evacipated.cardcrawl.modthespire.lib.*;
/** Daily/sealed/draft Neow must not interpret a relic's grid result as its own confirmation. */
@SpirePatch2(cls="com.megacrit.cardcrawl.neow.NeowEvent", method="update", paramtypez={})
public final class NeowRelicGridOwnershipPatch {
    @SpireInstrumentPatch public static javassist.expr.ExprEditor gridOwnerGuard() {
        return new javassist.expr.ExprEditor() {
            @Override public void edit(javassist.expr.FieldAccess field) throws javassist.CannotCompileException {
                if (field.isReader() && "com.megacrit.cardcrawl.neow.NeowEvent".equals(field.getClassName())
                        && "pickCard".equals(field.getFieldName())) {
                    field.replace("{ $_ = $proceed($$) && !wizardrobe.patches.RelicGridPurgeSafetyPatch.ownedGrid(); }");
                }
            }
        };
    }
}
