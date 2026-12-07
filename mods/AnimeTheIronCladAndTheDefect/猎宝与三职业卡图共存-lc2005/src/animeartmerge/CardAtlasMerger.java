package animeartmerge;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.evacipated.cardcrawl.modthespire.Loader;
import com.evacipated.cardcrawl.modthespire.ModInfo;
import com.megacrit.cardcrawl.cards.AbstractCard;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.net.URL;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarInputStream;

/**
 * 把「战士哥,鸡煲,观者卡图娘化」(红/蓝/紫/无色) 与「二刺螈猎宝」(绿) 的卡图集页面
 * 在运行时按图集区域合成为一张图，再原地写回游戏已加载的图集纹理。
 *
 * 两个资源包覆盖的是同一批文件 cards/cards.png ~ cards5.png（以及 oldCards/ 下的旧版卡图），
 * 谁后加载谁整页生效，因此另一套角色的卡面会回退成原版。这里改为逐区域取用：
 * 绿色区域(猎宝)用猎宝包，其余区域用主包。
 *
 * 合成结果直接用 glTexSubImage2D 覆盖原有纹理，不新建也不销毁纹理，
 * 避免移动端纹理内存翻倍导致的卡面空白。
 */
public final class CardAtlasMerger {
    private static final String PARENT_MOD_ID = "AnimeTheIronCladAndTheDefect";
    private static final String SILENT_MOD_ID = "AnimeWaifuSilent";

    /** 需要按区域合成的图集：{AbstractCard 中的静态字段名, 图集描述文件路径}。 */
    private static final String[][] ATLAS_TARGETS = {
            {"cardAtlas", "cards/cards.atlas"},
            {"oldCardAtlas", "oldCards/cards.atlas"}
    };

    /** 猎宝包也替换过、但属于无色/诅咒/状态栏的共用卡图，一并取猎宝版本。 */
    private static final Set<String> SILENT_EXTRA_REGIONS = new HashSet<String>(Arrays.asList(
            "colorless/attack/bite",
            "colorless/attack/shiv",
            "colorless/skill/apparition",
            "colorless/skill/bandage_up",
            "curse/ascenders_bane",
            "status/void"));

    private static boolean attempted = false;

    private CardAtlasMerger() {
    }

    public static void merge() {
        if (attempted) {
            return;
        }
        attempted = true;
        try {
            doMerge();
        } catch (Throwable t) {
            log("卡图合并中断，游戏将保持原有卡图: " + t);
        }
    }

    private static void doMerge() throws Exception {
        if (Gdx.gl == null) {
            log("GL 上下文不可用，跳过卡图合并");
            return;
        }
        URL parentJar = findJar(PARENT_MOD_ID, "animetheironclad", "moethespire", "ironclad");
        URL silentJar = findJar(SILENT_MOD_ID, "animewaifusilent", "waifusilent");
        if (parentJar == null) {
            log("未找到主包 AnimeTheIronCladAndTheDefect 的 jar，跳过合并");
            return;
        }
        if (silentJar == null) {
            log("未安装 AnimeWaifuSilent，跳过卡图合并");
            return;
        }
        for (String[] target : ATLAS_TARGETS) {
            try {
                mergeAtlas(target[0], target[1], parentJar, silentJar);
            } catch (Throwable t) {
                log("处理 " + target[1] + " 时出错，跳过该图集: " + t);
            }
        }
    }

    private static void mergeAtlas(String fieldName, String atlasPath, URL parentJar, URL silentJar) throws Exception {
        TextureAtlas atlas = atlas(fieldName);
        if (atlas == null) {
            log("未取到 AbstractCard." + fieldName + "，跳过 " + atlasPath);
            return;
        }
        FileHandle atlasFile = Gdx.files.internal(atlasPath);
        if (!atlasFile.exists()) {
            log("未找到 " + atlasPath + "，跳过该图集");
            return;
        }
        String prefix = atlasPath.substring(0, atlasPath.lastIndexOf('/') + 1);
        List<Page> pages = parseAtlas(atlasFile.readString("UTF-8"));
        if (pages.isEmpty()) {
            log(atlasPath + " 解析为空，跳过该图集");
            return;
        }
        Map<String, Page> pageOfRegion = new HashMap<String, Page>();
        for (Page page : pages) {
            for (Region region : page.regions) {
                pageOfRegion.put(region.name, page);
            }
        }

        Map<Texture, List<TextureAtlas.AtlasRegion>> byTexture =
                new LinkedHashMap<Texture, List<TextureAtlas.AtlasRegion>>();
        for (Object o : atlas.getRegions()) {
            TextureAtlas.AtlasRegion region = (TextureAtlas.AtlasRegion) o;
            Texture tex = region.getTexture();
            if (tex == null) {
                continue;
            }
            List<TextureAtlas.AtlasRegion> group = byTexture.get(tex);
            if (group == null) {
                group = new ArrayList<TextureAtlas.AtlasRegion>();
                byTexture.put(tex, group);
            }
            group.add(region);
        }

        int merged = 0;
        for (Map.Entry<Texture, List<TextureAtlas.AtlasRegion>> entry : byTexture.entrySet()) {
            try {
                if (mergePage(entry.getKey(), entry.getValue(), pageOfRegion, parentJar, silentJar, prefix)) {
                    merged++;
                }
            } catch (Throwable t) {
                log("合成 " + atlasPath + " 的某一页时出错，已跳过: " + t);
            }
        }
        log(atlasPath + " 合并结束: 合成 " + merged + "/" + byTexture.size() + " 个图集页");
    }

