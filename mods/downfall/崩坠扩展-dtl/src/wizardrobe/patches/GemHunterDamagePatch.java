package wizardrobe.patches;

import com.badlogic.gdx.math.MathUtils;
import com.evacipated.cardcrawl.modthespire.lib.ByRef;
import com.evacipated.cardcrawl.modthespire.lib.LineFinder;
import com.evacipated.cardcrawl.modthespire.lib.Matcher;
import com.evacipated.cardcrawl.modthespire.lib.SpireInsertLocator;
import com.evacipated.cardcrawl.modthespire.lib.SpireInsertPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import java.util.ArrayList;
import javassist.CannotCompileException;
import javassist.CtBehavior;
import wizardrobe.GemRules;

/**
 * Gem Hunter blight - damage actually dealt.
 * <p>
 * The multiplier is inserted immediately before the vanilla {@code MathUtils.floor(tmp)} checks in
 * {@link AbstractCard#calculateCardDamage(AbstractMonster)}, i.e. after strength, vulnerable, weak, stance,
 * relic and every other atDamage* modifier has already been applied. Values are rounded up by
 * {@link GemRules#scaled(float, AbstractCard)}, so the vanilla floor afterwards is a no-op.
 * This replaces the previous CardModifierManager.onModifyDamageFinal hook and is applied exactly once per target.
 */
@SpirePatch2(clz = AbstractCard.class, method = "calculateCardDamage", paramtypez = {AbstractMonster.class})
public final class GemHunterDamagePatch {
    private GemHunterDamagePatch() {
    }

    /** Single target branch, inserted immediately before the final damage assignment. */
    @SpireInsertPatch(locator = GemHunterDamagePatch.SingleTargetLocator.class, localvars = {"tmp"})
    public static void InsertSingle(AbstractCard __instance, AbstractMonster mo, @ByRef float[] tmp) {
        tmp[0] = GemRules.scale(__instance, mo, tmp[0]);
    }

    /** Multi target branch, inserted immediately before the final multiDamage[i] assignment. */
    @SpireInsertPatch(locator = GemHunterDamagePatch.MultiTargetLocator.class, localvars = {"tmp", "i", "m"})
    public static void InsertMulti(AbstractCard __instance, AbstractMonster mo, float[] tmp, int i, ArrayList<AbstractMonster> m) {
        if (i >= 0 && i < tmp.length && i < m.size()) {
            tmp[i] = GemRules.scale(__instance, m.get(i), tmp[i]);
        }
    }

    /** Second floor writes single-target damage, after the final-modifier insertion points. */
    public static final class SingleTargetLocator extends SpireInsertLocator {
        @Override
        public int[] Locate(CtBehavior ctMethodToPatch) throws Exception {
            int[] floors = LineFinder.findAllInOrder(ctMethodToPatch, new Matcher.MethodCallMatcher(MathUtils.class, "floor"));
            if (floors.length < 3) {
                throw new CannotCompileException("Unexpected damage floor layout in " + ctMethodToPatch.getName());
            }
            return new int[]{floors[1]};
        }
    }

    /** Last floor writes multiDamage[i]. applyPowers has 3 floors; calculateCardDamage has 4. */
    public static final class MultiTargetLocator extends SpireInsertLocator {
        @Override
        public int[] Locate(CtBehavior ctMethodToPatch) throws Exception {
            int[] floors = LineFinder.findAllInOrder(ctMethodToPatch, new Matcher.MethodCallMatcher(MathUtils.class, "floor"));
            if (floors.length < 3) {
                throw new CannotCompileException("multi-target MathUtils.floor not found in " + ctMethodToPatch.getName());
            }
            return new int[]{floors[floors.length - 1]};
        }
    }
}
