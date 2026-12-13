package anniv8fix;

import basemod.ReflectionHacks;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.map.MapRoomNode;
import java.util.LinkedHashSet;
import java.util.Set;
import spireQuests.patches.ShowMarkedNodesOnMapPatch;
import spireQuests.quests.AbstractQuest;
import spireQuests.quests.QuestManager;
import spireQuests.quests.indi_keurodz.BalatroQuest;

/**
 * Persistent replacement for {@link BalatroQuest#BLIND_FIGHTS_COMPLETED}.
 *
 * The parent mod increments that static field every time its tracker asks for the current progress
 * (the VICTORY trigger, but also every tracker refresh, for example while a save is being loaded)
 * and the field is reset to 0 whenever the game process restarts, so the quest progress was lost
 * on quit/continue.
 *
 * Here the progress lives in a run save field and every marked map node is counted at most once,
 * which makes repeated tracker refreshes harmless.
 */
public final class BalatroProgress {

    /** Number of blind fights required by the quest. */
    public static final int TARGET = 8;

    private static int count = 0;
    private static final Set<String> countedNodes = new LinkedHashSet<>();
    /** True when no stored progress was found (old save / first load after installing this patch). */
    private static boolean inheritPending = false;

    private BalatroProgress() {
    }

    /** Called when a new BalatroQuest is started, so leftover progress of an earlier attempt is dropped. */
    public static void reset() {
        count = 0;
        countedNodes.clear();
        inheritPending = false;
    }

    /** Stand-in for BalatroQuest.getBlindBattlesCompleted(). */
    public static int evaluate() {
        try {
            if (inheritPending && !inheritFromQuest()) {
                // No trustable baseline yet; do not count anything for now.
                pushToQuest();
                return count;
            }
            countCurrentNode();
        } catch (Throwable t) {
            SpireQuestsFixMod.logger.warn("Could not evaluate Gold Stake progress", t);
        }
        pushToQuest();
        return count;
    }

    private static void countCurrentNode() {
        MapRoomNode node = AbstractDungeon.currMapNode;
        if (node == null) {
            return;
        }
        if (!ShowMarkedNodesOnMapPatch.ImageField.CheckMarks(node, BalatroQuest.ID)) {
            return;
        }
        String key = AbstractDungeon.actNum + ":" + node.x + ":" + node.y;
        if (countedNodes.add(key) && count < TARGET) {
            ++count;
        }
    }

    private static void pushToQuest() {
        BalatroQuest.BLIND_FIGHTS_COMPLETED = count;
    }

    /**
     * When this save was written before the patch existed the counter value can be recovered from the
     * quest tracker that the parent mod already saves correctly.
     */
    private static boolean inheritFromQuest() {
        if (AbstractDungeon.player == null) {
            return false;
        }
        for (AbstractQuest quest : QuestManager.quests()) {
            if (!(quest instanceof BalatroQuest)) {
                continue;
            }
            Object tracker = ReflectionHacks.getPrivate(quest, BalatroQuest.class, "tracker");
            if (tracker == null) {
                return false;
            }
            Object state = ReflectionHacks.getPrivate(tracker, AbstractQuest.TriggeredUpdateTracker.class, "state");
            if (!(state instanceof Integer)) {
                return false;
            }
            int stored = Math.max(0, Math.min((Integer) state, TARGET));
            if (stored > count) {
                count = stored;
            }
            inheritPending = false;
            SpireQuestsFixMod.logger.info("Inherited Gold Stake progress from quest save: " + count);
            return true;
        }
        return false;
    }

    static String serialize() {
        StringBuilder sb = new StringBuilder();
        sb.append(count);
        if (!countedNodes.isEmpty()) {
            sb.append('|');
            boolean first = true;
            for (String key : countedNodes) {
                if (!first) {
                    sb.append(';');
                }
                sb.append(key);
                first = false;
            }
        }
        return sb.toString();
    }

    static void deserialize(String data) {
        count = 0;
        countedNodes.clear();
        if (data == null || data.isEmpty()) {
            inheritPending = true;
            return;
        }
        try {
            int separator = data.indexOf('|');
            String head = separator < 0 ? data : data.substring(0, separator);
            count = Math.max(0, Math.min(Integer.parseInt(head.trim()), TARGET));
            if (separator >= 0) {
                for (String key : data.substring(separator + 1).split(";")) {
                    String trimmed = key.trim();
                    if (!trimmed.isEmpty()) {
                        countedNodes.add(trimmed);
                    }
                }
            }
            inheritPending = false;
        } catch (Exception e) {
            SpireQuestsFixMod.logger.warn("Could not read stored Gold Stake progress: " + data, e);
            count = 0;
            countedNodes.clear();
            inheritPending = true;
        }
    }
}
