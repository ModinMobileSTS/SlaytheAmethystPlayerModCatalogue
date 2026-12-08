package hextechdownfall.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import hextechdownfall.PoolCandidates;
import hextechrunes.core.AbstractHextechRelic;
import hextechrunes.core.HextechPool;
import hextechrunes.core.HextechTier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * 抽取海克斯时优先给出通用海克斯（或本职业专属），候选不足时用其它职业的海克斯补足。
 *
 * 崩坠模式的角色（守护者、史莱姆、六角幽魂等）不属于原版四职业，本体原本会把所有
 * requiredClass 不为空的海克斯过滤掉，导致候选不足 3 个甚至为空、界面直接不弹。
 * 这里保留“优先匹配”的顺序，仅在不够时补足，因此四职业原版模式的中签倾向基本不变。
 */
@SpirePatch2(clz = HextechPool.class, method = "rollOptions", paramtypez = { HextechTier.class, int.class, Set.class })
public class PoolFallbackPatch {

    @SpirePrefixPatch
    public static SpireReturn<List<AbstractHextechRelic>> prefix(HextechTier tier, int count, Set<String> excludeIds) {
        List<AbstractHextechRelic> options = buildOptions(tier, count, excludeIds);
        if (options == null) {
            return SpireReturn.Continue();
        }
        return SpireReturn.Return(options);
    }

    private static List<AbstractHextechRelic> buildOptions(HextechTier tier, int count, Set<String> excludeIds) {
        AbstractPlayer player = AbstractDungeon.player;
        List<AbstractHextechRelic> candidates = PoolCandidates.eligible(tier, excludeIds);
        if (candidates == null || player == null) {
            return null;
        }

        List<AbstractHextechRelic> preferred = new ArrayList<AbstractHextechRelic>();
        List<AbstractHextechRelic> others = new ArrayList<AbstractHextechRelic>();
        for (AbstractHextechRelic relic : candidates) {
            if (PoolCandidates.matchesPlayerClass(relic, player)) {
                preferred.add(relic);
            } else {
                others.add(relic);
            }
        }

        Random rng = new Random(AbstractDungeon.miscRng.randomLong());
        Collections.shuffle(preferred, rng);
        Collections.shuffle(others, rng);

        int target = Math.max(0, count);
        List<AbstractHextechRelic> chosen = new ArrayList<AbstractHextechRelic>();
        for (AbstractHextechRelic relic : preferred) {
            if (chosen.size() >= target) {
                break;
            }
            chosen.add(relic);
        }
        for (AbstractHextechRelic relic : others) {
            if (chosen.size() >= target) {
                break;
            }
            chosen.add(relic);
        }

        List<AbstractHextechRelic> result = new ArrayList<AbstractHextechRelic>();
        for (AbstractHextechRelic relic : chosen) {
            result.add((AbstractHextechRelic) relic.makeCopy());
        }
        return result;
    }
}
