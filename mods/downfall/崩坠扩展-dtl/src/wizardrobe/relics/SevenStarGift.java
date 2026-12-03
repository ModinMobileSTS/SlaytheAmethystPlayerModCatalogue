package wizardrobe.relics;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import guardian.patches.AbstractCardEnum;
import wizardrobe.WizardRobeMod;

/** Seven-Star Gift: the Knowledge Base behaviour restricted to Guardian cards. */
public final class SevenStarGift extends KnowledgeBase {
    public static final String ID = WizardRobeMod.makeID("SevenStarGift");

    public SevenStarGift() {
        super(ID, "images/relics/astrolabe.png", "images/relics/outline/astrolabe.png");
    }

    @Override
    public AbstractRelic makeCopy() {
        return new SevenStarGift();
    }

    @Override
    protected long rewardSeedSalt() {
        return 8189679269788631101L;
    }

    @Override
    protected boolean isRewardCard(AbstractCard card) {
        if (card == null || card.color != AbstractCardEnum.GUARDIAN) {
            return false;
        }
        boolean rightType = card.type == AbstractCard.CardType.ATTACK || card.type == AbstractCard.CardType.SKILL || card.type == AbstractCard.CardType.POWER;
        boolean rightRarity = card.rarity == AbstractCard.CardRarity.COMMON || card.rarity == AbstractCard.CardRarity.UNCOMMON || card.rarity == AbstractCard.CardRarity.RARE;
        return rightType && rightRarity;
    }
}
