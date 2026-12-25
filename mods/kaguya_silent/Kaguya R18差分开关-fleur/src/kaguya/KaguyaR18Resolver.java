package kaguya;

import com.evacipated.cardcrawl.mod.texturereplacer.TextureReplacer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Picks the best available art variant. The R18 asset folders may be absent
 * (or the combined R18 + neko folder may be absent) in the installed asset
 * pack, so every variant lookup falls back to the closest existing folder
 * instead of breaking the skin.
 */
public final class KaguyaR18Resolver {
    private static final ConcurrentHashMap<String, String> CACHE = new ConcurrentHashMap<>();
    private static final String PACK_ID = "kaguya-silent-scenes";
    private static final String[] SCENE_FILES = {
        "silent1.png", "silent2.png", "silent3.png"
    };

    private KaguyaR18Resolver() {
    }

    private static List<String> candidates(String preferred, String prefix, String suffix, boolean nsfw, boolean neko, String r18Prefix) {
        List<String> list = new ArrayList<>();
        if (preferred != null) {
            list.add(preferred);
        }
        if (nsfw && neko) {
            list.add(r18Prefix + suffix);
            list.add(prefix + suffix);
            list.add(r18Prefix);
            list.add(prefix);
        } else if (nsfw) {
            list.add(r18Prefix);
            list.add(prefix);
        } else if (neko) {
            list.add(prefix + suffix);
            list.add(prefix);
        } else {
            list.add(prefix);
        }
        return list;
    }

    static String select(String preferred) {
        if (preferred == null) {
            return null;
        }
        String key = "select:" + preferred;
        String cached = CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        boolean nsfw = preferred.startsWith("select_nsfw");
        boolean neko = preferred.endsWith("_neko");
        String result = preferred;
        for (String variant : candidates(preferred, "select", "_neko", nsfw, neko, "select_nsfw")) {
            if (Files.isRegularFile(KaguyaSelect.root().resolve(variant).resolve("select.properties"))) {
                result = variant;
                break;
            }
        }
        CACHE.put(key, result);
        return result;
    }

    static String battle(String preferred) {
        if (preferred == null) {
            return null;
        }
        String key = "battle:" + preferred;
        String cached = CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        boolean nsfw = preferred.contains("r18");
        boolean neko = preferred.endsWith("neko");
        String result = preferred;
        Path base = KaguyaSelect.root().resolve("characters").resolve("theSilent");
        for (String variant : candidates(preferred, "idle", "_neko", nsfw, neko, "idle_r18")) {
            if (Files.isRegularFile(base.resolve(variant).resolve("skeleton.atlas"))) {
                result = variant;
                break;
            }
        }
        CACHE.put(key, result);
        return result;
    }

    static String merchant(String preferred) {
        if (preferred == null) {
            return null;
        }
        String key = "merchant:" + preferred;
        String cached = CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        boolean nsfw = preferred.startsWith("merchant_r18");
        boolean neko = preferred.endsWith("_neko");
        String result = preferred;
        for (String variant : candidates(preferred, "merchant", "_neko", nsfw, neko, "merchant_r18")) {
            if (Files.isRegularFile(KaguyaSelect.root().resolve(variant).resolve("skeleton.atlas"))) {
                result = variant;
                break;
            }
        }
        CACHE.put(key, result);
        return result;
    }

    static String rest(String preferred) {
        if (preferred == null) {
            return null;
        }
        String key = "rest:" + preferred;
        String cached = CACHE.get(key);
        if (cached != null) {
            return cached;
        }
        boolean nsfw = preferred.startsWith("rest_r18");
        String act = preferred;
        int slash = preferred.indexOf('/');
        if (slash >= 0) {
            act = preferred.substring(slash);
        }
        String result = preferred;
        List<String> list = new ArrayList<>();
        if (nsfw) {
            list.add("rest_r18" + act);
            list.add("rest" + act);
        } else {
            list.add("rest" + act);
        }
        for (String folder : list) {
            if (Files.isRegularFile(KaguyaSelect.root().resolve(folder).resolve("skeleton.atlas"))) {
                result = folder;
                break;
            }
        }
        CACHE.put(key, result);
        return result;
    }

    /**
     * True when the installed asset pack ships any R18 artwork folder.
     */
    static boolean hasR18Assets() {
        String[] folders = {
            "select_nsfw",
            "select_nsfw_neko",
            "characters/theSilent/idle_r18",
            "characters/theSilent/idle_r18neko",
            "merchant_r18",
            "merchant_r18_neko",
            "rest_r18",
            "scenes_r18"
        };
        for (String folder : folders) {
            if (Files.isDirectory(KaguyaSelect.root().resolve(folder))) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasScenes(String folder) {
        Path dir = KaguyaSelect.root().resolve(folder);
        if (!Files.isDirectory(dir)) {
            return false;
        }
        for (String name : SCENE_FILES) {
            if (Files.isRegularFile(dir.resolve(name))) {
                return true;
            }
        }
        return false;
    }

    private static void registerPack(String folder) {
        Path dir = KaguyaSelect.root().resolve(folder);
        TextureReplacer.TexPack pack = new TextureReplacer.TexPack(PACK_ID, "\u6e21\u9e26\u75ab\u533b \u8425\u706b");
        List<TextureReplacer.TexPack> packs = TextureReplacer.INSTANCE.getPacks$texturereplacer();
        packs.removeIf(existing -> PACK_ID.equals(existing.getId()));
        Path target = Paths.get("images", "scenes");
        int count = 0;
        for (String name : SCENE_FILES) {
            Path file = dir.resolve(name);
            if (!Files.isRegularFile(file)) {
                continue;
            }
            pack.set(target.resolve(name), file);
            count++;
        }
        packs.add(pack);
        System.out.println("[Kaguya] Campfire scenes registered (fallback folder " + folder + "): " + count);
    }

    /**
     * Returns true when this call already registered a fallback pack (so the
     * parent registration should be skipped).
     */
    static boolean registerFallbackIfNeeded() {
        boolean nsfw = KaguyaInit.nsfw;
        String preferred = nsfw ? "scenes_r18" : "scenes";
        if (hasScenes(preferred)) {
            return false;
        }
        String fallback = nsfw ? "scenes" : "scenes_r18";
        if (!hasScenes(fallback)) {
            return false;
        }
        registerPack(fallback);
        return true;
    }
}
