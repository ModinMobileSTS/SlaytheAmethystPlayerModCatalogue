package wizardrobe.patches;

import charbosses.bosses.AbstractCharBoss;
import com.evacipated.cardcrawl.modthespire.lib.*;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import javassist.CtBehavior;
import wizardrobe.powers.GemificationPower;

public final class GemificationDamagePatch {
    @SpirePatch2(clz = AbstractMonster.class, method = "damage", paramtypez = {DamageInfo.class})
    public static class Normal {
        @SpireInsertPatch(locator = FinalLocator.class, localvars = {"damageAmount"})
        public static void settle(AbstractMonster __instance, DamageInfo info, @ByRef int[] damageAmount) {
            damageAmount[0] = GemificationPower.settle(__instance, info, damageAmount[0]);
        }
    }

    @SpirePatch2(clz = AbstractCharBoss.class, method = "damage", paramtypez = {DamageInfo.class})
    public static class CharBoss {
        @SpireInsertPatch(locator = BossFinalLocator.class, localvars = {"damageAmount"})
        public static void settle(AbstractCharBoss __instance, DamageInfo info, @ByRef int[] damageAmount) {
            damageAmount[0] = GemificationPower.settle(__instance, info, damageAmount[0]);
            __instance.lastDamageTaken = Math.min(damageAmount[0], __instance.currentHealth);
        }
    }

    public static class FinalLocator extends SpireInsertLocator {
        @Override public int[] Locate(CtBehavior method) throws Exception {
            return LineFinder.findInOrder(method, new Matcher.MethodCallMatcher(Math.class, "min"));
        }
    }

    /** Downfall hero bosses run their own damage method, with an extra onLoseHp loop. */
    public static class BossFinalLocator extends SpireInsertLocator {
        @Override public int[] Locate(CtBehavior method) throws Exception {
            java.util.ArrayList<Matcher> before = new java.util.ArrayList<Matcher>();
            before.add(new Matcher.MethodCallMatcher(AbstractPower.class, "onLoseHp"));
            return LineFinder.findInOrder(method, before, new Matcher.FieldAccessMatcher(AbstractCharBoss.class, "powers"));
        }
    }
}
