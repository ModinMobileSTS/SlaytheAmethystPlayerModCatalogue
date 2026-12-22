package giantheadpatch.triad;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.CardLibrary;

import java.util.List;

/**
 * bigheadmod 卡牌「三生万物」(gianthead:Triad_Creates_All) 的副本生成辅助类。
 *
 * 原实现中 use() 里调用 CardLibrary.getCopy(card.cardID)，该调用在
 * CardLibrary.getCard(key) 为 null 时直接抛 NullPointerException。
 * 有些模组的卡牌只作为战斗内临时牌存在、从未通过 BaseMod.addCard 注册进 CardLibrary，
 * 例如 Downfall 的遗物「宝石枪」(Guardian:GemstoneGun) 在战斗开始时生成的
 * guardian:GemstoneGunCard（GuardianMod.receiveEditCards 未注册它）。
 * 只要「三生万物」拿到这类卡牌（抽牌堆/弃牌堆/消耗堆中），游戏就会崩溃。
 *
 * 修复思路：不再依赖卡牌库，直接复制牌堆里的实体卡牌对象。
 */
public final class TriadCopyHelper {

    /** 插入补丁会在调用 CardLibrary.getCopy 之前记录当前循环到的那张实体卡牌。 */
    private static final ThreadLocal<AbstractCard> CURRENT = new ThreadLocal<AbstractCard>();

    private TriadCopyHelper() {
    }

    public static void record(AbstractCard card) {
        if (card == null) {
            CURRENT.remove();
        } else {
            CURRENT.set(card);
        }
    }

    /** 供 ExprEditor 替换 CardLibrary.getCopy(String) 使用。 */
    public static AbstractCard copyOf(String cardID) {
        AbstractCard source = CURRENT.get();
        CURRENT.remove();
        if (source == null || !equalsId(source.cardID, cardID)) {
            source = findLiveCard(cardID);
        }
        return copyOf(source);
    }

    /** 复制一张实体卡牌，尽量保留其升级次数、耗能、misc 等战斗内状态。 */
    public static AbstractCard copyOf(AbstractCard card) {
        if (card == null) {
            return null;
        }
        AbstractCard copy = null;
        try {
            copy = card.makeStatEquivalentCopy();
        } catch (Throwable t) {
            copy = null;
        }
        if (copy == null) {
            try {
                copy = card.makeCopy();
            } catch (Throwable t) {
                copy = null;
            }
            if (copy != null && card.upgraded) {
                try {
                    copy.upgrade();
                } catch (Throwable t) {
                    // 升级失败时保持基础牌面，不影响打出
                }
            }
        }
        if (copy == null) {
            AbstractCard template = CardLibrary.getCard(card.cardID);
            if (template != null) {
                try {
                    copy = template.makeCopy();
                } catch (Throwable t) {
                    copy = null;
                }
                if (copy != null && card.upgraded) {
                    try {
                        copy.upgrade();
                    } catch (Throwable t) {
                        // 升级失败时保持基础牌面，不影响打出
                    }
                }
            }
        }
        if (copy != null) {
            copy.cost = card.cost;
            copy.costForTurn = card.cost;
            copy.upgraded = card.upgraded;
            copy.timesUpgraded = card.timesUpgraded;
            copy.freeToPlayOnce = false;
        }
        return copy;
    }

    private static boolean equalsId(String a, String b) {
        return a == null ? b == null : a.equals(b);
    }

    /** 兜底：如果插入补丁没能记录到当前卡牌，就按 cardID 在玩家的牌堆里找实体卡牌。 */
    private static AbstractCard findLiveCard(String cardID) {
        if (cardID == null) {
            return null;
        }
        AbstractPlayer p = AbstractDungeon.player;
        if (p == null) {
            return null;
        }
        AbstractCard found = findByID(p.drawPile.group, cardID);
        if (found == null) {
            found = findByID(p.discardPile.group, cardID);
        }
        if (found == null) {
            found = findByID(p.exhaustPile.group, cardID);
        }
        if (found == null) {
            found = findByID(p.hand.group, cardID);
        }
        if (found == null) {
            found = findByID(p.limbo.group, cardID);
        }
        return found;
    }

    private static AbstractCard findByID(List<AbstractCard> cards, String cardID) {
        if (cards == null) {
            return null;
        }
        for (int i = 0; i < cards.size(); i++) {
            AbstractCard c = cards.get(i);
            if (c != null && equalsId(c.cardID, cardID)) {
                return c;
            }
        }
        return null;
    }
}
