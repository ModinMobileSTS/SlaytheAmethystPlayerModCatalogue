package wizardrobe.patches;

import com.megacrit.cardcrawl.blights.AbstractBlight;
import java.util.ArrayList;
import wizardrobe.blights.GemHunter;
import wizardrobe.blights.Gemification;

/** Adds Gem Hunter to the Spire Together lobby blight selection list. */
public final class GemHunterLobbyPatch {
    private GemHunterLobbyPatch() {
    }

    public static void addOption(ArrayList<AbstractBlight> options) {
        if (options == null) {
            return;
        }
        options.removeIf(b -> b != null && GemHunter.ID.equals(b.blightID));
        if (options.stream().noneMatch(b -> b != null && Gemification.ID.equals(b.blightID))) {
            options.add(new Gemification());
        }
    }
}
