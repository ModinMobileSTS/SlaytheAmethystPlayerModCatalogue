package amethyst.pvp.remote;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.ui.buttons.ProceedButton;
import java.util.ArrayList;
import pvp_in_the_spire.dungeon.FakeEnding;

/**
 * Keeps the PvP run inside the PvP dungeon when "Act Like It" (or any other act mod) is installed.
 *
 * <p>Every PvP act is a fresh {@link FakeEnding}: the parent mod patches
 * {@code CardCrawlGame.getDungeon} so the key {@code "Exordium"} builds a new PvP act. Leaving an act
 * therefore just has to keep that key.
 *
 * <p>Act Like It counts acts in its own save field and, once its act list is exhausted (after three
 * acts), its act selection writes {@code "TheEnding"} - the vanilla act 4 whose first room is the
 * Heart - into {@code CardCrawlGame.nextDungeon}. That happens from its "Get Forked" event, that is
 * from an event room, not only from the proceed button, and the transition can be started in the
 * same frame. A guard that only looks at {@code CardCrawlGame.dungeon} also fails, because that
 * reference is already {@code null} while the next dungeon is being created.
 *
 * <p>So the PvP state is remembered for a short window after the last PvP act was seen, and vanilla
 * act keys are rewritten in three independent places:
 * <ol>
 *   <li>before and after every {@code AbstractDungeon.update}, so a key written by an event button
 *       during the frame is caught immediately;</li>
 *   <li>in the {@code ProceedButton.goToNextDungeon} postfix;</li>
 *   <li>in {@code CardCrawlGame.getDungeon}, which is the last moment before the vanilla act would be
 *       constructed. Only vanilla act keys are ever touched, so a normal run started later is never
 *       hijacked.</li>
 * </ol>
 */
public final class ActLikeItCompatPatch {

    /** The dungeon key and id the parent mod uses for every PvP act. */
    private static final String PVP_DUNGEON_KEY = "Exordium";

    /** Vanilla act keys that must never be loaded in the middle of a PvP run. */
    private static final String[] VANILLA_ACT_KEYS = {"TheCity", "TheBeyond", "TheEnding"};

    /** How long a PvP run is still recognised after the last PvP act was seen. */
    private static final long PVP_MEMORY_MS = 10000L;

    private static volatile long lastPvpSeenMs = 0L;

    private ActLikeItCompatPatch() {
    }

    static void markPvpTransition() {
        lastPvpSeenMs = System.currentTimeMillis();
    }

    /** True while a PvP match is running, including the moment the next PvP act is created. */
    static boolean isPvpActive() {
        return pvpActive();
    }

    /** True while a PvP act is current, or while its replacement is being created. */
    private static boolean pvpActive() {
        if (CardCrawlGame.dungeon instanceof FakeEnding) {
            lastPvpSeenMs = System.currentTimeMillis();
            return true;
        }
        long seen = lastPvpSeenMs;
        return seen > 0L && System.currentTimeMillis() - seen <= PVP_MEMORY_MS;
    }

    private static boolean isVanillaActKey(String key) {
        if (key == null) {
            return false;
        }
        for (String vanilla : VANILLA_ACT_KEYS) {
            if (vanilla.equals(key)) {
                return true;
            }
        }
        return false;
    }

    private static void guardNextDungeonKey() {
        try {
            boolean current = CardCrawlGame.dungeon instanceof FakeEnding;
            if (current) {
                lastPvpSeenMs = System.currentTimeMillis();
            }
            if (!current && !pvpActive()) {
                return;
            }
            String next = CardCrawlGame.nextDungeon;
            if (!isVanillaActKey(next)) {
                return;
            }
            CardCrawlGame.nextDungeon = PVP_DUNGEON_KEY;
            markPvpTransition();
            RemoteSupport.log("the vanilla act '" + next
                    + "' was replaced by the PvP act while the match is running");
        } catch (Throwable t) {
            RemoteSupport.log("guarding the PvP act failed: " + t);
        }
    }

    /** Runs before the frame body, so keys written by an event button cannot slip through. */
    @SpirePatch2(clz = AbstractDungeon.class, method = "update", paramtypez = {})
    public static class PvpActGuardPrefix {
        @SpirePrefixPatch
        public static void prefix() {
            guardNextDungeonKey();
        }
    }

    /** Runs after the frame body, so keys written during the frame are caught at once. */
    @SpirePatch2(clz = AbstractDungeon.class, method = "update", paramtypez = {})
    public static class PvpActGuardPostfix {
        @SpirePostfixPatch
        public static void postfix() {
            guardNextDungeonKey();
        }
    }

    /** Restores the PvP dungeon key after any other mod rewrote it while leaving the act. */
    @SpirePatch2(clz = ProceedButton.class, method = "goToNextDungeon",
            paramtypez = {AbstractRoom.class})
    public static class KeepPvpActTransition {
        @SpirePostfixPatch
        public static void postfix(AbstractRoom room) {
            try {
                if (!(CardCrawlGame.dungeon instanceof FakeEnding)) {
                    return;
                }
                markPvpTransition();
                String previous = CardCrawlGame.nextDungeon;
                if (!isVanillaActKey(previous)) {
                    return;
                }
                CardCrawlGame.nextDungeon = PVP_DUNGEON_KEY;
                RemoteSupport.log("kept the PvP act transition: next dungeon '" + previous
                        + "' was replaced by '" + PVP_DUNGEON_KEY + "'");
            } catch (Throwable t) {
                RemoteSupport.log("keeping the PvP act transition failed: " + t);
            }
        }
    }

    /**
     * Last resort: a vanilla act key that reaches {@code CardCrawlGame.getDungeon} during a PvP run
     * becomes a fresh PvP act, no matter which code path wrote it. Other keys are never touched.
     */
    @SpirePatch2(clz = CardCrawlGame.class, method = "getDungeon",
            paramtypez = {String.class, AbstractPlayer.class})
    public static class KeepPvpDungeon {
        @SpirePrefixPatch
        public static SpireReturn<AbstractDungeon> prefix(String key, AbstractPlayer p) {
            try {
                AbstractPlayer target = p != null ? p : AbstractDungeon.player;
                if (target == null || !isVanillaActKey(key) || !pvpActive()) {
                    return SpireReturn.Continue();
                }
                RemoteSupport.log("blocked the vanilla act '" + key
                        + "', the PvP run continues with the PvP dungeon");
                return SpireReturn.Return(new FakeEnding(target, new ArrayList<String>()));
            } catch (Throwable t) {
                RemoteSupport.log("blocking a vanilla act failed: " + t);
                return SpireReturn.Continue();
            }
        }
    }
}
