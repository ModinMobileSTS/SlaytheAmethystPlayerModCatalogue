package bwomphzh;

import basemod.BaseMod;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.CharacterStrings;
import com.megacrit.cardcrawl.localization.EventStrings;
import com.megacrit.cardcrawl.localization.OrbStrings;
import com.megacrit.cardcrawl.localization.PotionStrings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import com.megacrit.cardcrawl.localization.UIStrings;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Loads this patch mod's simplified Chinese localization for The Bwomph Mod.
 * The mod itself only looks for localization files inside its own JAR, so the files shipped
 * here are loaded through the class loader as a guaranteed fallback.
 */
public final class ZhStrings {
    private static final String ROOT = "thebwomphmod/localization/zhs/";
    private static boolean loaded = false;

    private ZhStrings() {
    }

    public static boolean isChinese() {
        String lang = Settings.language.name().toLowerCase();
        return lang.startsWith("zh");
    }

    public static void loadAll() {
        if (!isChinese() || loaded) {
            return;
        }
        loaded = true;
        load(CardStrings.class, "CardStrings.json");
        load(CharacterStrings.class, "CharacterStrings.json");
        load(EventStrings.class, "EventStrings.json");
        load(OrbStrings.class, "OrbStrings.json");
        load(PotionStrings.class, "PotionStrings.json");
        load(PowerStrings.class, "PowerStrings.json");
        load(RelicStrings.class, "RelicStrings.json");
        load(UIStrings.class, "UIStrings.json");
    }

    private static void load(Class<?> stringType, String file) {
        String json = read(ROOT + file);
        if (json != null) {
            BaseMod.loadCustomStrings(stringType, json);
        }
    }

    public static String read(String path) {
        InputStream in = null;
        try {
            in = ZhStrings.class.getClassLoader().getResourceAsStream(path);
            if (in == null) {
                return null;
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int count;
            while ((count = in.read(buffer)) > 0) {
                out.write(buffer, 0, count);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return null;
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (Exception ignored) {
                }
            }
        }
    }
}
