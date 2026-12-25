package energyorbit;

import com.megacrit.cardcrawl.cards.AbstractCard;

/**
 * 牌型签名特效的**统一触发闸门**：去重后转交给 {@link SpendFlavorFx}。
 *
 * <p>为什么需要它：牌是否被打出有两个可挂的点——</p>
 * <ol>
 *   <li>{@code AbstractPlayer.useCard(card, monster, energyOnUse)}（能量检测用的那个点）；</li>
 *   <li>{@code UseCardAction(AbstractCard, AbstractCreature)} 的构造器（原版 {@code useCard}
 *       内部确实会 new 这个 action，因此只要牌真的打出就必然执行）。</li>
 * </ol>
 *
 * <p>两个点同时挂可以保证“无论哪个点在当前版本/补丁环境下真正生效，都能触发”，
 * 代价是同一张牌可能被触发两次，所以这里用 {@code nanoTime} 做 0.9 秒窗口的同一实例去重。
 * 不同牌是不同实例，同一张牌被回到手牌再打一次通常也间隔数秒，不会被误吞。</p>
 */
public final class FlavorTrigger {

    /** 去重窗口（纳秒）。 */
    private static final long DEDUPE_NANOS = 900000000L;

    private static AbstractCard lastCard = null;
    private static long lastNanos = -DEDUPE_NANOS * 2L;

    private FlavorTrigger() {
    }

    /** 任意触发点调用；重复触发会被吞掉。 */
    public static void fire(AbstractCard card) {
        if (card == null) {
            return;
        }
        long now = System.nanoTime();
        if (card == lastCard && now - lastNanos < DEDUPE_NANOS) {
            return;
        }
        lastCard = card;
        lastNanos = now;
        SpendFlavorFx.onCardPlayed(card);
    }

    /** 退出战斗/重开时清空，避免跨战斗误吞第一张牌。 */
    public static void reset() {
        lastCard = null;
        lastNanos = -DEDUPE_NANOS * 2L;
    }
}
