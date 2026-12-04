package sts.ryoikitenkai.compat.green;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ScreenShake;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;
import com.megacrit.cardcrawl.vfx.cardManip.CardFlashVfx;
import sts.ryoikitenkai.modcore.RyoikiTenkai;

import java.util.WeakHashMap;

/**
 * 猎手四张能力牌（精准、无限刀刃、工具贸易、蓄势待发）的特效登记表与播放逻辑。
 * <p>
 * 父模组的 {@code powerImpls} 表由 {@code AutoAdd} 只扫描 {@code sts.ryoikitenkai.patch} 包，
 * 扫不到本补丁的类，所以这里不依赖那张表：能力生命周期由本补丁自己的钩子驱动，按能力 ID 派发。
 * <p>
 * 所有「派生」特效（在别的特效 {@code update()} 里生成的）都必须走 {@link #queue}。
 * <p>
 * 配色取猎手的绿色系；「精准」使用原版卡面三刃聚焦的红白锐光。
 * 其造型与配色见 {@link AccuracyFx}。
 */
public final class GreenEffectRegistry {
    /** 能力 ID（与 {@code AbstractPower.ID} 完全一致，不是卡牌 ID）。 */
    public static final String ACCURACY_ID = "Accuracy";
    public static final String BLADES_ID = "Infinite Blades";
    public static final String TRADE_ID = "Tools Of The Trade";
    public static final String RETAIN_ID = "Retain Cards";

    /** 父模组设置面板里对应的卡牌 ID。 */
    public static final String ACCURACY_CARD = "Accuracy";
    public static final String BLADES_CARD = "Infinite Blades";
    public static final String TRADE_CARD = "Tools of the Trade";
    public static final String RETAIN_CARD = "Well Laid Plans";

    private static final Color GREEN = new Color(0.45f, 0.95f, 0.55f, 1.0f);
    private static final Color GREEN_BRIGHT = new Color(0.75f, 1.00f, 0.78f, 1.0f);

    private static final WeakHashMap<AbstractCreature, AccuracyFocusEffect> ACCURACY_AURAS = new WeakHashMap<>();
    private static final WeakHashMap<AbstractCreature, BladesAuraEffect> BLADES_AURAS = new WeakHashMap<>();
    private static final WeakHashMap<AbstractCreature, TradeKitEffect> TRADE_AURAS = new WeakHashMap<>();
    private static final WeakHashMap<AbstractCreature, PlanInkEffect> RETAIN_AURAS = new WeakHashMap<>();

    private GreenEffectRegistry() {
    }

    /** 能力是否由玩家开关打开（与父模组设置面板共用同一份开关）。 */
    public static boolean enabled(String cardId) {
        return RyoikiTenkai.isEnable(cardId);
    }

    static boolean isOn(String cardId) {
        return enabled(cardId);
    }

    /**
     * 安全入队：放进 {@code effectsQueue}。
     * 游戏的 {@code effectsQueue} 会在遍历 {@code effectList} 之外被结算，
     * 因此在特效的 {@code update()} 里调用它是安全的。
     */
    public static void queue(AbstractGameEffect effect) {
        if (effect != null) {
            AbstractDungeon.effectsQueue.add(effect);
        }
    }

    /**
     * 放进 {@code topLevelEffectsQueue}：渲染在手牌与底部 UI <b>之上</b>。
     * <p>
     * <b>谨慎使用</b>：它压在手牌之上，会挡住卡牌。
     * 「精准」常驻和命中走普通角色层；手牌刃光由
     * {@link AccuracyCardRenderPatch} 跟随卡牌自身渲染。
     */
    public static void queueTop(AbstractGameEffect effect) {
        if (effect != null) {
            AbstractDungeon.topLevelEffectsQueue.add(effect);
        }
    }

    static Color silent() {
        return GREEN.cpy();
    }

    static Color silentBright() {
        return GREEN_BRIGHT.cpy();
    }

