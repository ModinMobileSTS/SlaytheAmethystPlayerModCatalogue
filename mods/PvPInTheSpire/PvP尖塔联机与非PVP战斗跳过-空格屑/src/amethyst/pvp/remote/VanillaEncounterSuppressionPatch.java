package amethyst.pvp.remote;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.MonsterHelper;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.monsters.MonsterGroup;
import pvp_in_the_spire.dungeon.FakeEnding;

/**
 * Never lets a vanilla encounter start inside the PvP dungeon of PvP In The Spire.
 *
 * <p>The PvP maps only contain shops, campfires, chests and events, and the only real battle is the
 * opponent of the PvP room. Vanilla monsters still leaked into the dungeon through the two vanilla
 * encounter factories: {@code MonsterHelper.getEncounter} (used by events whose branch starts a
 * fight, for example the modded "Dead Adventurer" style event that fights a Looter) and
 * {@code AbstractDungeon.getMonsterForRoomCreation} (used by a plain {@code MonsterRoom}, for
 * example when a map node ends up without a room).
 *
 * <p>Every such vanilla monster is a plain {@code AbstractMonster}: the network layer can only
 * describe the local player and the opponent's player monster, so buffing, damaging or killing one
 * of them used to crash the game with a {@code ClassCastException} in {@code creatureEncode}
 * (reported for Chosen and Looter). Both factories are therefore replaced by an empty monster
 * group while the PvP dungeon is active, which makes the room count as already cleared: the normal
 * victory flow runs and the usual gold / card / potion rewards are granted without a fight.
 *
 * <p>The opponent of a real PvP battle never comes from these factories (the parent mod builds it
 * from {@code PlayerManager}, {@code PlayerMonster} / {@code ControlMoster} instead), so PvP
 * battles are not affected.
 */
public final class VanillaEncounterSuppressionPatch {

    private VanillaEncounterSuppressionPatch() {
    }

    private static MonsterGroup emptyGroup() {
        return new MonsterGroup(new AbstractMonster[0]);
    }

    private static boolean pvpDungeonActive() {
        return CardCrawlGame.dungeon instanceof FakeEnding;
    }

    /**
     * Encounter keys that belong to the PvP battle itself. The parent mod answers these with the
     * opponent group, so they must not be suppressed here: only vanilla encounters are dropped.
     */
    private static boolean isPvpEncounter(String key) {
        return "ControlMoster".equals(key) || "The Heart".equals(key);
    }

    /** Event driven fights, e.g. {@code MonsterHelper.getEncounter("Dead Adventurer")}. */
    @SpirePatch2(clz = MonsterHelper.class, method = "getEncounter", paramtypez = {String.class})
    public static class EventEncounterPatch {
        @SpirePrefixPatch
        public static SpireReturn<MonsterGroup> prefix(String key) {
            if (!pvpDungeonActive() || isPvpEncounter(key)) {
                return SpireReturn.Continue();
            }
            RemoteSupport.log("suppressed the vanilla encounter '" + key
                    + "' in the PvP dungeon, the event is resolved without a fight");
            return SpireReturn.Return(emptyGroup());
        }
    }

    /** Plain monster rooms (no opponent inside), including nodes that lost their room. */
    @SpirePatch2(clz = AbstractDungeon.class, method = "getMonsterForRoomCreation", paramtypez = {})
    public static class MonsterRoomEncounterPatch {
        @SpirePrefixPatch
        public static SpireReturn<MonsterGroup> prefix(AbstractDungeon __instance) {
            if (!pvpDungeonActive()) {
                return SpireReturn.Continue();
            }
            RemoteSupport.log("suppressed a vanilla monster room in the PvP dungeon,"
                    + " the room is resolved without a fight");
            return SpireReturn.Return(emptyGroup());
        }
    }
}
