package loadoutpatch.powerselect;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.powers.AbstractPower;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import loadout.LoadoutMod;

/**
 * Keeps Loadout's power selection list limited to base game ("vanilla") powers.
 *
 * <p>{@code LoadoutMod.createStuffLists()} copies every power registered in
 * {@code BaseMod.getPowerKeys()} into {@code LoadoutMod.powersToDisplay}. When the power
 * selection screen is opened, {@code PowerSelectScreen.PowerButton} reflectively reads the
 * static field {@code powerStrings} of each entry. Many modded powers do not declare that
 * field (or leave it {@code null}), which makes BaseMod's ReflectionHacks log a full
 * exception/stack trace per power and per screen open. The screen then stalls the render
 * thread with log I/O rather than crashing outright.
 *
 * <p>This patch filters the generated list right after it is built, so only base game power
 * classes that expose usable {@code powerStrings} survive and the screen never tries to
 * reflect over incompatible modded powers.
 */
@SpirePatch2(clz = LoadoutMod.class, method = "createStuffLists", paramtypez = {})
public class PowerListVanillaOnlyPatch {

    /** Every base game power lives in this package tree. */
    private static final String VANILLA_POWER_PREFIX = "com.megacrit.cardcrawl.";

    @SpirePostfixPatch
    public static void Postfix() {
        try {
            ConcurrentHashMap<String, Class<? extends AbstractPower>> powers = LoadoutMod.powersToDisplay;
            if (powers == null) {
                return;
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
            LoadoutMod.logger.info("[LoadoutPowerFix] power list restricted to base game powers; "
                    + toRemove.size() + " modded/unsupported power(s) hidden, "
                    + powers.size() + " power(s) kept.");
        } catch (Throwable t) {
            LoadoutMod.logger.warn("[LoadoutPowerFix] failed to restrict the power list", t);
        }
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
