package somnambulantzhs;

import com.evacipated.cardcrawl.modthespire.Loader;
import com.evacipated.cardcrawl.modthespire.ModInfo;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import java.io.File;
import java.lang.reflect.Modifier;
import java.net.JarURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.security.CodeSource;
import java.security.ProtectionDomain;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import somnambulantmod.SomnambulantMod;
import somnambulantmod.Util.ReflectionUtils;

/**
 * The parent mod discovers its card classes by scanning its own jar through
 * Java's CodeSource. When patch mods are loaded, the runtime can hand out
 * classes whose CodeSource has no location, which crashed the game during
 * startup (NullPointerException inside ReflectionUtils).
 *
 * This patch keeps the original behaviour whenever a location is available and
 * otherwise performs the same scan (public, concrete subclasses inside the
 * parent mod's package) using the jar/classpath resources directly.
 */
@SpirePatch2(
        clz = ReflectionUtils.class,
        method = "instantiateAllConcreteSomnambulantModSubclasses",
        paramtypez = {Class.class}
)
public class ReflectionScanPatch {

    private static final Logger logger = LogManager.getLogger(ReflectionScanPatch.class.getName());
    private static final String PARENT_MOD_ID = "SomnambulantMod";
    private static final String PACKAGE_PATH = "somnambulantmod/";
    private static final String PACKAGE_NAME = "somnambulantmod.";
    private static final String ANCHOR_RESOURCE = "somnambulantmod/SomnambulantMod.class";

    private static final HashMap<String, ArrayList<String>> NAME_CACHE = new HashMap<String, ArrayList<String>>();
    private static boolean fallbackLogged = false;

    @SpirePrefixPatch
    public static SpireReturn<List> prefix(Class<?> baseSomnambulantModClass) {
        if (hasCodeSourceLocation()) {
            return SpireReturn.Continue();
        }
        try {
            List<Object> instances = instantiate(baseSomnambulantModClass);
            if (!fallbackLogged) {
                fallbackLogged = true;
                logger.info("[SomnambulantZhs] Class scan without CodeSource, found "
                        + instances.size() + " concrete " + baseSomnambulantModClass.getName() + " classes");
            }
            return SpireReturn.Return(instances);
        } catch (Throwable t) {
            logger.error("[SomnambulantZhs] Fallback class scan failed", t);
            return SpireReturn.Continue();
        }
    }

    private static boolean hasCodeSourceLocation() {
        try {
            ProtectionDomain domain = SomnambulantMod.class.getProtectionDomain();
            if (domain == null) {
                return false;
            }
            CodeSource source = domain.getCodeSource();
            return source != null && source.getLocation() != null;
        } catch (Throwable t) {
            return false;
        }
    }

    private static List<Object> instantiate(Class<?> baseClass) throws Exception {
        ArrayList<String> names = candidateNames();
        ClassLoader loader = baseClass.getClassLoader();
        if (loader == null) {
            loader = SomnambulantMod.class.getClassLoader();
        }
        ArrayList<Object> instances = new ArrayList<Object>();
        for (String name : names) {
            Class<?> cls;
            try {
                cls = Class.forName(name, false, loader);
            } catch (Throwable t) {
                continue;
            }
            int modifiers = cls.getModifiers();
            if (cls.isInterface() || Modifier.isAbstract(modifiers) || !Modifier.isPublic(modifiers)) {
                continue;
            }
            if (!baseClass.isAssignableFrom(cls)) {
                continue;
            }
            try {
                instances.add(cls.newInstance());
            } catch (Exception e) {
                throw new RuntimeException("Exception while instantiating " + cls.getName()
                        + " (no default ctor?)", e);
            }
        }
        return instances;
    }

    private static ArrayList<String> candidateNames() {
        synchronized (NAME_CACHE) {
            ArrayList<String> cached = NAME_CACHE.get(PACKAGE_PATH);
            if (cached != null) {
                return cached;
            }
        }
        ArrayList<String> names = new ArrayList<String>();
        try {
            collectFromResource(names);
        } catch (Throwable t) {
            logger.warn("[SomnambulantZhs] Resource based scan failed", t);
        }
        if (names.isEmpty()) {
            try {
                collectFromModInfo(names);
            } catch (Throwable t) {
                logger.warn("[SomnambulantZhs] ModInfo based scan failed", t);
            }
        }
        synchronized (NAME_CACHE) {
            NAME_CACHE.put(PACKAGE_PATH, names);
        }
        return names;
    }

    private static void collectFromResource(List<String> names) throws Exception {
        URL url = null;
        ClassLoader loader = SomnambulantMod.class.getClassLoader();
        if (loader != null) {
            url = loader.getResource(ANCHOR_RESOURCE);
        }
        if (url == null) {
            url = ClassLoader.getSystemResource(ANCHOR_RESOURCE);
        }
        if (url == null) {
            return;
        }
        collectFromUrl(url, names);
    }

    private static void collectFromModInfo(List<String> names) {
        ModInfo[] infos = Loader.MODINFOS;
        if (infos == null) {
            return;
        }
        for (ModInfo info : infos) {
            if (info == null || info.jarURL == null) {
                continue;
            }
            if (!PARENT_MOD_ID.equalsIgnoreCase(info.ID)) {
                continue;
            }
            try {
                collectFromUrl(info.jarURL, names);
            } catch (Throwable t) {
                logger.warn("[SomnambulantZhs] Failed to scan " + info.jarURL, t);
            }
        }
    }

    private static void collectFromUrl(URL url, List<String> names) throws Exception {
        String protocol = url.getProtocol();
        if ("jar".equals(protocol)) {
            URLConnection connection = url.openConnection();
            if (connection instanceof JarURLConnection) {
                JarURLConnection jarConnection = (JarURLConnection) connection;
                jarConnection.setUseCaches(true);
                JarFile jar = jarConnection.getJarFile();
                Enumeration<JarEntry> entries = jar.entries();
                while (entries.hasMoreElements()) {
                    addIfCandidate(entries.nextElement().getName(), names);
                }
            }
        } else if ("file".equals(protocol)) {
            File file = new File(url.toURI());
            if (file.isDirectory()) {
                File pkgDir = new File(file, "somnambulantmod");
                collectFromDirectory(pkgDir, PACKAGE_NAME, names);
            } else {
                JarFile jar = new JarFile(file);
                try {
                    Enumeration<JarEntry> entries = jar.entries();
                    while (entries.hasMoreElements()) {
                        addIfCandidate(entries.nextElement().getName(), names);
                    }
                } finally {
                    jar.close();
                }
            }
        }
    }

    private static void collectFromDirectory(File dir, String packagePrefix, List<String> names) {
        if (dir == null || !dir.isDirectory()) {
            return;
        }
        File[] children = dir.listFiles();
        if (children == null) {
            return;
        }
        for (File child : children) {
            if (child.isDirectory()) {
                collectFromDirectory(child, packagePrefix + child.getName() + ".", names);
            } else if (child.getName().endsWith(".class")) {
                String simple = child.getName().substring(0, child.getName().length() - 6);
                names.add(packagePrefix + simple);
            }
        }
    }

    private static void addIfCandidate(String entryName, List<String> names) {
        if (entryName == null) {
            return;
        }
        if (!entryName.startsWith(PACKAGE_PATH) || !entryName.endsWith(".class")) {
            return;
        }
        String className = entryName.substring(0, entryName.length() - 6).replace('/', '.');
        if (className.indexOf('$') >= 0) {
            return;
        }
        names.add(className);
    }
}
