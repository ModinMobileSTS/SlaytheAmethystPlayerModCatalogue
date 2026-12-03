package wizardrobe.patches;
import com.evacipated.cardcrawl.modthespire.lib.*;
import wizardrobe.StartingRelicQueue;
@SpirePatch2(cls="com.megacrit.cardcrawl.screens.DungeonMapScreen", method="open", paramtypez={boolean.class})
public final class StartingQueueMapPatch {
    @SpirePrefixPatch public static SpireReturn<Void> Prefix(Object[] __args) {
        return StartingRelicQueue.deferMap((Boolean) __args[0]) ? SpireReturn.Return() : SpireReturn.Continue();
    }
}
