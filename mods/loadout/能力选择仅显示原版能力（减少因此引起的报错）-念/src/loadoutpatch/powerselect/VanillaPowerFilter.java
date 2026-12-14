package loadoutpatch.powerselect;

import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import loadout.LoadoutMod;

/**
 * Removes non base game powers (and base game powers that cannot be displayed) from
 * {@code LoadoutMod.powersToDisplay}.
 *
 * <p>{@code LoadoutMod.createStuffLists()} copies every key of {@code BaseMod.getPowerKeys()}
 * into that map, and mods can also register powers through {@code BaseMod.addPower} at any
 * later moment (for example while a run or a card pack loads), so the map may contain modded
 * powers no matter when it is inspected. When the power selection screen is built,
 * {@code PowerSelectScreen.PowerButton} reflectively reads the static field
 * {@code powerStrings} of every entry: modded powers that do not declare that field make
 * BaseMod's ReflectionHacks log a full exception and stack trace (and then throw an NPE while
 * reading the missing field), which floods the log and makes the screen hang.
 *
 * <p>Only base game power classes that expose a usable {@code powerStrings} value are kept, so
 * both the power list generation and the screen construction stay free of those reflections.
 */
public final class VanillaPowerFilter {

    /** Every base game power lives in this package tree. */
    private static final String VANILLA_POWER_PREFIX = "com.megacrit.cardcrawl.";

    private VanillaPowerFilter() {
    }

    /**
     * Cleans {@link LoadoutMod#powersToDisplay} in place.
     *
     * @return how many entries were removed
     */
    public static int apply() {
        ConcurrentHashMap<String, Class<? extends AbstractPower>> powers = LoadoutMod.powersToDisplay;
        if (powers == null) {
            return 0;
        }
        List<String> toRemove = new ArrayList<>();
        for (Map.Entry<String, Class<? extends AbstractPower>> entry : powers.entrySet()) {
            if (!keep(entry.getValue())) {
                toRemove.add(entry.getKey());
            }
        }
        for (String id : toRemove) {
            powers.remove(id);
        }
        return toRemove.size();
    }

    public static int size() {
        ConcurrentHashMap<String, Class<? extends AbstractPower>> powers = LoadoutMod.powersToDisplay;
        return powers == null ? 0 : powers.size();
    }

    private static boolean keep(Class<?> powerClass) {
        if (powerClass == null) {
            return false;
        }
        if (!powerClass.getName().startsWith(VANILLA_POWER_PREFIX)) {
            return false;
        }
        return hasUsablePowerStrings(powerClass);
    }

    /**
     * Mirrors the lookup performed by {@code PowerButton}: the field may be declared in the
     * power class itself, so walk the hierarchy. No logging here on purpose, to avoid the
     * BaseMod ReflectionHacks error spam this patch is meant to remove.
     */
    private static boolean hasUsablePowerStrings(Class<?> powerClass) {
        for (Class<?> clazz = powerClass; clazz != null && clazz != Object.class; clazz = clazz.getSuperclass()) {
            try {
                Field field = clazz.getDeclaredField("powerStrings");
                field.setAccessible(true);
                return field.get(null) instanceof PowerStrings;
            } catch (NoSuchFieldException nsfe) {
                // keep looking in the superclass
            } catch (Throwable t) {
                return false;
            }
        }
        return false;
    }
}
