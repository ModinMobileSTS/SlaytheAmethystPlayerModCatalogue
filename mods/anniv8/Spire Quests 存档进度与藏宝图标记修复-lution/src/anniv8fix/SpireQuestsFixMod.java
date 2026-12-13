package anniv8fix;

import basemod.BaseMod;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Fixes two save/load related bugs of Spire Quests (anniv8):
 *
 * 1) BalatroQuest ("黄金赌注") keeps the number of defeated blind fights in the static field
 *    BalatroQuest.BLIND_FIGHTS_COMPLETED, which starts at 0 every time the game process is
 *    started, so the quest tracker silently resets after quitting and continuing.
 *    The progress is now stored in the run save file and restored on load, and every marked
 *    node is only counted once (the parent recomputes the value whenever the tracker refreshes,
 *    which otherwise counts the node the player is standing on again).
 *
 * 2) TreasureMapQuest ("藏宝图") remembers the node the quest started from only inside a hidden
 *    SaveNodeTracker; markNodes() however reads the quest's own startX/startY fields, which are
 *    re-initialised from the *current* map node when the quest object is rebuilt while loading a
 *    save. As a result the X mark was recomputed from the wrong origin after every load and moved
 *    to an unrelated campfire (or was not placed at all). The saved origin is now applied before
 *    the marks are calculated, and the quest is no longer offered when there is no campfire left
 *    ahead in the current act (such a quest could never be completed).
 */
@SpireInitializer
public class SpireQuestsFixMod {

    public static final String MOD_ID = "anniv8fix";
    public static final Logger logger = LogManager.getLogger("SpireQuestsFix");

    public static void initialize() {
        BaseMod.addSaveField(MOD_ID + ":BalatroProgress", new BalatroProgressSave());
        logger.info("Spire Quests save/marker fix loaded.");
    }
}
