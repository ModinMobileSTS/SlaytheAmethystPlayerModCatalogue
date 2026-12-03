package wizardrobe.relics;

import basemod.abstracts.CustomRelic;
import com.badlogic.gdx.graphics.Texture;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import gremlin.powers.WizPower;
import wizardrobe.WizardRobeMod;

public class WizardRobe extends CustomRelic {
    public static final String ID = WizardRobeMod.makeID("WizardRobe");
    public static final int MANA_PER_TURN = 3;
    private static final String IMG = "downfallResources/images/relics/CloakOfManyFaces.png";
    private static final String OUTLINE = "downfallResources/images/relics/Outline/CloakOfManyFaces.png";

    public WizardRobe() {
        super(ID, new Texture(IMG), new Texture(OUTLINE), AbstractRelic.RelicTier.RARE, AbstractRelic.LandingSound.MAGICAL);
    }

    @Override
    public String getUpdatedDescription() {
        return this.DESCRIPTIONS[0];
    }

    @Override
    public void atTurnStart() {
        AbstractPlayer p = AbstractDungeon.player;
        if (p == null) {
            return;
        }
        this.flash();
        this.addToBot(new ApplyPowerAction(p, p, new WizPower(p, MANA_PER_TURN), MANA_PER_TURN));
    }

    @Override
    public boolean canSpawn() {
        return false;
    }

    @Override
    public AbstractRelic makeCopy() {
        return new WizardRobe();
    }
}
