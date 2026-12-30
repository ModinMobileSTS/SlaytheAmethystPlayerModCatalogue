package somnambulantzhs;

import basemod.BaseMod;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.PotionStrings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import somnambulantmod.SomnambulantMod;

/**
 * The parent mod always loads its English JSON files. Right after it does so,
 * overlay the Simplified Chinese versions (only when the game language is ZHS).
 */
@SpirePatch2(clz = SomnambulantMod.class, method = "receiveEditStrings", paramtypez = {})
public class EditStringsPatch {

    private static final Logger logger = LogManager.getLogger(EditStringsPatch.class.getName());
    private static final String ROOT = "somnambulantzhs/localization/zhs/";

    @SpirePostfixPatch
    public static void postfix() {
        if (!SomnambulantZhs.useChinese()) {
            return;
        }
        load(CardStrings.class, ROOT + "CardStrings.json");
        load(PowerStrings.class, ROOT + "PowerStrings.json");
        load(RelicStrings.class, ROOT + "RelicStrings.json");
        load(PotionStrings.class, ROOT + "PotionStrings.json");
    }

    private static void load(Class<?> type, String path) {
        String json = readResource(path);
        if (json == null) {
            logger.warn("[SomnambulantZhs] Missing localization resource: " + path);
            return;
        }
        try {
            BaseMod.loadCustomStrings(type, json);
            logger.info("[SomnambulantZhs] Loaded Chinese strings: " + path);
        } catch (Exception e) {
            logger.error("[SomnambulantZhs] Failed to load " + path, e);
        }
    }

    private static String readResource(String path) {
        InputStream in = null;
        ClassLoader loader = EditStringsPatch.class.getClassLoader();
        if (loader != null) {
            in = loader.getResourceAsStream(path);
        }
        if (in == null) {
            in = ClassLoader.getSystemResourceAsStream(path);
        }
        if (in == null) {
            return null;
        }
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = in.read(buffer)) > 0) {
                out.write(buffer, 0, read);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            logger.error("[SomnambulantZhs] Failed to read " + path, e);
            return null;
        } finally {
            try {
                in.close();
            } catch (Exception ignored) {
                // ignore
            }
        }
    }
}
