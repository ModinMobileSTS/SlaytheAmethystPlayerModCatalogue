package wizardrobe.relics;

import basemod.abstracts.CustomRelic;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import downfall.util.TextureLoader;

/** Base class for relics that are only handed out in multiplayer lobbies (never in normal pools). */
abstract class LobbyRareRelic extends CustomRelic {
    private static final String ART = "wizardrobe/images/relics/";

    protected LobbyRareRelic(String id, String artName) {
        this(id, ART + artName + ".png", ART + artName + "Outline.png");
    }

    protected LobbyRareRelic(String id, String imagePath, String outlinePath) {
        super(id, TextureLoader.getTexture(imagePath), TextureLoader.getTexture(outlinePath), AbstractRelic.RelicTier.RARE, AbstractRelic.LandingSound.MAGICAL);
    }

    @Override
    public final boolean canSpawn() {
        return false;
    }

    @Override
    public final String getUpdatedDescription() {
        return this.DESCRIPTIONS[0];
    }
}
