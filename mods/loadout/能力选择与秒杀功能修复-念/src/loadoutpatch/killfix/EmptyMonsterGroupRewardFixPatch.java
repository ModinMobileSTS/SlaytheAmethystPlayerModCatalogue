package loadoutpatch.killfix;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.monsters.MonsterGroup;

/**
 * Keeps the room rewards when the monster group is already empty at reward time.
 *
 * <p>{@code MonsterGroup.haveMonstersEscaped()} loops over the monsters and returns true when
 * the loop body never executes, i.e. an <em>empty</em> group counts as "monsters escaped".
 * {@code AbstractRoom.update()} and {@code AbstractRoom.addPotionToRewards()} use
 * {@code !haveMonstersEscaped()} as the condition for handing out gold and potions, so an
 * emptied monster list silently removes those rewards after the enemies were wiped out.
 * An empty group obviously contains no escaped monster, therefore report false.
 */
@SpirePatch2(clz = MonsterGroup.class, method = "haveMonstersEscaped", paramtypez = {})
public class EmptyMonsterGroupRewardFixPatch {

    @SpirePostfixPatch
    public static boolean Postfix(boolean __result, MonsterGroup __instance) {
        try {
            if (__result && __instance.monsters != null && __instance.monsters.isEmpty()) {
                return false;
            }
        } catch (Throwable t) {
            // fall through with the original result
        }
        return __result;
    }
}
