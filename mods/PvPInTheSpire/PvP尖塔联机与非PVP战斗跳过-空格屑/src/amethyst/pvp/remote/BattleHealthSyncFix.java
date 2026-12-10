package amethyst.pvp.remote;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import java.io.DataInputStream;
import java.io.IOException;
import pvp_in_the_spire.AutomaticSocketServer;
import pvp_in_the_spire.GlobalManager;
import pvp_in_the_spire.actions.HealthSyncAction;
import pvp_in_the_spire.character.ControlMoster;
import pvp_in_the_spire.character.PlayerMonster;
import pvp_in_the_spire.network.PlayerInfo;
import pvp_in_the_spire.patches.ActionNetworkPatches;
import pvp_in_the_spire.player_management.PlayerManager;
import pvp_in_the_spire.dungeon.FakeEnding;

/**
 * Fixes the "both sides show a different HP value" problem of the PvP battle.
 *
 * <p>In the team battle mode every player is represented by a {@link PlayerMonster}, but all the
 * <em>absolute</em> health channels of the parent mod still write into {@link ControlMoster}, the
 * leftover single-monster representation used by the old mode only:
 *
 * <ul>
 *   <li>{@code ActionNetworkPatches.healDecode} (packet 10015) only heals {@code ControlMoster.instance}</li>
 *   <li>{@code ActionNetworkPatches.rebirthDecode} (packet 10017, fairy bottle) only revives {@code ControlMoster.instance}</li>
 *   <li>{@code HealthSyncAction.battleHealthDecode} (packet 10038) only copies HP / block into {@code ControlMoster.instance}</li>
 * </ul>
 *
 * <p>{@code ControlMoster.instance} is {@code null} in team mode, so healing (potion, campfire,
 * Regenerate, ...) and every absolute correction are silently dropped: the mirror monster of the
 * other player keeps the old value and the two clients drift apart for the rest of the battle.
 * Damage keeps being applied through the tagged damage packets, healing never is.
 *
 * <p>The patches below route those existing packets to the opponent's {@link PlayerMonster} when
 * {@code ControlMoster.instance} is absent (identical packet layout, so a peer without this patch
 * simply keeps the old behaviour), and a small ticker sends an authoritative HP / block snapshot
 * with the already existing 10038 packet whenever the values changed during a PvP battle. The
 * snapshot repairs any remaining drift (different block timing, missing heal, a lost packet).
 *
 * <p>Packet 10015 / 10017 / 10038 do not carry a player tag, so the sender can only be resolved
 * when the room contains exactly two players. In larger rooms the packets are left untouched and a
 * single warning is written to the log.
 */
public final class BattleHealthSyncFix {

    private static final long SNAPSHOT_INTERVAL_MS = 2500L;

    private static boolean warnedAmbiguous = false;
    private static int lastHealth = Integer.MIN_VALUE;
    private static int lastBlock = Integer.MIN_VALUE;
    private static long lastSnapshotTime = 0L;

    private BattleHealthSyncFix() {
    }

