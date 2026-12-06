package amethyst.pvp.remote;

import com.evacipated.cardcrawl.modthespire.lib.SpireInstrumentPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import javassist.CannotCompileException;
import javassist.expr.ExprEditor;
import javassist.expr.MethodCall;

/**
 * Keeps a broken relic damage hook from terminating the game.
 *
 * <p>{@code AbstractRelic#atDamageModify(float, AbstractCard)} is called from exactly two places in
 * the base game: {@code AbstractCard.applyPowers()} and
 * {@code AbstractCard.calculateCardDamage(AbstractMonster)}. Several custom relics dereference the
 * current monster group without a null check there, for example the {@code XOF} relic of the "星尘降临"
 * (ExampleMod) card pool:
 *
 * <pre>
 * for (AbstractMonster mo : AbstractDungeon.getCurrRoom().monsters.monsters) { ... }
 * </pre>
 *
 * <p>{@code AbstractRoom.monsters} only exists in monster rooms, so as soon as the card damage is
 * recomputed in an event / shop / campfire / treasure room - or during an act transition - that line
 * throws a {@code NullPointerException} and the whole game closes. The PvP flow recreates card
 * previews much more often than a normal run, which is why it surfaces there.
 *
 * <p>The two call sites are rewritten so every relic hook runs inside a try/catch: a relic that
 * throws is simply skipped and the damage value stays what it was. Nothing is skipped for healthy
 * relics, so the card numbers keep being computed exactly as before.
 */
public final class RelicDamageHookGuard {

    private static boolean warned = false;

    private RelicDamageHookGuard() {
    }

    /** Runs the relic hook; a broken relic is skipped instead of crashing the game. */
    public static float atDamageModify(AbstractRelic relic, float damage, AbstractCard card) {
        if (relic == null) {
            return damage;
        }
        try {
            return relic.atDamageModify(damage, card);
        } catch (Throwable t) {
            if (!warned) {
                warned = true;
                RemoteSupport.log("the relic " + relic.getClass().getName()
                        + " failed to modify the damage and is skipped: " + t);
            }
            return damage;
        }
    }

    private static ExprEditor guardEditor() {
        return new ExprEditor() {
            @Override
            public void edit(MethodCall call) throws CannotCompileException {
                if (!"com.megacrit.cardcrawl.relics.AbstractRelic".equals(call.getClassName())
                        || !"atDamageModify".equals(call.getMethodName())) {
                    return;
                }
                String signature = call.getSignature();
                if (signature == null || !signature.startsWith("(F")
                        || !signature.endsWith(")F")) {
                    return;
                }
                call.replace("{ $_ = amethyst.pvp.remote.RelicDamageHookGuard"
                        + ".atDamageModify($0, $1, $2); }");
            }
        };
    }

    /** Card damage preview outside a battle. */
    @SpirePatch2(clz = AbstractCard.class, method = "applyPowers", paramtypez = {})
    public static class ApplyPowersGuard {
        @SpireInstrumentPatch
        public static ExprEditor instrument() {
            return guardEditor();
        }
    }

    /** Per target card damage calculation (hovering a monster, multi damage cards). */
    @SpirePatch2(clz = AbstractCard.class, method = "calculateCardDamage",
            paramtypez = {AbstractMonster.class})
    public static class CalculateCardDamageGuard {
        @SpireInstrumentPatch
        public static ExprEditor instrument() {
            return guardEditor();
        }
    }
}
