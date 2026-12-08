package hextechdownfall.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import hextechdownfall.PoolCandidates;
import hextechrunes.core.AbstractHextechRelic;
import hextechrunes.core.HextechPool;
import hextechrunes.core.HextechTier;
import java.util.List;

/**
 * 与 {@link PoolFallbackPatch} 保持一致：判定“下一档位是否还有东西可给”时也把补足候选算进去，
 * 否则崩坠模式下“刷新可能升档”的提示几乎不会出现。
 */
@SpirePatch2(clz = HextechPool.class, method = "getAvailableCount", paramtypez = { HextechTier.class })
public class AvailableCountFallbackPatch {

    @SpirePrefixPatch
    public static SpireReturn<Integer> prefix(HextechTier tier) {
        List<AbstractHextechRelic> candidates = PoolCandidates.eligible(tier, null);
        if (candidates == null) {
            return SpireReturn.Continue();
        }
        return SpireReturn.Return(Integer.valueOf(candidates.size()));
    }
}