    /** 能力层数；没有这个能力时按 1 处理，避免除零与空指针。 */
    static int stacksOf(AbstractCreature owner, String powerId) {
        if (owner == null || owner.powers == null) {
            return 1;
        }
        AbstractPower power = owner.getPower(powerId);
        return power == null ? 1 : Math.max(1, Math.abs(power.amount));
    }

    /** 精准实际层数；0 表示没有能力。用于开关视觉和轻微调节锐光亮度。 */
    static int stacks(AbstractCreature owner) {
        if (owner == null || owner.powers == null) {
            return 0;
        }
        AbstractPower power = owner.getPower(ACCURACY_ID);
        return power == null ? 0 : Math.max(0, Math.abs(power.amount));
    }

    /** 取无限刀刃的常驻实例（施放要用它当前的相位做交接）。 */
    static BladesAuraEffect bladesAura(AbstractCreature owner) {
        return owner == null ? null : BLADES_AURAS.get(owner);
    }

    // ---------------- 常驻光效 ----------------

    /** 精准：身侧三道红白刃光汇入一枚锐点，叠加复用实例。 */
    public static void startAccuracy(AbstractCreature owner) {
        if (owner == null || !isOn(ACCURACY_CARD)) return;
        AccuracyFocusEffect old = ACCURACY_AURAS.get(owner);
        if (old != null && !old.isDone && !old.isEnd) return;
        AccuracyFocusEffect aura = new AccuracyFocusEffect(owner);
        ACCURACY_AURAS.put(owner, aura);
        queue(aura);
    }

    public static void stopAccuracy(AbstractCreature owner) {
        if (owner == null) return;
        AccuracyFocusEffect aura = ACCURACY_AURAS.remove(owner);
        if (aura != null) aura.isEnd = true;
    }

    /** 无限刀刃：每名角色只维持一条回锋轨道。 */
    public static void startBlades(AbstractCreature owner) {
        if (owner == null || !isOn(BLADES_CARD)) return;
        BladesAuraEffect old = BLADES_AURAS.get(owner);
        if (old != null && !old.isDone && !old.isEnd) return;
        BladesAuraEffect aura = new BladesAuraEffect(owner);
        BLADES_AURAS.put(owner, aura);
        queue(aura);
    }

    public static void stopBlades(AbstractCreature owner) {
        if (owner == null) {
            return;
        }
        BladesAuraEffect aura = BLADES_AURAS.remove(owner);
        if (aura != null) {
            aura.isEnd = true;
        }
    }

    public static void startTrade(AbstractCreature owner) {
        if (owner == null || !isOn(TRADE_CARD)) {
            return;
        }
        TradeKitEffect old = TRADE_AURAS.get(owner);
        if (old != null && !old.isDone && !old.isEnd) return;
        TradeKitEffect aura = new TradeKitEffect(owner);
        TRADE_AURAS.put(owner, aura);
        queue(aura);
    }

    public static void stopTrade(AbstractCreature owner) {
        if (owner == null) {
            return;
        }
        TradeKitEffect aura = TRADE_AURAS.remove(owner);
        if (aura != null) {
            aura.isEnd = true;
        }
    }

    public static void startRetain(AbstractCreature owner) {
        if (owner == null || !isOn(RETAIN_CARD)) {
            return;
        }
        PlanInkEffect old = RETAIN_AURAS.get(owner);
        if (old != null && !old.isDone && !old.isEnd) return;
        PlanInkEffect aura = new PlanInkEffect(owner);
        RETAIN_AURAS.put(owner, aura);
        queue(aura);
    }

    public static void stopRetain(AbstractCreature owner) {
        if (owner == null) {
            return;
        }
        PlanInkEffect aura = RETAIN_AURAS.remove(owner);
        if (aura != null) {
            aura.isEnd = true;
        }
    }

    // ---------------- 施放 ----------------

