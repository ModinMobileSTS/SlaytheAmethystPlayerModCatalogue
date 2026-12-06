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
 * {@code TreasureRoomBoss} stores {@code CardCrawlGame.nextDungeon = getNextDungeonName()}, which for
 * the {@code Exordium} dungeon is "TheCity". PvP In The Spire patches that method to return
 * "Exordium" again and turns the matching {@code CardCrawlGame.getDungeon} key into a fresh
 * {@link FakeEnding}, which is how every PvP act keeps its own map.
 *
 * <p>Act Like It patches {@code ProceedButton.goToNextDungeon} and overwrites
 * {@code CardCrawlGame.nextDungeon} with the vanilla act name of its own act counter
 * ("TheCity" / "TheBeyond" / "TheEnding"). That value is written after the boss room set the PvP
 * value, so the next act of a PvP run used to load a <em>real</em> City or Beyond dungeon: vanilla
 * map, vanilla monster rooms (that is where the reported Looter / Chosen fights came from) and no
 * PvP opponent. The two patches below make sure the PvP act wins in both places.
 */
public final class ActLikeItCompatPatch {

    /** The dungeon key and id the parent mod uses for every PvP act. */
    private static final String PVP_DUNGEON_KEY = "Exordium";

    private ActLikeItCompatPatch() {
    }

    private static boolean inPvpRun() {
        return CardCrawlGame.dungeon instanceof FakeEnding;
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
     * the run continues with a PvP act instead of a vanilla act.
     */
    @SpirePatch2(clz = CardCrawlGame.class, method = "getDungeon",
            paramtypez = {String.class, AbstractPlayer.class})
    public static class KeepPvpDungeon {
        @SpirePrefixPatch
        public static SpireReturn<AbstractDungeon> prefix(String key, AbstractPlayer p) {
            try {
                if (p == null || !inPvpRun() || PVP_DUNGEON_KEY.equals(key)) {
                    return SpireReturn.Continue();
                }
                RemoteSupport.log("blocked the vanilla act '" + key
                        + "', the PvP run continues with the PvP dungeon");
                return SpireReturn.Return(new FakeEnding(p, new ArrayList<String>()));
            } catch (Throwable t) {
                RemoteSupport.log("blocking a vanilla act failed: " + t);
                return SpireReturn.Continue();
            }
        }
    }
}