    private static boolean mergePage(Texture target,
                                     List<TextureAtlas.AtlasRegion> regions,
                                     Map<String, Page> pageOfRegion,
                                     URL parentJar,
                                     URL silentJar,
                                     String prefix) {
        boolean needsSilent = false;
        Page page = null;
        for (TextureAtlas.AtlasRegion region : regions) {
            if (fromSilentPack(region.name)) {
                needsSilent = true;
            }
            if (page == null && region.name != null) {
                page = pageOfRegion.get(region.name);
            }
        }
        if (!needsSilent || page == null) {
            return false;
        }

        byte[] parentBytes = readEntry(parentJar, prefix + page.name);
        byte[] silentBytes = readEntry(silentJar, prefix + page.name);
        if (parentBytes == null || silentBytes == null) {
            log("图集页 " + page.name + " 在其中一个模组里不存在，跳过");
            return false;
        }

        Pixmap merged = new Pixmap(parentBytes, 0, parentBytes.length);
        Pixmap overlay = null;
        try {
            if (merged.getWidth() != target.getWidth() || merged.getHeight() != target.getHeight()) {
                log("图集页 " + page.name + " 尺寸与游戏图集不一致，跳过");
                return false;
            }
            overlay = new Pixmap(silentBytes, 0, silentBytes.length);
            if (overlay.getWidth() != merged.getWidth() || overlay.getHeight() != merged.getHeight()) {
                log("图集页 " + page.name + " 两个模组尺寸不一致，跳过");
                return false;
            }

            Pixmap.Blending previousBlending = Pixmap.getBlending();
            Pixmap.setBlending(Pixmap.Blending.None);
            int copied = 0;
            try {
                for (TextureAtlas.AtlasRegion region : regions) {
                    if (!fromSilentPack(region.name) || region.rotate) {
                        continue;
                    }
                    int x = region.getRegionX();
                    int y = region.getRegionY();
                    int w = region.getRegionWidth();
                    int h = region.getRegionHeight();
                    if (x < 0 || y < 0 || w <= 0 || h <= 0
                            || x + w > merged.getWidth() || y + h > merged.getHeight()) {
                        continue;
                    }
                    merged.drawPixmap(overlay, x, y, w, h, x, y, w, h);
                    copied++;
                }
            } finally {
                Pixmap.setBlending(previousBlending);
            }

            if (copied == 0) {
                log("图集页 " + page.name + " 没有可合成的猎宝区域，跳过");
                return false;
            }
            if (!upload(target, merged)) {
                return false;
            }
            log("图集页 " + page.name + " 已原地覆盖 " + copied + " 个区域");
            return true;
        } finally {
            merged.dispose();
            if (overlay != null) {
                overlay.dispose();
            }
        }
    }

    /** 直接把像素写进已有纹理（与 Texture 加载时相同的内存行序，故不需要翻转）。 */
    private static boolean upload(Texture texture, Pixmap pixmap) {
        try {
            if (pixmap.getFormat() != Pixmap.Format.RGBA8888) {
                log("图集页像素格式不是 RGBA8888，跳过");
                return false;
            }
            ByteBuffer buffer = pixmap.getPixels();
            buffer.position(0);
            texture.bind();
            Gdx.gl.glTexSubImage2D(GL20.GL_TEXTURE_2D, 0, 0, 0,
                    pixmap.getWidth(), pixmap.getHeight(),
                    pixmap.getGLFormat(), pixmap.getGLType(), buffer);
            Gdx.gl.glBindTexture(GL20.GL_TEXTURE_2D, 0);
            return true;
        } catch (Throwable t) {
            log("写入纹理失败: " + t);
            return false;
        }
    }

    private static boolean fromSilentPack(String regionName) {
        if (regionName == null) {
            return false;
        }
        return regionName.startsWith("green/") || SILENT_EXTRA_REGIONS.contains(regionName);
    }