    /** 先在身侧校准；小刀进入瞄准状态后在目标上显形。 */
    public static void castAccuracy(AbstractCreature owner, AbstractCard card) {
        if (owner == null || !isOn(ACCURACY_CARD)) return;
        if (card != null) queue(new CardFlashVfx(card, AccuracyFx.CRIMSON, false));
        queue(new AccuracyPrimeEffect(owner));
    }

    /** 出牌只画开轨笔锋；实体刃由能力常驻负责。 */
    public static void castInfiniteBlades(AbstractCreature owner, AbstractCard card) {
        if (owner != null && isOn(BLADES_CARD)) queue(new BladesSummonEffect(owner));
    }

    /** 首次施加时由能力钩子开匣，叠加则重新展开同一匣。 */
    public static void castToolsOfTheTrade(AbstractCreature owner, AbstractCard card) {
        if (owner == null || !isOn(TRADE_CARD)) {
            return;
        }
        if (owner.hasPower(TRADE_ID)) {
            startTrade(owner);
            TRADE_AURAS.get(owner).reopen();
        }
    }

    /** 计划妥当：首次施加时落笔，叠加时复用同一支羽毛笔。 */
    public static void castRetainCards(AbstractCreature owner, AbstractCard card) {
        if (owner == null || !isOn(RETAIN_CARD)) {
            return;
        }
        if (card != null) queue(new CardFlashVfx(card, PlanInkEffect.INK, false));
        if (owner.hasPower(RETAIN_ID)) {
            startRetain(owner);
            RETAIN_AURAS.get(owner).rewrite();
        }
    }

    // ---------------- 触发 ----------------

    static void aim(AbstractCreature owner, AbstractCreature target) {
        if (target != null) startAccuracy(owner);
        AccuracyFocusEffect aura = ACCURACY_AURAS.get(owner);
        if (aura != null && !aura.isDone && !aura.isEnd) aura.aim(target);
    }

    /** 回合开始获得小刀：整排刀亮一档（无限刀刃）。 */
    public static void bladeGained(AbstractCreature owner) {
        if (owner == null || !isOn(BLADES_CARD)) {
            return;
        }
        BladesAuraEffect aura = BLADES_AURAS.get(owner);
        if (aura != null) {
            aura.pulse();
        }
    }

    /** 回合开始时换取下一件工具。 */
    public static void toolsUpkeep(AbstractCreature owner) {
        if (owner == null || !isOn(TRADE_CARD)) {
            return;
        }
        startTrade(owner);
        TRADE_AURAS.get(owner).pulse();
    }

    /** 回合末保留卡牌：一张卡影被轻轻推到身侧。 */
    public static void retainTurn(AbstractCreature owner) {
        if (owner == null || !isOn(RETAIN_CARD)) {
            return;
        }
        startRetain(owner);
        RETAIN_AURAS.get(owner).pulse();
    }

    // ---------------- 驱动 ----------------

    /** 能力刚被施加时启动常驻特效。 */
    public static void onPowerApplied(AbstractPower power) {
        if (power == null || power.owner == null) {
            return;
        }
        if (ACCURACY_ID.equals(power.ID)) {
            startAccuracy(power.owner);
        } else if (BLADES_ID.equals(power.ID)) {
            startBlades(power.owner);
        } else if (TRADE_ID.equals(power.ID)) {
            startTrade(power.owner);
        } else if (RETAIN_ID.equals(power.ID)) {
            startRetain(power.owner);
        }
    }

    /** 能力被移除 / 生物死亡时停掉常驻特效。 */
    public static void onPowerRemoved(AbstractPower power) {
        if (power == null || power.owner == null) {
            return;
        }
        if (ACCURACY_ID.equals(power.ID)) {
            stopAccuracy(power.owner);
        } else if (BLADES_ID.equals(power.ID)) {
            stopBlades(power.owner);
        } else if (TRADE_ID.equals(power.ID)) {
            stopTrade(power.owner);
        } else if (RETAIN_ID.equals(power.ID)) {
            stopRetain(power.owner);
        }
    }
}
