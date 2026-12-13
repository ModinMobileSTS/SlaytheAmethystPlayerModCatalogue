package anniv8touch;

import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Makes the "abandon quest" gesture of Spire Quests usable on a touch screen.
 *
 * Spire Quests only allows abandoning an active quest while the quest board screen is open and the
 * player keeps the *right* mouse button pressed on a quest entry for two seconds
 * (QuestUI.update: InputHelper.justClickedRight / isMouseDown_R / justReleasedClickRight).
 * A touch screen only produces the primary (left) button, so the gesture is impossible to perform.
 *
 * This patch temporarily mirrors the touch gesture onto the right-button state around
 * QuestUI.update, so pressing and holding a quest entry for two seconds abandons it, with the
 * unchanged red countdown tint of the parent mod, and lifting the finger cancels it.
 */
@SpireInitializer
public class SpireQuestsTouchMod {

    public static final Logger logger = LogManager.getLogger("SpireQuestsTouchAbandon");

    public static void initialize() {
        logger.info("Spire Quests touch abandon support loaded.");
    }
}
