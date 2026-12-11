package com.navsysfix;

import com.evacipated.cardcrawl.modthespire.lib.SpireConfig;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.Properties;

/**
 * Loads the saved settings into the fields of NavSysConfigPanel at boot.
 *
 * The config page (EasyConfigPanel) only pushes values into those fields when it
 * is built, which happens when the player opens it. Reading the same SpireConfig
 * file here means a run started without opening the page still uses the saved
 * colours, switches and weights.
 *
 * The fields are enumerated by reflection instead of being listed one by one, so
 * adding a knob to the panel can never leave it out of the boot-time load; the
 * per-field slider bounds from NavSysConfigPanel.ranges() are reused for
 * clamping, so a hand-edited config file cannot push a coefficient out of range.
 */
public final class ConfigRuntime {

    private static final String CONFIG_NAME = "config";

    private ConfigRuntime() {
    }

    public static void load() {
        try {
            Map<String, float[]> ranges = NavSysConfigPanel.ranges();
            Class<?> panel = NavSysConfigPanel.class;
            Properties defaults = new Properties();
            for (Field field : panel.getFields()) {
                if (!isSetting(field)) {
                    continue;
                }
                if (field.getType() == boolean.class) {
                    defaults.setProperty(field.getName(), String.valueOf(field.getBoolean(null)));
                } else if (field.getType() == int.class) {
                    defaults.setProperty(field.getName(), String.valueOf(field.getInt(null)));
                }
            }

            SpireConfig config = new SpireConfig(NavSysConfigPanel.MOD_ID, CONFIG_NAME, defaults);

            for (Field field : panel.getFields()) {
                if (!isSetting(field)) {
                    continue;
                }
                if (field.getType() == boolean.class) {
                    field.setBoolean(null, config.getBool(field.getName()));
                } else if (field.getType() == int.class) {
                    int value = config.getInt(field.getName());
                    field.setInt(null, clamp(value, ranges.get(field.getName())));
                }
            }
        } catch (Throwable ignored) {
            // A broken or unreadable config must never block mod loading;
            // the field defaults keep the patch usable.
        }
        logSettings();
        RoutePainter.invalidate();
    }

    private static boolean isSetting(Field field) {
        int modifiers = field.getModifiers();
        if (!Modifier.isStatic(modifiers) || Modifier.isFinal(modifiers)) {
            return false;
        }
        Class<?> type = field.getType();
        return type == boolean.class || type == int.class;
    }

    private static int clamp(int value, float[] bounds) {
        float min = bounds == null ? 0.0f : bounds[0];
        float max = bounds == null ? 1000.0f : bounds[1];
        return (int) Math.max(min, Math.min(max, value));
    }

    /** One line at boot, so a wrong saved value is visible in the log. */
    private static void logSettings() {
        try {
            basemod.BaseMod.logger.info("NavSysFix config: panel=" + NavSysConfigPanel.showPanel
                    + " safe=" + NavSysConfigPanel.showSafeRoute
                    + " aggro=" + NavSysConfigPanel.showAggroRoute
                    + " tint=" + NavSysConfigPanel.tintPercent
                    + " safeRGB=" + NavSysConfigPanel.safeR + "/" + NavSysConfigPanel.safeG + "/" + NavSysConfigPanel.safeB
                    + " aggroRGB=" + NavSysConfigPanel.aggroR + "/" + NavSysConfigPanel.aggroG + "/" + NavSysConfigPanel.aggroB);
            basemod.BaseMod.logger.info("NavSysFix weights: base="
                    + NavSysConfigPanel.baseElite + "/" + NavSysConfigPanel.baseRest + "/"
                    + NavSysConfigPanel.baseShop + "/" + NavSysConfigPanel.baseQuestion + "/"
                    + NavSysConfigPanel.baseMonster + "/" + NavSysConfigPanel.baseChest
                    + " pref=" + NavSysConfigPanel.prefElite + "/" + NavSysConfigPanel.prefQuestion
                    + "/" + NavSysConfigPanel.prefShop + "/" + NavSysConfigPanel.prefRest
                    + "/" + NavSysConfigPanel.prefMonster
                    + " risk=" + NavSysConfigPanel.riskTolerance
                    + " deck=" + NavSysConfigPanel.deckStrength
                    + " decay=" + NavSysConfigPanel.decayPercent
                    + " hp=" + NavSysConfigPanel.hpLowPercent + "-" + NavSysConfigPanel.hpHighPercent
                    + " gold=" + NavSysConfigPanel.shopGoldTarget
                    + " emerald=" + NavSysConfigPanel.emeraldKeyBonus
                    + " relics=" + NavSysConfigPanel.relicSynergy);
        } catch (Throwable ignored) {
        }
    }
}
