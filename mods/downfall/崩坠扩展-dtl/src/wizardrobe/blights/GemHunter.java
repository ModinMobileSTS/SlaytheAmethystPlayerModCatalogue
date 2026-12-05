package wizardrobe.blights;

import com.megacrit.cardcrawl.blights.AbstractBlight;

/** Lobby blight (Spire Together custom rooms): gemless cards deal 30% less, gemmed cards deal 30% more damage. */
public final class GemHunter extends AbstractBlight {
    public static final String ID = "wizardrobe:GemHunter";
    public static final String NAME = "宝石猎人";
    public static final String DESCRIPTION = wizardrobe.GemRules.HUNTER_DESCRIPTION;

    public GemHunter() {
        super(ID, NAME, DESCRIPTION, "trophy.png", true);
    }
}