    /** The monster that represents the other player, or null when it is not unambiguous. */
    private static PlayerMonster opponentMonster() {
        try {
            PlayerManager manager = GlobalManager.playerManager;
            if (manager == null || manager.playerInfoMap == null
                    || manager.playerInfoMap.size() != 2) {
                if (!warnedAmbiguous && manager != null && manager.playerInfoMap != null
                        && manager.playerInfoMap.size() > 2) {
                    warnedAmbiguous = true;
                    RemoteSupport.log("health packets cannot be routed with "
                            + manager.playerInfoMap.size()
                            + " players in the room, only the damage packets stay in sync");
                }
                return null;
            }
            for (PlayerInfo info : manager.playerInfoMap.values()) {
                if (info == null || info.playerTag == GlobalManager.myPlayerTag) {
                    continue;
                }
                return info.playerMonster;
            }
            return null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static void applyHealth(PlayerMonster monster, int health, int block) {
        if (monster == null || monster.isDying || monster.isDead) {
            return;
        }
        int clamped = health;
        if (clamped > monster.maxHealth) {
            clamped = monster.maxHealth;
        }
        if (clamped < 0) {
            clamped = 0;
        }
        boolean changed = monster.currentHealth != clamped || monster.currentBlock != block;
        if (!changed) {
            return;
        }
        monster.currentHealth = clamped;
        monster.currentBlock = block < 0 ? 0 : block;
        monster.healthBarUpdatedEvent();
    }

    static boolean pvpBattleRunning() {
        if (!(CardCrawlGame.dungeon instanceof FakeEnding) || AbstractDungeon.player == null) {
            return false;
        }
        AbstractRoom room = AbstractDungeon.getCurrRoom();
        return room != null && room.phase == AbstractRoom.RoomPhase.COMBAT
                && !ActionNetworkPatches.disableCombatTrigger;
    }

    /** Heal packet (10015): heals the mirror monster instead of being dropped in team mode. */
    @SpirePatch2(clz = ActionNetworkPatches.class, method = "healDecode",
            paramtypez = {DataInputStream.class})
    public static class HealDecodePatch {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(DataInputStream streamHandle) {
            try {
                int healAmount = streamHandle.readInt();
                if (ControlMoster.instance != null) {
                    ControlMoster.instance.heal(healAmount);
                    OpponentDeathGraceGuard.onHealthCorrection(ControlMoster.instance.currentHealth);
                } else {
                    PlayerMonster monster = opponentMonster();
                    if (monster != null && !monster.isDying && !monster.isDead) {
                        applyHealth(monster, monster.currentHealth + healAmount,
                                monster.currentBlock);
                        OpponentDeathGraceGuard.onHealthCorrection(monster.currentHealth);
                    }
                }
                return SpireReturn.Return();
            } catch (IOException e) {
                RemoteSupport.log("reading the heal packet failed: " + e);
                return SpireReturn.Return();
            }
        }
    }

    /** Fairy bottle revive packet (10017). */
    @SpirePatch2(clz = ActionNetworkPatches.class, method = "rebirthDecode",
            paramtypez = {DataInputStream.class})
    public static class RebirthDecodePatch {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(DataInputStream streamHandle) {
            try {
                int newHealth = streamHandle.readInt();
                if (ControlMoster.instance != null) {
                    ControlMoster.instance.currentHealth = newHealth;
                    ControlMoster.instance.healthBarUpdatedEvent();
                    OpponentDeathGraceGuard.onHealthCorrection(newHealth);
                } else {
                    PlayerMonster monster = opponentMonster();
                    if (monster != null) {
                        applyHealth(monster, newHealth, monster.currentBlock);
                        OpponentDeathGraceGuard.onHealthCorrection(newHealth);
                    }
                }
                return SpireReturn.Return();
            } catch (IOException e) {
                RemoteSupport.log("reading the revive packet failed: " + e);
                return SpireReturn.Return();
            }
        }
    }

    /** Absolute HP / block snapshot (10038) now also lands on the mirror monster. */
    @SpirePatch2(clz = HealthSyncAction.class, method = "battleHealthDecode",
            paramtypez = {DataInputStream.class})
    public static class BattleHealthDecodePatch {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(DataInputStream streamHandle) {
            try {
                int health = streamHandle.readInt();
                int block = streamHandle.readInt();
                if (ControlMoster.instance != null) {
                    ControlMoster.instance.currentHealth = health;
                    ControlMoster.instance.currentBlock = block;
                    ControlMoster.instance.healthBarUpdatedEvent();
                } else {
                    applyHealth(opponentMonster(), health, block);
                }
                // 权威血量 > 0 说明对面还活着（复活类遗物/道具生效了），可以撤销挂起的判负
                OpponentDeathGraceGuard.onHealthCorrection(health);
                return SpireReturn.Return();
            } catch (IOException e) {
                RemoteSupport.log("reading the health snapshot failed: " + e);
                return SpireReturn.Return();
            }
        }
    }

    /** Sends my own HP / block whenever it changed, so drifting values are repaired quickly. */
    @SpirePatch2(clz = AbstractRoom.class, method = "update", paramtypez = {})
    public static class HealthSnapshotTicker {
        @SpirePostfixPatch
        public static void postfix() {
            try {
                if (!pvpBattleRunning()) {
                    lastHealth = Integer.MIN_VALUE;
                    lastBlock = Integer.MIN_VALUE;
                    return;
                }
                pushSnapshotNow(SNAPSHOT_INTERVAL_MS);
            } catch (Throwable t) {
                RemoteSupport.log("sending the health snapshot failed: " + t);
            }
        }
    }

    /**
     * 自己受伤后立刻把权威血量发给对面。
     *
     * <p>复活类遗物 / 道具会在 {@code AbstractPlayer.damage} 内部把血量救回来
     * （蜥蜴尾巴那样的 {@code onAttacked}、或者各种模组的一次性复活），但这一下伤害的包
     * 早就按原始数值发出去了，对方屏幕上「我」的血量会归零并直接判负。
     * 这里在受伤结算完的同一帧补一份绝对血量，让对面立刻纠正；
     * 配合 {@link OpponentDeathGraceGuard} 的挂起窗口，任何未知的复活手段都能生效。
     */
    @SpirePatch2(clz = AbstractPlayer.class, method = "damage", paramtypez = {DamageInfo.class})
    public static class PlayerDamageSnapshot {
        @SpirePostfixPatch
        public static void postfix(AbstractPlayer __instance, DamageInfo info) {
            try {
                if (__instance == null || __instance.currentHealth <= 0) {
                    return;
                }
                pushSnapshotNow(50L);
            } catch (Throwable t) {
                RemoteSupport.log("sending the health snapshot after damage failed: " + t);
            }
        }
    }

    /**
     * 立刻补发一次绝对血量 / 格挡快照（带最小间隔限制）。
     *
     * <p>伤害落地后调用它，对方屏幕上我的血条马上就会被纠正成权威值，而不是等下一次
     * 2.5 秒的定时快照——这样一旦某次伤害在两边的计算不一致，读数也不会一直分叉下去。
     */
    static void pushSnapshotNow(long minIntervalMs) {
        if (!pvpBattleRunning() || AbstractDungeon.player == null) {
            return;
        }
        if (AutomaticSocketServer.globalServer == null) {
            return;
        }
        int health = AbstractDungeon.player.currentHealth;
        int block = AbstractDungeon.player.currentBlock;
        if (health == lastHealth && block == lastBlock) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastSnapshotTime < minIntervalMs) {
            return;
        }
        AutomaticSocketServer server = AutomaticSocketServer.getServer();
        if (server == null || server.streamHandle == null) {
            return;
        }
        HealthSyncAction.battleHealthEncode(server.streamHandle);
        server.send();
        lastHealth = health;
        lastBlock = block;
        lastSnapshotTime = now;
    }
}
