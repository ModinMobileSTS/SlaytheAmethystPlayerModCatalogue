package wizardrobe.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.helpers.RelicLibrary;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import java.util.ArrayList;
import wizardrobe.relics.CompileDirective;
import wizardrobe.relics.HolePuncher;
import wizardrobe.relics.KnowledgeBase;
import wizardrobe.relics.PastLifeMemory;
import wizardrobe.relics.SevenStarGift;

/** Lobby-only relics must never appear in normal relic rewards. */
@SpirePatch2(clz = RelicLibrary.class, method = "populateRelicPool", paramtypez = {ArrayList.class, AbstractRelic.RelicTier.class, AbstractPlayer.PlayerClass.class})
public final class LobbyRelicPoolPatch {
    private LobbyRelicPoolPatch() {
    }

    @SpirePostfixPatch
    public static void Postfix(Object[] __args) {
        ArrayList<?> pool = (ArrayList<?>) __args[0];
        if (pool == null) {
            return;
        }
        pool.removeIf(id -> KnowledgeBase.ID.equals(id) || PastLifeMemory.ID.equals(id) || CompileDirective.ID.equals(id)
                || HolePuncher.ID.equals(id) || SevenStarGift.ID.equals(id));
    }
}
