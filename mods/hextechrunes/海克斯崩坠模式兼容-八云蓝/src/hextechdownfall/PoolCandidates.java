package hextechdownfall;

import basemod.ReflectionHacks;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import hextechrunes.core.AbstractHextechRelic;
import hextechrunes.core.HextechPool;
import hextechrunes.core.HextechTier;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 读取本体私有池数据，按“未拥有 / 未被刷新禁用 / 未被排除”过滤候选。
 * 与本体唯一的区别是不再强制职业匹配，使崩坠角色也有候选。
 */
public final class PoolCandidates {

    private PoolCandidates() {
    }

    /**
     * @return 可用候选；本体内部结构不可用时返回 null（调用方退回本体原逻辑）。
     */
    public static List<AbstractHextechRelic> eligible(HextechTier tier, Set<String> excludeIds) {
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

        List<AbstractHextechRelic> candidates = new ArrayList<AbstractHextechRelic>();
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
            candidates.add(relic);
        }
        return candidates;
    }

    public static boolean matchesPlayerClass(AbstractHextechRelic relic, AbstractPlayer player) {
        if (relic.requiredClass == null) {
            return true;
        }
        return player != null && player.chosenClass == relic.requiredClass;
    }
}
