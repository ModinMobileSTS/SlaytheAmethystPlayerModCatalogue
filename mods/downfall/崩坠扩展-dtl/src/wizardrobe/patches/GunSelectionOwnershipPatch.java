package wizardrobe.patches;
import com.evacipated.cardcrawl.modthespire.lib.*;
import guardian.relics.GemstoneGun;
import wizardrobe.GunSelectionSafety;
@SpirePatch2(cls="guardian.relics.GemstoneGun", method="update", paramtypez={})
public final class GunSelectionOwnershipPatch {
    @SpirePrefixPatch public static void Prefix(GemstoneGun __instance) { GunSelectionSafety.beforeUpdate(__instance); }
    @SpirePostfixPatch public static void Postfix(GemstoneGun __instance) { GunSelectionSafety.afterUpdate(__instance); }
    @SpireInstrumentPatch public static javassist.expr.ExprEditor phaseIsolation() {
        return new javassist.expr.ExprEditor() {
            @Override public void edit(javassist.expr.FieldAccess field) throws javassist.CannotCompileException {
                if (field.isWriter() && "com.megacrit.cardcrawl.rooms.AbstractRoom".equals(field.getClassName())
                        && "phase".equals(field.getFieldName())) {
                    field.replace("{ if (!wizardrobe.GunSelectionSafety.managed(this)) { $proceed($$); } }");
                }
            }
        };
    }
}
