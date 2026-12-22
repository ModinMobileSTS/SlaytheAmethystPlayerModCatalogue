package pclcustomchar;

import basemod.abstracts.CustomCard;
import com.badlogic.gdx.graphics.Texture;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.DamageAction;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/*
 * Basic attack of a player-made character's card color. Card art is Fabricate's generic card art.
 */
public class CustomBasicAttack extends CustomCard {
    public static final String IMG = "images/pcl/cards/QuestionMark.png";

    public CustomBasicAttack(AbstractCard.CardColor color, String id) {
        super(id, nameOf(id), IMG, 1, descriptionOf(id), AbstractCard.CardType.ATTACK, color, AbstractCard.CardRarity.COMMON, AbstractCard.CardTarget.ENEMY);
        this.baseDamage = this.damage = 6;
        this.tags.add(AbstractCard.CardTags.STRIKE);
        this.tags.add(AbstractCard.CardTags.STARTER_STRIKE);
    }

    protected static CardStrings stringsOf(String id) {
        return CardCrawlGame.languagePack.getCardStrings(id);
    }

    protected static String nameOf(String id) {
        CardStrings strings = stringsOf(id);
        if (strings != null && strings.NAME != null && !strings.NAME.isEmpty()) {
            return strings.NAME;
        }
        return CCText.pick("打击", "Strike");
    }

    protected static String descriptionOf(String id) {
        CardStrings strings = stringsOf(id);
        if (strings != null && strings.DESCRIPTION != null && !strings.DESCRIPTION.isEmpty()) {
            return strings.DESCRIPTION;
        }
        return CCText.pick("造成 !D! 点伤害。", "Deal !D! damage.");
    }

    @Override
    public void use(AbstractPlayer p, AbstractMonster m) {
        this.addToBot(new DamageAction(m, new DamageInfo(p, this.damage, this.damageTypeForTurn), AbstractGameAction.AttackEffect.SLASH_DIAGONAL));
    }

    @Override
    public void upgrade() {
        if (!this.upgraded) {
            this.upgradeName();
            this.upgradeDamage(3);
            this.initializeDescription();
        }
    }

    @Override
    public AbstractCard makeCopy() {
        return new CustomBasicAttack(this.color, this.cardID);
    }

    @Override
    protected Texture getPortraitImage() {
        return this.portrait != null ? this.portrait.getTexture() : null;
    }
}
