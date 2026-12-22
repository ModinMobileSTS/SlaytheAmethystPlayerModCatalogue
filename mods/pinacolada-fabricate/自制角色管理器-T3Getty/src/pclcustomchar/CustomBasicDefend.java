package pclcustomchar;

import basemod.abstracts.CustomCard;
import com.badlogic.gdx.graphics.Texture;
import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/*
 * Basic skill of a player-made character's card color. Card art is Fabricate's generic card art.
 */
public class CustomBasicDefend extends CustomCard {
    public static final String IMG = "images/pcl/cards/QuestionMark.png";

    public CustomBasicDefend(AbstractCard.CardColor color, String id) {
        super(id, nameOf(id), IMG, 1, descriptionOf(id), AbstractCard.CardType.SKILL, color, AbstractCard.CardRarity.COMMON, AbstractCard.CardTarget.SELF);
        this.baseBlock = this.block = 5;
        this.tags.add(AbstractCard.CardTags.STARTER_DEFEND);
    }

    protected static CardStrings stringsOf(String id) {
        return CardCrawlGame.languagePack.getCardStrings(id);
    }

    protected static String nameOf(String id) {
        CardStrings strings = stringsOf(id);
        if (strings != null && strings.NAME != null && !strings.NAME.isEmpty()) {
            return strings.NAME;
        }
        return CCText.pick("防御", "Defend");
    }

    protected static String descriptionOf(String id) {
        CardStrings strings = stringsOf(id);
        if (strings != null && strings.DESCRIPTION != null && !strings.DESCRIPTION.isEmpty()) {
            return strings.DESCRIPTION;
        }
        return CCText.pick("获得 !B! 点格挡。", "Gain !B! Block.");
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        this.addToBot(new GainBlockAction(p, p, this.block));
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            this.upgradeName();
            this.upgradeBlock(3);
            this.initializeDescription();
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new CustomBasicDefend(this.color, this.cardID);
    }

    @Override
    protected Texture getPortraitImage() {
        return this.portrait != null ? this.portrait.getTexture() : null;
    }
}
