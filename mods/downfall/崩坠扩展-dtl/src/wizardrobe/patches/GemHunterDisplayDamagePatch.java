package wizardrobe.patches;

import com.evacipated.cardcrawl.modthespire.lib.ByRef;
import com.evacipated.cardcrawl.modthespire.lib.SpireInsertPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import java.util.ArrayList;
import wizardrobe.GemRules;

/**
 * Gem Hunter blight - damage shown on the card in hand.
 * <p>
 * Mirrors {@link GemHunterDamagePatch} for {@link AbstractCard#applyPowers()}, so the number displayed on the
 * card always matches the damage that will be dealt once a target is chosen.
 */
@SpirePatch2(clz = AbstractCard.class, method = "applyPowers", paramtypez = {})
public final class GemHunterDisplayDamagePatch {
    private GemHunterDisplayDamagePatch() {
    }

    @SpireInsertPatch(locator = GemHunterDamagePatch.SingleTargetLocator.class, localvars = {"tmp"})
    public static void InsertSingle(AbstractCard __instance, @ByRef float[] tmp) {
        tmp[0] = GemRules.scale(__instance, null, tmp[0]);
    }

    @SpireInsertPatch(locator = GemHunterDamagePatch.MultiTargetLocator.class, localvars = {"tmp", "i", "m"})
    public static void InsertMulti(AbstractCard __instance, float[] tmp, int i, ArrayList<AbstractMonster> m) {
        if (i >= 0 && i < tmp.length && i < m.size()) {
            tmp[i] = GemRules.scale(__instance, m.get(i), tmp[i]);
        }
    }
}
