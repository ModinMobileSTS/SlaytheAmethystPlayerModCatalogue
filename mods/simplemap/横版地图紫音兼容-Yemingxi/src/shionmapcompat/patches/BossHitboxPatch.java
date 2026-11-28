package shionmapcompat.patches;

import com.evacipated.cardcrawl.modthespire.lib.LineFinder;
import com.evacipated.cardcrawl.modthespire.lib.Matcher;
import com.evacipated.cardcrawl.modthespire.lib.SpireInsertLocator;
import com.evacipated.cardcrawl.modthespire.lib.SpireInsertPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.patcher.PatchingException;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.map.DungeonMap;
import javassist.CannotCompileException;
import javassist.CtBehavior;
import shionmapcompat.ShionMapCompat;

/**
 * Shion moves {@code DungeonMap.bossHb} to its own projected boss position inside
 * {@code DungeonMap.update()}, so the drawn boss icon is not covered by the clickable area. This
 * restores the hitbox (and its hover state) right before the vanilla boss room click check runs.
 */
@SpirePatch2(clz = DungeonMap.class, method = "update", paramtypez = {})
public class BossHitboxPatch {
    @SpireInsertPatch(locator = Locator.class)
    public static void alignBossHitbox(DungeonMap __instance) {
        ShionMapCompat.alignBossHitbox(__instance);
    }

    public static class Locator extends SpireInsertLocator {
        @Override
        public int[] Locate(CtBehavior ctMethodToPatch) throws CannotCompileException, PatchingException {
            Matcher matcher = new Matcher.MethodCallMatcher(AbstractDungeon.class, "getCurrRoom");
            return LineFinder.findInOrder(ctMethodToPatch, matcher);
        }
    }
}
