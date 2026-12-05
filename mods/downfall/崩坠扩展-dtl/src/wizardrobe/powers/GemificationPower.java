package wizardrobe.powers;

import com.evacipated.cardcrawl.mod.stslib.damagemods.DamageModifierManager;
import com.megacrit.cardcrawl.actions.common.ReducePowerAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.AbstractPower;
import wizardrobe.GemRules;

/** Reduction deliberately lives at actual damage settlement, not atDamageFinalReceive. */
public final class GemificationPower extends AbstractPower {
    public static final String POWER_ID = "wizardrobe:GemificationPower";

    public GemificationPower(AbstractCreature owner, int amount) {
        this.ID = POWER_ID;
        this.name = "宝石化";
        this.owner = owner;
        this.amount = amount;
        this.type = PowerType.BUFF;
        this.isTurnBased = true;
        loadRegion("intangible");
        updateDescription();
    }

    @Override public void updateDescription() {
        description = "受到的伤害减免50%；造成伤害的牌每镶嵌一颗宝石，此减免降低10%，最低降至0%。每个敌方回合结束时减少1层。";
    }

    @Override public void atEndOfRound() {
        addToBot(new ReducePowerAction(owner, owner, POWER_ID, 1));
    }

    public static int settle(AbstractMonster target, DamageInfo info, int damage) {
        if (damage <= 0 || target == null || info == null || GemRules.isNetworkPlayer(target)) return damage;
        AbstractPower power = target.getPower(POWER_ID);
        if (power == null || power.amount <= 0) return damage;
        Object source = DamageModifierManager.getInstigator(info);
        int gems = source instanceof AbstractCard ? Math.min(5, GemRules.gemCount((AbstractCard) source)) : 0;
        // Integer arithmetic preserves floor rounding without floating point drift or overflow.
        return (int) ((long) damage * (5 + gems) / 10L);
    }
}
