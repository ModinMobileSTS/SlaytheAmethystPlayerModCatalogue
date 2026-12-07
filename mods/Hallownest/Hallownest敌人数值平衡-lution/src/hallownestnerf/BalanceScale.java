package hallownestnerf;

import basemod.ReflectionHacks;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * 参照原版各章敌人数值设定的上限表。
 *
 * 上限只用于"兜底"：只有明显超出原版同章同类型敌人范围的数值才会被压回上限，
 * 正常设计的敌人不受影响。
 *
 * 原版参照值：
 *  - 一层普通敌人生命 10~54，精英 82~111，Boss 140~250，单击最高约 20；
 *    一次获得的格挡最高约 6（颚虫撞击 5~6），一层没有任何金属化/甲板护甲敌人。
 *  - 二层普通敌人生命 40~114，精英 165~180，Boss 282~420，单击最高约 30。
 *  - 三层普通敌人生命 48~300，精英 185~500，Boss 300~456，单击最高约 45。
 */
public final class BalanceScale {

    public static final int TIER_NONE = 0;
    public static final int TIER_GREENPATH = 1;
    public static final int TIER_CITY_OF_TEARS = 2;
    public static final int TIER_KINGDOMS_EDGE = 3;

    private static final String PREFIX = "Hallownest:";

    private BalanceScale() {
    }

    /** 当前战斗所在章节（只识别 Hallownest 自己的三个章节）。 */
    public static int currentTier() {
        String id = AbstractDungeon.id;
        if ("Hallownest:Greenpath".equals(id)) {
            return TIER_GREENPATH;
        }
        if ("Hallownest:CityofTears".equals(id)) {
            return TIER_CITY_OF_TEARS;
        }
        if ("Hallownest:KingdomsEdge".equals(id)) {
            return TIER_KINGDOMS_EDGE;
        }
        return TIER_NONE;
    }

    public static boolean isHallownestMonster(AbstractMonster monster) {
        return monster != null && monster.id != null && monster.id.startsWith(PREFIX);
    }

    public static int hpCap(int tier, AbstractMonster.EnemyType type) {
        boolean boss = type == AbstractMonster.EnemyType.BOSS;
        boolean elite = type == AbstractMonster.EnemyType.ELITE;
        switch (tier) {
            case TIER_GREENPATH:
                return boss ? 250 : (elite ? 115 : 65);
            case TIER_CITY_OF_TEARS:
                return boss ? 380 : (elite ? 180 : 125);
            case TIER_KINGDOMS_EDGE:
                return boss ? 500 : (elite ? 290 : 190);
            default:
                return Integer.MAX_VALUE;
        }
    }

    public static int damageCap(int tier) {
        switch (tier) {
            case TIER_GREENPATH:
                return 20;
            case TIER_CITY_OF_TEARS:
                return 30;
            case TIER_KINGDOMS_EDGE:
                return 45;
            default:
                return Integer.MAX_VALUE;
        }
    }

    /**
     * 单次获得的格挡上限。只对第一层普通敌人兜底：
     * 玩家此时只有初始卡组，每回合输出通常 10~15 点，超过 8 点格挡就等于白打一回合。
     * 精英与 Boss 已有各自的明确数值，不再额外压制。
     */
    public static int blockCap(int tier, AbstractMonster.EnemyType type) {
        if (tier == TIER_GREENPATH && type == AbstractMonster.EnemyType.NORMAL) {
            return 8;
        }
        return Integer.MAX_VALUE;
    }

    /** 把超出上限的生命值压回上限。 */
    public static void clampHp(AbstractMonster monster) {
        int tier = currentTier();
        if (tier == TIER_NONE || !isHallownestMonster(monster)) {
            return;
        }
        int cap = hpCap(tier, monster.type);
        if (monster.maxHealth > cap) {
            monster.maxHealth = cap;
        }
        if (monster.currentHealth > cap) {
            monster.currentHealth = cap;
        }
    }

    /** 把超出上限的单段攻击伤害压回上限（每回合掷出意图前执行，显示与结算一致）。 */
    public static void clampDamage(AbstractMonster monster) {
        int tier = currentTier();
        if (tier == TIER_NONE || !isHallownestMonster(monster)) {
            return;
        }
        int cap = damageCap(tier);
        for (int i = 0; i < monster.damage.size(); i++) {
            DamageInfo info = monster.damage.get(i);
            if (info == null) {
                continue;
            }
            Integer base = ReflectionHacks.getPrivate(info, DamageInfo.class, "base");
            if (base != null && base.intValue() > cap) {
                ReflectionHacks.setPrivate(info, DamageInfo.class, "base", Integer.valueOf(cap));
                ReflectionHacks.setPrivate(info, DamageInfo.class, "output", Integer.valueOf(cap));
            }
        }
    }

    /** 把 Hallownest 敌人在第一层获得的格挡压回上限（作用于 GainBlockAction，显示实际生效值）。 */
    public static void clampBlockGain(AbstractGameAction action) {
        if (action == null || !(action.target instanceof AbstractMonster)) {
            return;
        }
        int tier = currentTier();
        if (tier == TIER_NONE) {
            return;
        }
        AbstractMonster monster = (AbstractMonster) action.target;
        if (!isHallownestMonster(monster)) {
            return;
        }
        int cap = blockCap(tier, monster.type);
        if (action.amount > cap) {
            action.amount = cap;
        }
    }
}
