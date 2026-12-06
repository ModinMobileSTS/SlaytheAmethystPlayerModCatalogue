package amethyst.pvp.remote;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.monsters.MonsterGroup;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import pvp_in_the_spire.character.ControlMoster;
import pvp_in_the_spire.character.PlayerMonster;
import pvp_in_the_spire.dungeon.FakeEnding;

/**
 * Resolves every non-PvP battle inside the mod's dungeon instead of fighting it.
 *
 * <p>The PvP maps only contain shops, events, chests and campfires, but a few events (and the
 * "friend monster" feature) still pull vanilla monsters into combat, which is both pointless in
 * this mod and the source of the {@code creatureEncode} ClassCastException. As soon as such a
 * battle is really running, all of its monsters are killed so that the vanilla victory flow opens
 * the normal reward screen (gold / card / potion, plus the relic for elites).
 *
 * <p>Battles that contain the opponent ({@link PlayerMonster} or {@link ControlMoster}) are never
 * touched.
 */
@SpirePatch2(clz = AbstractRoom.class, method = "update", paramtypez = {})
public class NonPvpCombatAutoWinPatch {

    private static final Set<MonsterGroup> RESOLVED =
            Collections.newSetFromMap(new IdentityHashMap<MonsterGroup, Boolean>());

    @SpirePostfixPatch
    public static void postfix(AbstractRoom __instance) {
        try {
            if (__instance == null || __instance.phase != AbstractRoom.RoomPhase.COMBAT) {
                return;
            }
            if (!(CardCrawlGame.dungeon instanceof FakeEnding)) {
                // Only the PvP dungeon: normal runs keep their battles.
                return;
            }
            if (AbstractDungeon.isScreenUp || AbstractDungeon.isFadingOut) {
                return;
            }
            if (AbstractRoom.waitTimer > 0.0f
                    || AbstractDungeon.actionManager.currentAction != null
                    || !AbstractDungeon.actionManager.actions.isEmpty()) {
                // Wait until the battle start sequence has finished.
                return;
            }
            MonsterGroup group = __instance.monsters;
            if (group == null || group.monsters.isEmpty()) {
                return;
            }
            if (RESOLVED.contains(group) || containsOpponent(group)) {
                return;
            }
            RESOLVED.add(group);
            int killed = 0;
            for (AbstractMonster monster : group.monsters) {
                if (monster == null || monster.isDead || monster.isDying) {
                    continue;
                }
                monster.currentHealth = 0;
                monster.die();
                ++killed;
            }
            if (killed > 0) {
                RemoteSupport.log("skipped a non-PvP battle (" + killed
                        + " monsters), the normal rewards are granted");
            }
        } catch (Throwable t) {
            RemoteSupport.log("skipping the non-PvP battle failed: " + t);
        }
    }

    private static boolean containsOpponent(MonsterGroup group) {
        for (AbstractMonster monster : group.monsters) {
            if (monster instanceof PlayerMonster || monster instanceof ControlMoster) {
                return true;
            }
        }
        return false;
    }
}
