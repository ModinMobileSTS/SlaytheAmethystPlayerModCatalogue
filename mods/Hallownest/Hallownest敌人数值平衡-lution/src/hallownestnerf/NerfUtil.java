package hallownestnerf;

import basemod.ReflectionHacks;
import com.megacrit.cardcrawl.cards.DamageInfo;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;

/**
 * Helpers used by the Hallownest balance patches.
 *
 * Every value is applied right after a monster's constructor finished, so the
 * numbers are in place before the first intent is rolled and before the
 * monster is shown in the room.
 */
public final class NerfUtil {

    /** Act 1 of the Hallownest mod. */
    public static final String ACT1_DUNGEON_ID = "Hallownest:Greenpath";

    private NerfUtil() {
    }

    /** True while a Greenpath (first act) combat is being set up. */
    public static boolean inFirstAct() {
        return ACT1_DUNGEON_ID.equals(AbstractDungeon.id);
    }

    /**
     * Scales current/max HP by the given factor. The monster is created at full
     * health, so both fields get the same value. Ascension / RNG variance is
     * kept because the already rolled value is scaled instead of replaced.
     */
    public static void scaleHp(AbstractMonster monster, float factor) {
        if (monster == null) {
            return;
        }
        int scaled = Math.max(1, Math.round(monster.maxHealth * factor));
        monster.maxHealth = scaled;
        monster.currentHealth = scaled;
    }

    /** Writes a private/protected int field of a Hallownest monster. */
    public static void setInt(Object target, Class<?> clazz, String field, int value) {
        ReflectionHacks.setPrivate(target, clazz, field, Integer.valueOf(value));
    }

    /** Replaces the base damage of one entry of AbstractMonster#damage. */
    public static void setDamage(AbstractMonster monster, int index, int value) {
        if (monster == null || index < 0 || index >= monster.damage.size()) {
            return;
        }
        DamageInfo info = monster.damage.get(index);
        ReflectionHacks.setPrivate(info, DamageInfo.class, "base", Integer.valueOf(value));
        ReflectionHacks.setPrivate(info, DamageInfo.class, "output", Integer.valueOf(value));
    }
}
