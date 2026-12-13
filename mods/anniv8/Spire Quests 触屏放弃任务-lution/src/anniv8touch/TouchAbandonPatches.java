package anniv8touch;

import basemod.ReflectionHacks;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.Hitbox;
import com.megacrit.cardcrawl.helpers.input.InputHelper;
import java.util.List;
import spireQuests.ui.QuestBoardScreen;
import spireQuests.ui.QuestUI;

/**
 * Touch friendly version of the "hold the right mouse button for 2 seconds" abandon gesture.
 *
 * The parent mod reacts inside QuestUI.update to three InputHelper flags:
 *   justClickedRight       -> arm the quest (starts the 2 second countdown)
 *   isMouseDown_R          -> keeps the countdown running
 *   justReleasedClickRight -> cancel
 *
 * Those values are mirrored from the primary (touch) button for the duration of QuestUI.update and
 * restored afterwards, so no other code in the frame sees a phantom right click and the parent's own
 * behaviour (red countdown tint, cancel on release, quest board screen requirement) is unchanged.
 * Debug mode is left alone because the parent turns a right click into an instant quest failure there.
 */
public final class TouchAbandonPatches {

    private static boolean holdingQuest = false;
    private static boolean armedLastFrame = false;
    private static boolean injected = false;
    private static boolean savedJustClickedRight;
    private static boolean savedMouseDownRight;
    private static boolean savedJustReleasedRight;

    @SpirePatch2(clz = QuestUI.class, method = "update", paramtypez = { float.class, float.class })
    public static class TouchHoldAbandonPatch {

        @SpirePrefixPatch
        public static void prefix() {
            injected = false;
            try {
                if (Settings.isDebug || !isQuestBoardOpen()) {
                    holdingQuest = false;
                    armedLastFrame = false;
                    return;
                }
                boolean pressedOnEntry = InputHelper.justClickedLeft && isPointerOverQuestEntry();
                boolean released = InputHelper.justReleasedClickLeft;
                boolean down = InputHelper.isMouseDown;
                boolean wasHolding = holdingQuest;

                if (pressedOnEntry) {
                    holdingQuest = true;
                }
                if (released || !down) {
                    holdingQuest = false;
                }

                boolean arm = pressedOnEntry;
                boolean keepDown = holdingQuest && down && !released;
                boolean cancel = released && wasHolding || armedLastFrame && !down;
                armedLastFrame = arm;

                if (!arm && !keepDown && !cancel) {
                    return;
                }

                savedJustClickedRight = InputHelper.justClickedRight;
                savedMouseDownRight = InputHelper.isMouseDown_R;
                savedJustReleasedRight = InputHelper.justReleasedClickRight;
                injected = true;

                if (arm) {
                    InputHelper.justClickedRight = true;
                }
                if (keepDown) {
                    InputHelper.isMouseDown_R = true;
                }
                if (cancel) {
                    InputHelper.justReleasedClickRight = true;
                }
            } catch (Throwable t) {
                holdingQuest = false;
                armedLastFrame = false;
                injected = false;
                SpireQuestsTouchMod.logger.warn("Could not mirror the touch input for abandoning a quest", t);
            }
        }

        @SpirePostfixPatch
        public static void postfix() {
            if (!injected) {
                return;
            }
            injected = false;
            InputHelper.justClickedRight = savedJustClickedRight;
            InputHelper.isMouseDown_R = savedMouseDownRight;
            InputHelper.justReleasedClickRight = savedJustReleasedRight;
        }
    }

    private static boolean isQuestBoardOpen() {
        return AbstractDungeon.screen == QuestBoardScreen.Enum.QUEST_BOARD;
    }

    /** True while the finger/mouse is inside one of the quest entries of the quest log panel. */
    private static boolean isPointerOverQuestEntry() {
        Object value = ReflectionHacks.getPrivateStatic(QuestUI.class, "questHitboxes");
        if (!(value instanceof List)) {
            return false;
        }
        for (Object element : (List<?>) value) {
            if (element instanceof Hitbox && contains((Hitbox) element, InputHelper.mX, InputHelper.mY)) {
                return true;
            }
        }
        return false;
    }

    private static boolean contains(Hitbox hb, float x, float y) {
        return x >= hb.x && x <= hb.x + hb.width && y >= hb.y && y <= hb.y + hb.height;
    }
}
