package energyorbit.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import energyorbit.EnergyOrbitSystem;
import energyorbit.FlavorTrigger;

/**
 * 打牌能量消耗检测 + 牌型签名特效触发。
 *
 * <p>原版在 {@code AbstractPlayer.useCard(card, monster, energyOnUse)} 的末尾执行
 * {@code this.energy.use(c.costForTurn)} 扣费，因此在这段逻辑前后各读一次能量即可拿到
 * 真实的“使用前后能量差值”（包括 X 费牌一次清空全部能量、以及各种减费/免费情况）。</p>
 *
 * <p>Prefix 里额外把卡牌类型与目标位置快照交给系统：类型决定消耗表现，
 * 目标位置用于攻击牌砸点（多目标时分裂成多股）；同时经 {@link FlavorTrigger}
 * 触发牌型签名特效（另有 {@code CardUseActionPatch} 作为兜底触发点）。</p>
 */
@SpirePatch2(clz = AbstractPlayer.class, method = "useCard",
        paramtypez = {AbstractCard.class, AbstractMonster.class, int.class})
public class CardEnergyUsePatch {

    @SpirePrefixPatch
    public static void Prefix(Object[] __args) {
        AbstractCard card = __args != null && __args.length > 0 ? (AbstractCard) __args[0] : null;
        AbstractMonster target = __args != null && __args.length > 1 ? (AbstractMonster) __args[1] : null;
        EnergyOrbitSystem.get().beginCardUse(card, target);
        FlavorTrigger.fire(card);
    }

    @SpirePostfixPatch
    public static void Postfix() {
        EnergyOrbitSystem.get().reportEnergyAfterCard();
    }
}
