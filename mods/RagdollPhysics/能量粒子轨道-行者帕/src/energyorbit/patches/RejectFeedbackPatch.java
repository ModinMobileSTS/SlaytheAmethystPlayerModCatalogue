package energyorbit.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import energyorbit.EnergyOrbitSystem;

/**
 * 能量不足的尝试检测。
 *
 * <p>原版只在“拖到出牌区但打不出去”时调用 {@code energyTip(cardToCheck)} 做提示，
 * 是“这次出牌尝试失败”的可靠信号。这里在它执行后用 {@code hasEnoughEnergy()}
 * 复核一次：只有确实是“费用不足”才触发粒子反馈（其它失败原因不误判）。</p>
 *
 * <p>参数用 {@code Object[] __args} 接收，避免依赖目标方法的参数名。</p>
 */
@SpirePatch2(clz = AbstractPlayer.class, method = "energyTip", paramtypez = {AbstractCard.class})
public class RejectFeedbackPatch {

    @SpirePostfixPatch
    public static void Postfix(Object[] __args) {
        AbstractCard card = (AbstractCard) __args[0];
        if (card == null) {
            return;
        }
        if (!card.hasEnoughEnergy()) {
            EnergyOrbitSystem.get().onPlayRejected();
        }
    }
}
