package spicyshoptweaks;

import SpicyShops.cardMods.BlockCMod;
import SpicyShops.cardMods.JunkCMod;
import SpicyShops.cardMods.MagicCMod;
import SpicyShops.cardMods.StrongCMod;

import basemod.abstracts.AbstractCardModifier;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.Settings;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * 处理“没有文字说明”的词缀：
 * 记录 BlockCMod / StrongCMod / MagicCMod 实际对卡牌做了什么，
 * 再据此为卡牌描述补一行说明。
 */
public final class CardTweaks {

    private static final Map<AbstractCard, Integer> BLOCK_BONUS =
            Collections.synchronizedMap(new WeakHashMap<AbstractCard, Integer>());
    private static final Map<AbstractCard, Integer> DAMAGE_BONUS =
            Collections.synchronizedMap(new WeakHashMap<AbstractCard, Integer>());
    private static final Map<AbstractCard, Boolean> MAGIC_REDUCED =
            Collections.synchronizedMap(new WeakHashMap<AbstractCard, Boolean>());

    /** onInitialApplication 的前置/后置补丁之间传递“改动前的数值” */
    private static int beforeValue = 0;

    private CardTweaks() {
    }

    public static void captureBlockBefore(AbstractCard card) {
        beforeValue = card.baseBlock;
    }

    public static void captureBlockAfter(AbstractCard card) {
        BLOCK_BONUS.put(card, card.baseBlock - beforeValue);
    }

    public static void captureDamageBefore(AbstractCard card) {
        beforeValue = card.baseDamage;
    }

    public static void captureDamageAfter(AbstractCard card) {
        DAMAGE_BONUS.put(card, card.baseDamage - beforeValue);
    }

    public static void captureMagicBefore(AbstractCard card) {
        beforeValue = card.baseMagicNumber;
    }

    public static void captureMagicAfter(AbstractCard card) {
        MAGIC_REDUCED.put(card, card.baseMagicNumber < beforeValue);
    }

    /** 该卡被“格挡”词缀实际增加了多少格挡 */
    public static int blockBonus(AbstractCard card) {
        Integer recorded = BLOCK_BONUS.get(card);
        if (recorded != null) {
            return recorded;
        }
        return 2 * Math.max(card.cost, 1);
    }

    /** 该卡被“力量”词缀实际增加了多少伤害 */
    public static int damageBonus(AbstractCard card) {
        Integer recorded = DAMAGE_BONUS.get(card);
        if (recorded != null) {
            return recorded;
        }
        return 3 * Math.max(card.cost, 1);
    }

    /** 魔术数字是被减半（升级会降低魔术数字的卡）而不是翻倍 */
    public static boolean magicReduced(AbstractCard card) {
        Boolean recorded = MAGIC_REDUCED.get(card);
        return recorded != null && recorded;
    }

    private static boolean isChinese() {
        return Settings.language == Settings.GameLanguage.ZHS;
    }

    /**
     * 需要补充说明的词缀返回一行文本，其余（本来就有说明的）返回 null。
     */
    public static String extraDescription(AbstractCardModifier modifier, AbstractCard card) {
        boolean zh = isChinese();
        if (modifier instanceof BlockCMod) {
            return (zh ? "格挡 +" : "Block +") + blockBonus(card);
        }
        if (modifier instanceof StrongCMod) {
            return (zh ? "伤害 +" : "Damage +") + damageBonus(card);
        }
        if (modifier instanceof MagicCMod) {
            if (magicReduced(card)) {
                return zh ? "魔术数字减半" : "Magic Number halved";
            }
            return zh ? "魔术数字翻倍" : "Magic Number doubled";
        }
        if (modifier instanceof JunkCMod) {
            return zh ? "费用 +1" : "Cost +1";
        }
        return null;
    }
}
