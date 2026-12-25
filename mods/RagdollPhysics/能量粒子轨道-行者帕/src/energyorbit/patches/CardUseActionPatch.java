package energyorbit.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.actions.utility.UseCardAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.AbstractCreature;
import energyorbit.FlavorTrigger;

/**
 * 牌型签名特效的**兜底触发点**。
 *
 * <p>原版 {@code AbstractPlayer.useCard(...)} 内部一定会执行
 * {@code addToBottom(new UseCardAction(c, monster))}，所以这个构造器是“牌确实被打出”
 * 的最可靠信号：任何打牌路径（手牌拖放、键盘选牌、自动打牌、事件迫使出牌）都会经过它。</p>
 *
 * <p>只挂双参构造器（{@code UseCardAction(AbstractCard)} 内部会委托给双参版本），
 * 避免同一张牌被重复构造触发两次；即使两处都触发，{@link FlavorTrigger} 也会去重。</p>
 */
@SpirePatch2(clz = UseCardAction.class, method = "<ctor>",
        paramtypez = {AbstractCard.class, AbstractCreature.class})
public class CardUseActionPatch {

    @SpirePrefixPatch
    public static void Prefix(Object[] __args) {
        AbstractCard card = __args != null && __args.length > 0 ? (AbstractCard) __args[0] : null;
        FlavorTrigger.fire(card);
    }
}
