package wizardrobe.patches;
import com.evacipated.cardcrawl.modthespire.lib.*;
import guardian.relics.GemstoneGun;
import wizardrobe.GunSelectionSafety;
@SpirePatch2(cls="guardian.relics.GemstoneGun", method="openScreen", paramtypez={})
public final class GunSelectionRoomPatch {
    @SpirePrefixPatch public static SpireReturn<Void> Prefix(GemstoneGun __instance) {
        return GunSelectionSafety.beforeOpen(__instance) ? SpireReturn.Continue() : SpireReturn.Return();
    }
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
    @SpirePostfixPatch public static void Postfix(GemstoneGun __instance) { GunSelectionSafety.afterOpen(__instance); }
}