    private static TextureAtlas atlas(String fieldName) {
        try {
            Field field = AbstractCard.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            return (TextureAtlas) field.get(null);
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * 先按 modid 精确匹配；找不到时再按 mod 名称 / jar 文件名里的关键字匹配，
     * 以便在 PC 上使用不同来源（工坊/本地安装）的同名卡图包时依然能找到。
     */
    private static URL findJar(String modId, String... keywords) {
        ModInfo[] infos = Loader.MODINFOS;
        if (infos == null) {
            return null;
        }
        String wanted = modId == null ? "" : modId.toLowerCase(java.util.Locale.ROOT);
        for (ModInfo info : infos) {
            if (info != null && info.jarURL != null && info.ID != null
                    && wanted.equals(info.ID.toLowerCase(java.util.Locale.ROOT))) {
                return info.jarURL;
            }
        }
        if (keywords == null || keywords.length == 0) {
            return null;
        }
        for (int pass = 0; pass < 2; pass++) {
            for (ModInfo info : infos) {
                if (info == null || info.jarURL == null) {
                    continue;
                }
                String haystack = pass == 0
                        ? ((info.ID == null ? "" : info.ID) + " " + (info.Name == null ? "" : info.Name))
                        : info.jarURL.toString();
                haystack = haystack.toLowerCase(java.util.Locale.ROOT);
                for (String keyword : keywords) {
                    if (keyword != null && haystack.contains(keyword)) {
                        return info.jarURL;
                    }
                }
            }
        }
        return null;
    }

    private static byte[] readEntry(URL jarUrl, String entryName) {
        try {
            if ("file".equals(jarUrl.getProtocol())) {
                File file = new File(jarUrl.toURI());
                if (file.isFile()) {
                    JarFile jar = new JarFile(file);
                    try {
                        JarEntry entry = jar.getJarEntry(entryName);
                        if (entry == null) {
                            return null;
                        }
                        InputStream in = jar.getInputStream(entry);
                        try {
                            return readAll(in);
                        } finally {
                            in.close();
                        }
                    } finally {
                        jar.close();
                    }
                }
                if (file.isDirectory()) {
                    File target = new File(file, entryName);
                    if (!target.isFile()) {
                        return null;
                    }
                    InputStream in = new java.io.FileInputStream(target);
                    try {
                        return readAll(in);
                    } finally {
                        in.close();
                    }
                }
            }
            JarInputStream in = new JarInputStream(jarUrl.openStream());
            try {
                JarEntry entry;
                while ((entry = in.getNextJarEntry()) != null) {
                    if (entryName.equals(entry.getName())) {
                        return readAll(in);
                    }
                }
            } finally {
                in.close();
            }
        } catch (Throwable t) {
            log("读取 " + entryName + " 失败: " + t);
        }
        return null;
    }

    private static byte[] readAll(InputStream in) throws java.io.IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream(1 << 20);
        byte[] buffer = new byte[8192];
        int read;
        while ((read = in.read(buffer)) > 0) {
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }

    private static List<Page> parseAtlas(String text) {
        List<Page> pages = new ArrayList<Page>();
        Page page = null;
        Region region = null;
        for (String raw : text.split("\n")) {
            if (raw == null) {
                continue;
            }
            String line = raw.trim();
            if (line.isEmpty()) {
                continue;
            }
            boolean indented = Character.isWhitespace(raw.charAt(0)) || raw.charAt(0) == '\t';
            if (!indented) {
                if (line.endsWith(".png")) {
                    page = new Page(line);
                    pages.add(page);
                    region = null;
                } else if (page != null) {
                    region = new Region(line);
                    page.regions.add(region);
                }
                continue;
            }
            if (page == null) {
                continue;
            }
            if (line.startsWith("xy:")) {
                int[] parts = splitPair(line.substring(3));
                if (region != null && parts != null) {
                    region.x = parts[0];
                    region.y = parts[1];
                }
            } else if (line.startsWith("size:")) {
                int[] parts = splitPair(line.substring(5));
                if (parts == null) {
                    continue;
                }
                if (region == null) {
                    page.width = parts[0];
                    page.height = parts[1];
                } else if (region.width <= 0) {
                    region.width = parts[0];
                    region.height = parts[1];
                }
            }
        }
        return pages;
    }

    private static int[] splitPair(String value) {
        int comma = value.indexOf(',');
        if (comma < 0) {
            return null;
        }
        try {
            return new int[]{
                    Integer.parseInt(value.substring(0, comma).trim()),
                    Integer.parseInt(value.substring(comma + 1).trim())
            };
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static void log(String message) {
        System.out.println("[CardArtMerge] " + message);
    }

    private static final class Page {
        final String name;
        final List<Region> regions = new ArrayList<Region>();
        int width;
        int height;

        Page(String name) {
            this.name = name;
        }
    }

    private static final class Region {
        final String name;
        int x;
        int y;
        int width;
        int height;

        Region(String name) {
            this.name = name;
        }
    }
}
