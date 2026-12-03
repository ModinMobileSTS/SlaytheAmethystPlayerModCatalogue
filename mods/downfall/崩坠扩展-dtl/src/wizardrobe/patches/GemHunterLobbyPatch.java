package wizardrobe.patches;

import com.megacrit.cardcrawl.blights.AbstractBlight;
import java.util.ArrayList;
import wizardrobe.blights.GemHunter;

/** Adds Gem Hunter to the Spire Together lobby blight selection list. */
public final class GemHunterLobbyPatch {
    private GemHunterLobbyPatch() {
    }

    public static void addOption(ArrayList<AbstractBlight> options) {
        if (options == null) {
            return;
        }
        if (options.stream().noneMatch(b -> b != null && GemHunter.ID.equals(b.blightID))) {
            options.add(new GemHunter());
        }
    }
}
