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
 * <p>Vanilla decides the next dungeon inside the boss room:
 * {@code CardCrawlGame.nextDungeon} is set to the vanilla act that follows, and
 * {@code CardCrawlGame.getDungeon} builds it a few frames later. PvP In The Spire patches that
 * method so the key {@code "Exordium"} always becomes a fresh {@link FakeEnding}, which is how every
 * PvP act keeps its own map and returns to the first floor.
 *
 * <p>Act Like It counts acts in its own save field (breadcrumbs) and, once its act list is
 * exhausted, rewrites {@code nextDungeon} to {@code "TheEnding"} - the vanilla act 4 whose first
 * room is the Heart. In a PvP run that happens after the third act, so the match suddenly jumped
 * from a normal PvP act into the Heart room instead of starting the next PvP act at floor one.
 *
 * <p>Three layers make sure the PvP act always wins:
 * <ol>
 *   <li>reacting on every {@code goToNextDungeon} call while a PvP act is running;</li>
 *   <li>a per frame guard that rewrites any vanilla act key that appears while a PvP act is still
 *       the current dungeon, so the fix does not depend on patch injection order at all;</li>
 *   <li>the {@code getDungeon} entry point itself, which also works while the dungeon reference is
 *       already torn down during the transition (the value {@code CardCrawlGame.dungeon} is
 *       {@code null} at that moment, which is why relying on it alone was not enough).</li>
 * </ol>
 */
public final class ActLikeItCompatPatch {

    /** The dungeon key and id the parent mod uses for every PvP act. */
    private static final String PVP_DUNGEON_KEY = "Exordium";

    /** Vanilla act keys that must never be loaded in the middle of a PvP run. */
    private static final String[] VANILLA_ACT_KEYS = {"TheCity", "TheBeyond", "TheEnding"};

    /** A transition is expected within this window after the last PvP act was left. */
    private static final long TRANSITION_WINDOW_MS = 30000L;

    private static volatile boolean pvpTransitionPending = false;
    private static volatile long pvpTransitionDeadline = 0L;

    private ActLikeItCompatPatch() {
    }

    static void markPvpTransition() {
        pvpTransitionPending = true;
        pvpTransitionDeadline = System.currentTimeMillis() + TRANSITION_WINDOW_MS;
    }

    /** True while the PvP dungeon is current, or while it is being replaced by the next PvP act. */
    private static boolean inPvpRun() {
        if (CardCrawlGame.dungeon instanceof FakeEnding) {
            return true;
        }
        if (!pvpTransitionPending) {
            return false;
        }
        if (System.currentTimeMillis() > pvpTransitionDeadline) {
            pvpTransitionPending = false;
            return false;
        }
        return true;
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

    /**
     * Per frame guard: while a PvP act is still current, any vanilla act key that another mod
     * wrote into {@code CardCrawlGame.nextDungeon} is turned back into the PvP act.
     */
    @SpirePatch2(clz = AbstractDungeon.class, method = "update", paramtypez = {})
    public static class PvpActGuard {
        @SpirePostfixPatch
        public static void postfix() {
            try {
                if (!(CardCrawlGame.dungeon instanceof FakeEnding)) {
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
    }

    /** Restores the PvP dungeon key after any other mod rewrote it while leaving the act. */
    @SpirePatch2(clz = ProceedButton.class, method = "goToNextDungeon",
            paramtypez = {AbstractRoom.class})
    public static class KeepPvpActTransition {
        @SpirePostfixPatch
        public static void postfix(AbstractRoom room) {
            try {
                if (!inPvpRun()) {
                    return;
                }
                markPvpTransition();
                String previous = CardCrawlGame.nextDungeon;
                if (PVP_DUNGEON_KEY.equals(previous)) {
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
     * Last resort: whatever dungeon key reaches {@code CardCrawlGame.getDungeon} during a PvP run,
     * the run continues with a PvP act instead of a vanilla act. The pending flag is cleared right
     * away so a later normal run on the same device is never hijacked.
     */
    @SpirePatch2(clz = CardCrawlGame.class, method = "getDungeon",
            paramtypez = {String.class, AbstractPlayer.class})
    public static class KeepPvpDungeon {
        @SpirePrefixPatch
        public static SpireReturn<AbstractDungeon> prefix(String key, AbstractPlayer p) {
            try {
                boolean pending = pvpTransitionPending;
                if (p == null || !inPvpRun()) {
                    return SpireReturn.Continue();
                }
                if (PVP_DUNGEON_KEY.equals(key)) {
                    // the parent mod turns this key into a fresh PvP act itself
                    if (pending) {
                        pvpTransitionPending = false;
                    }
                    return SpireReturn.Continue();
                }
                pvpTransitionPending = false;
                RemoteSupport.log("blocked the vanilla act '" + key
                        + "', the PvP run continues with the PvP dungeon");
                return SpireReturn.Return(new FakeEnding(p, new ArrayList<String>()));
            } catch (Throwable t) {
                pvpTransitionPending = false;
                RemoteSupport.log("blocking a vanilla act failed: " + t);
                return SpireReturn.Continue();
            }
        }
    }
}
