package amethyst.pvp.remote;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import pvp_in_the_spire.GlobalManager;
import pvp_in_the_spire.network.PlayerInfo;
import pvp_in_the_spire.player_management.PlayerManager;

/**
 * Keeps the mod's player identity consistent so that joining a room never dereferences a null
 * {@link PlayerInfo}.
 *
 * <p>{@code GlobalManager.initGameGlobal()} re-assigns {@code myPlayerTag} on every call. With real
 * Steam that value is the (stable) Steam account id, but whenever Steam is unusable the mod picks
 * {@code randGenerator.nextInt()}. The {@link PlayerManager} and its {@code SelfPlayerInfo} are
 * created only once, so they keep the tag of the very first call and any later
 * {@code assignTeam(myPlayerTag, 0)} (host opening a room / received AssignTeamEvent) looks up a
 * tag that is not in {@code playerInfoMap} and crashes with a NullPointerException in
 * {@code PlayerManager.assignTeam(PlayerInfo, PlayerTeam)}.
 */
public class PlayerIdentityPatches {

    /** Re-uses the tag that was captured when the player manager was built. */
    @SpirePatch2(clz = GlobalManager.class, method = "initGameGlobal", paramtypez = {})
    public static class StablePlayerTag {

        @SpirePostfixPatch
        public static void postfix() {
            try {
                if (RemoteSupport.isSteamMultiplayerUsable()) {
                    // Real Steam ids are stable already and must not be touched.
                    return;
                }
                PlayerManager manager = GlobalManager.playerManager;
                if (manager == null || manager.selfPlayerInfo == null) {
                    return;
                }
                int stableTag = manager.selfPlayerInfo.playerTag;
                if (GlobalManager.myPlayerTag == stableTag) {
                    return;
                }
                GlobalManager.myPlayerTag = stableTag;
                GlobalManager.myName = "user_" + stableTag % 100;
                RemoteSupport.log("kept the player tag " + stableTag + " for the new game");
            } catch (Throwable t) {
                RemoteSupport.log("stabilising the player tag failed: " + t);
            }
        }
    }

    /**
     * Last line of defence: when the lookup misses, the teammate is the local player, so the entry
     * is restored instead of passing {@code null} to the parent method.
     */
    @SpirePatch2(clz = PlayerManager.class, method = "assignTeam",
            paramtypez = {int.class, int.class})
    public static class AssignTeamFallback {

        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(PlayerManager __instance, int playerTag, int idTeam) {
            try {
                if (__instance == null || __instance.playerInfoMap == null || __instance.teams == null) {
                    return SpireReturn.Continue();
                }
                if (__instance.playerInfoMap.get(Integer.valueOf(playerTag)) != null) {
                    return SpireReturn.Continue();
                }
                if (playerTag != GlobalManager.myPlayerTag) {
                    // Unknown remote tag: never assign a team to a player we do not know.
                    RemoteSupport.log("ignored the unknown player tag " + playerTag);
                    return SpireReturn.Return();
                }
                if (idTeam < 0 || idTeam >= __instance.teams.length || __instance.teams[idTeam] == null) {
                    RemoteSupport.log("ignored the invalid team id " + idTeam);
                    return SpireReturn.Return();
                }
                PlayerInfo self = __instance.selfPlayerInfo;
                if (self == null) {
                    return SpireReturn.Return();
                }
                Integer previousKey = Integer.valueOf(self.playerTag);
                if (__instance.playerInfoMap.get(previousKey) == self) {
                    __instance.playerInfoMap.remove(previousKey);
                }
                self.playerTag = playerTag;
                __instance.playerInfoMap.put(Integer.valueOf(playerTag), self);
                RemoteSupport.log("restored the local player entry for tag " + playerTag
                        + " (was " + previousKey + ")");
                __instance.assignTeam(self, __instance.teams[idTeam]);
                return SpireReturn.Return();
            } catch (Throwable t) {
                RemoteSupport.log("the assignTeam fallback failed: " + t);
                return SpireReturn.Return();
            }
        }
    }
}
