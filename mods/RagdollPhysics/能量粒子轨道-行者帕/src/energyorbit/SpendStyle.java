package energyorbit;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * 出牌消耗能量的“表现风格”：按卡牌类型决定被消耗的粒子怎么演。
 *
 * <ul>
 *   <li>{@link #STRIKE} 攻击牌：粒子拉丝加速砸向目标（多目标时分裂成多股）；</li>
 *   <li>{@link #GUARD} 技能牌：粒子螺旋卷入体内，同时炸开一圈护盾环；</li>
 *   <li>{@link #INVOKE} 能力牌：粒子上升注入角色，形成竖直的能量柱感；</li>
 *   <li>{@link #DECAY} 诅咒 / 状态牌：粒子失去向心力、向下溃散并压暗；</li>
 *   <li>{@link #PULSE} 0 费：不消耗粒子，只从胸口推出一圈脉冲；</li>
 *   <li>{@link #GENERIC} 未知类型：向胸口坍缩吸入（保底表现）。</li>
 * </ul>
 */
public enum SpendStyle {
    /** 未知类型：向胸口坍缩。 */
    GENERIC,
    /** 攻击牌：砸向目标。 */
    STRIKE,
    /** 技能牌：螺旋入体 + 护盾环。 */
    GUARD,
    /** 能力牌：上升注入。 */
    INVOKE,
    /** 诅咒 / 状态牌：下坠溃散。 */
    DECAY,
    /** 0 费 / 免费牌：胸口脉冲。 */
    PULSE;

    /** 按卡牌类型选择表现风格。 */
    static SpendStyle forCard(AbstractCard card) {
        if (card == null || card.type == null) {
            return GENERIC;
        }
        switch (card.type) {
            case ATTACK:
                return STRIKE;
            case SKILL:
                return GUARD;
            case POWER:
                return INVOKE;
            case CURSE:
            case STATUS:
                return DECAY;
            default:
                return GENERIC;
        }
    }
}
