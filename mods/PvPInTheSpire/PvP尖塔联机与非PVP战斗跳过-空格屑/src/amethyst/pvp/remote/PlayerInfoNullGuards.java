package amethyst.pvp.remote;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import java.util.HashSet;
import java.util.Set;
import pvp_in_the_spire.network.PlayerInfo;

/**
 * Tolerates player entries that have no battle avatar yet.
 *
 * <p>A {@code PlayerInfo} only receives its {@code PlayerMonster} when the battle monster group is
 * built ({@code generateMonster} / {@code getFriendMonster}). Entries can exist without one: a
 * player who is still in the lobby, a spectator, or - the common case after the crashes reported so
 * far - a player who left or crashed without the leave event being delivered, leaving a ghost entry
 * in {@code PlayerManager.playerInfoMap}.
 *
 * <p>{@code PlayerManager.loadInfoToMonster()} walks <em>every</em> entry and the parent method
 * dereferences {@code this.playerMonster} unconditionally
 * ({@code PlayerInfo.java:191 -> playerMonster.initHealth(...)}), so such a ghost entry crashes the
 * whole battle setup with a {@link NullPointerException}. The mod only protects the local player
 * ({@code SelfPlayerInfo} overrides these methods with empty bodies), never the remote ones.
 *
 * <p>The guards below skip entries without an avatar instead of crashing; the affected player
 * simply keeps the default values of its monster (the previous behaviour was a hard crash), and the
 * skip is written to the log so the ghost entry can be identified.
 */
public final class PlayerInfoNullGuards {

    private static final Set<String> REPORTED = new HashSet<String>();

    private PlayerInfoNullGuards() {
    }

    private static void report(String what, PlayerInfo info) {
        int tag = info == null ? -1 : info.playerTag;
        String key = what + ":" + tag;
        if (!REPORTED.add(key)) {
            return;
        }
        RemoteSupport.log("skipped " + what + " for player tag " + tag
                + ": the entry has no battle avatar yet (left, crashed or still in the lobby)");
    }

    /** {@code PlayerInfo.java:191} - the reported crash. */
    @SpirePatch2(clz = PlayerInfo.class, method = "loadInfoToMonster", paramtypez = {})
    public static class LoadInfoGuard {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(PlayerInfo __instance) {
            if (__instance != null && __instance.playerMonster == null) {
                report("loading the battle values", __instance);
                return SpireReturn.Return();
            }
            return SpireReturn.Continue();
        }
    }

    /** Used by the turn manager while the battle runs. */
    @SpirePatch2(clz = PlayerInfo.class, method = "isDead", paramtypez = {})
    public static class IsDeadGuard {
        @SpirePrefixPatch
        public static SpireReturn<Boolean> prefix(PlayerInfo __instance) {
            if (__instance != null && __instance.playerMonster == null) {
                report("the death check", __instance);
                return SpireReturn.Return(Boolean.TRUE);
            }
            return SpireReturn.Continue();
        }
    }

    /** Called for every entry when the lobby starts the game. */
    @SpirePatch2(clz = PlayerInfo.class, method = "resetPlayerTexture", paramtypez = {})
    public static class ResetTextureGuard {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(PlayerInfo __instance) {
            if (__instance != null && __instance.characterInfo == null) {
                report("the texture reset", __instance);
                return SpireReturn.Return();
            }
            return SpireReturn.Continue();
        }
    }
}
