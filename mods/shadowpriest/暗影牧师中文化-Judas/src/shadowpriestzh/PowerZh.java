package shadowpriestzh;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.megacrit.cardcrawl.powers.AbstractPower;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Reads the Chinese power names/descriptions from PowerStrings.json and applies
 * them to power instances. All text lives in the UTF-8 resource file so the Java
 * sources stay pure ASCII.
 */
public final class PowerZh {

    /** Tries the packaged layout and the raw workspace layout. */
    private static final String[] ROOTS = {
            "/shadowpriestzh/localization/zhs/",
            "/resources/shadowpriestzh/localization/zhs/"
    };

    private static final Map<String, JsonObject> DATA = new HashMap<String, JsonObject>();
    private static boolean loaded;

    private PowerZh() {
    }

    private static synchronized void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        for (String root : ROOTS) {
            if (loadFrom(root + "PowerStrings.json")) {
                return;
            }
        }
    }

    private static boolean loadFrom(String path) {
        InputStream in = null;
        try {
            in = PowerZh.class.getResourceAsStream(path);
            if (in == null) {
                return false;
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
            JsonObject root = new JsonParser()
                    .parse(new String(out.toByteArray(), StandardCharsets.UTF_8))
                    .getAsJsonObject();
            for (Map.Entry<String, JsonElement> e : root.entrySet()) {
                JsonElement v = e.getValue();
                if (v != null && v.isJsonObject()) {
                    DATA.put(e.getKey(), v.getAsJsonObject());
                }
            }
            return true;
        } catch (Throwable ignored) {
            // Missing or unreadable resource: leave the English text untouched.
            return false;
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static JsonObject entry(String id) {
        load();
        JsonObject o = DATA.get(id);
        if (o == null && id != null) {
            int i = id.lastIndexOf(':');
            if (i > 0) {
                o = DATA.get(id.substring(0, i));
            }
        }
        return o;
    }

    private static String fill(String s, Object... args) {
        if (args != null) {
            for (int i = 0; i < args.length; i++) {
                s = s.replace("{" + i + "}", String.valueOf(args[i]));
            }
        }
        return s;
    }

    public static String name(String id, Object... args) {
        JsonObject o = entry(id);
        if (o == null || !o.has("NAME")) {
            return null;
        }
        return fill(o.get("NAME").getAsString(), args);
    }

    public static String descOf(String id, String key, Object... args) {
        JsonObject o = entry(id);
        if (o == null || !o.has(key)) {
            return null;
        }
        return fill(o.get(key).getAsString(), args);
    }

    public static String desc(String id, Object... args) {
        return descOf(id, "DESCRIPTION", args);
    }

    /** Sets name and the standard DESCRIPTION. */
    public static void set(AbstractPower p, String id, Object... args) {
        setName(p, id);
        setDesc(p, id, "DESCRIPTION", args);
    }

    public static void setName(AbstractPower p, String id, Object... args) {
        String n = name(id, args);
        if (n != null) {
            p.name = n;
        }
    }

    public static void setDesc(AbstractPower p, String id, String key, Object... args) {
        String d = descOf(id, key, args);
        if (d != null) {
            p.description = d;
        }
    }
}
