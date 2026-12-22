package timeflowdoublepatch;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import java.util.IdentityHashMap;
import outerwildsmod.campfire.CampfireMeditationEffect;
import outerwildsmod.relics.NomaiStatue;

/**
 * 火堆「冥想」直接给挪麦雕像的 counter 加 11（不走 addCounter）。
 * 在 update() 前后读取 counter 的差值，把这份增量再叠加一次，使 11 变成 22。
 * 只有本期真的发生了冥想（counter 有增加）时才叠加，取消等路径不会误触发。
 */
@SpirePatch2(
    cls = "outerwildsmod.campfire.CampfireMeditationEffect",
    method = "update",
    paramtypez = {}
)
public final class CampfireMeditationDoublePatch {
    private static final IdentityHashMap<CampfireMeditationEffect, Integer> counterBefore = new IdentityHashMap<>();

    private CampfireMeditationDoublePatch() {
    }

    @SpirePrefixPatch
    public static void Prefix(CampfireMeditationEffect __instance) {
        NomaiStatue statue = findStatue();
        if (statue != null) {
            counterBefore.put(__instance, statue.counter);
        }
    }

    @SpirePostfixPatch
    public static void Postfix(CampfireMeditationEffect __instance) {
        Integer before = counterBefore.remove(__instance);
        if (before == null) {
            return;
        }
        NomaiStatue statue = findStatue();
        if (statue == null) {
            return;
        }
        int gained = statue.counter - before;
        if (gained <= 0) {
            return;
        }
        statue.counter = Math.min(22, statue.counter + gained);
        if (statue.counter >= 22) {
            statue.beginLongPulse();
        }
    }

    private static NomaiStatue findStatue() {
        if (AbstractDungeon.player == null) {
            return null;
        }
        for (AbstractRelic relic : AbstractDungeon.player.relics) {
            if (relic instanceof NomaiStatue) {
                return (NomaiStatue) relic;
            }
        }
        return null;
    }
}
