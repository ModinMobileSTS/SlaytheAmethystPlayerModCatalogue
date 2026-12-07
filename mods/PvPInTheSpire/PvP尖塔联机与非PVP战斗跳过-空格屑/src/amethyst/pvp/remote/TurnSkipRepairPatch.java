package amethyst.pvp.remote;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import java.io.DataInputStream;
import java.lang.reflect.Field;
import pvp_in_the_spire.GlobalManager;
import pvp_in_the_spire.character.PlayerMonster;
import pvp_in_the_spire.dungeon.FakeEnding;
import pvp_in_the_spire.events.JumpTurnEvent;
import pvp_in_the_spire.network.PlayerInfo;
import pvp_in_the_spire.player_management.BattleInfo;
import pvp_in_the_spire.player_management.TurnManager;
import pvp_in_the_spire.player_management.PlayerManager;

/**
 * Repairs the turn order after a "skip the enemy turn" effect.
 *
 * <p>Cards that skip the opponent's turn use the mod's {@code JumpTurnEvent}. Its {@code decode}
 * only refreshes the sender's mirror monster (block loss + start of turn powers); it never touches
 * the authoritative turn machine. That machine is driven exclusively by the lobby owner
 * ({@code BattleInfo.updateTurnInfo} / {@code updatePlayerTurnStage} call
 * {@code TurnManager.updatePlayerTurn(info, 3)} only {@code if (selfPlayerInfo.isLobbyOwner)}), and
 * a seat only hands over to the next seat when the current seat reported "turn ended".
 *
 * <p>So when the effect ends the local turn and skips the opponent's seat, the machine stays parked
 * on the skipped seat: nobody ever reports a turn end for it, both clients wait for the other side
 * and no card can be played any more.
 *
 * <p>The patch remembers the player whose data the event carried (the player whose turn restarted)
 * and, on the lobby owner only, advances the machine by one seat when the machine is currently
 * parked on a different seat - which is exactly the skipped seat. When the machine already points at
 * the sender the patch does nothing, so normal turn handling is untouched.
 */
public final class TurnSkipRepairPatch {

    private static PlayerMonster lastDecodedPlayer = null;
    private static long lastDecodedAtMs = 0L;
    private static final long DECODED_TTL_MS = 2000L;

    private TurnSkipRepairPatch() {
    }

    /** Remembers the player encoded by the last player packet (used by {@link JumpTurnEvent}). */
    @SpirePatch2(clz = PlayerManager.class, method = "decodePlayer",
            paramtypez = {DataInputStream.class})
    public static class RememberDecodedPlayer {
        @SpirePostfixPatch
        public static PlayerMonster postfix(PlayerMonster __result) {
            lastDecodedPlayer = __result;
            lastDecodedAtMs = System.currentTimeMillis();
            return __result;
        }
    }

    /** Advances past the skipped seat so normal editing continues. */
    @SpirePatch2(clz = JumpTurnEvent.class, method = "decode", paramtypez = {DataInputStream.class})
    public static class RepairSkippedSeat {
        @SpirePostfixPatch
        public static void postfix() {
            PlayerMonster sender = lastDecodedPlayer;
            long decodedAt = lastDecodedAtMs;
            lastDecodedPlayer = null;
            if (sender != null && System.currentTimeMillis() - decodedAt > DECODED_TTL_MS) {
                sender = null;
            }
            try {
                if (sender == null || !(CardCrawlGame.dungeon instanceof FakeEnding)) {
                    return;
                }
                PlayerManager manager = GlobalManager.playerManager;
                if (manager == null || manager.selfPlayerInfo == null
                        || !manager.selfPlayerInfo.isLobbyOwner) {
                    return;
                }
                BattleInfo battleInfo = GlobalManager.getBattleInfo();
                if (battleInfo == null || battleInfo.turnManager == null) {
                    return;
                }
                int senderSeat = seatOf(manager, sender.playerTag);
                int currentSeat = currentSeat(battleInfo.turnManager);
                if (senderSeat < 0 || currentSeat < 0 || senderSeat == currentSeat) {
                    return;
                }
                RemoteSupport.log("turn skip: seat " + currentSeat
                        + " was skipped, the turn returns to seat " + senderSeat);
                battleInfo.turnManager.startNextTurn(currentSeat);
            } catch (Throwable t) {
                RemoteSupport.log("repairing the skipped seat failed: " + t);
            }
        }
    }

    private static int seatOf(PlayerManager manager, int playerTag) {
        if (manager.playerInfoMap == null) {
            return -1;
        }
        for (PlayerInfo info : manager.playerInfoMap.values()) {
            if (info != null && info.playerTag == playerTag) {
                return info.getIdSeat();
            }
        }
        return -1;
    }

    private static int currentSeat(TurnManager turnManager) {
        try {
            Field field = TurnManager.class.getDeclaredField("currIdSeat");
            field.setAccessible(true);
            return field.getInt(turnManager);
        } catch (Throwable t) {
            return -1;
        }
    }
}
