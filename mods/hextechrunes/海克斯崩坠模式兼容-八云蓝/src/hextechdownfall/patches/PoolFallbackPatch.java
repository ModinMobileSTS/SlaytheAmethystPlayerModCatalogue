package hextechdownfall.patches;

import basemod.ReflectionHacks;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import hextechrunes.core.AbstractHextechRelic;
import hextechrunes.core.HextechPool;
import hextechrunes.core.HextechTier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * 抽取海克斯时优先给出通用海克斯（或本职业专属），候选不足时用其它职业的海克斯补足。
 *
 * 崩坠模式的角色（守护者、史莱姆、六角幽魂等）不属于原版四职业，原模组会把所有
 * requiredClass 不为空的海克斯全部过滤掉，导致某一档位候选不足 3 个、甚至为空，
 * 选择界面无法正常给出 3 选 1。这里保留“优先匹配”的顺序，仅在不够时补足。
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
        if (player == null || tier == null) {
            return null;
        }
        Map<HextechTier, List<AbstractHextechRelic>> pools =
                ReflectionHacks.getPrivateStatic(HextechPool.class, "POOLS");
        if (pools == null) {
            return null;
        }
        List<AbstractHextechRelic> pool = pools.get(tier);
        if (pool == null) {
            return null;
        }
        Set<String> banishedIds = ReflectionHacks.getPrivateStatic(HextechPool.class, "BANISHED_IDS");

        List<AbstractHextechRelic> preferred = new ArrayList<AbstractHextechRelic>();
        List<AbstractHextechRelic> others = new ArrayList<AbstractHextechRelic>();
        for (AbstractHextechRelic relic : pool) {
            if (relic == null) {
                continue;
            }
            if (player.hasRelic(relic.relicId)) {
                continue;
            }
            if (banishedIds != null && banishedIds.contains(relic.relicId)) {
                continue;
            }
            if (excludeIds != null && excludeIds.contains(relic.relicId)) {
                continue;
            }
            if (relic.requiredClass == null || relic.requiredClass == player.chosenClass) {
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
