package wizardrobe.powers;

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
        description = "受到的伤害减免50%。每个敌方回合结束时减少1层。";
    }

    @Override public void atEndOfRound() {
        addToBot(new wizardrobe.actions.LocalGemificationAction(owner, true));
    }

    public static int settle(AbstractMonster target, DamageInfo info, int damage) {
        if (damage <= 0 || target == null || info == null || GemRules.isNetworkPlayer(target)) return damage;
        AbstractPower power = target.getPower(POWER_ID);
        if (power == null || power.amount <= 0) return damage;
        return damage / 2;
    }
}
