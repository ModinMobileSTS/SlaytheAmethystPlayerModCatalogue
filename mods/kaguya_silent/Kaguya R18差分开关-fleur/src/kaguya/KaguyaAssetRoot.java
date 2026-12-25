package kaguya;

import java.io.IOException;
import java.net.JarURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Robust locator for the external KaguyaSilent_assets folder.
 *
 * On Android the parent mod's own root() fails when the mod class has no
 * ProtectionDomain CodeSource (it then falls back to the relative
 * "mods/KaguyaSilent_assets", which does not exist). Resolve the jar location
 * from the class resource URL instead.
 */
public final class KaguyaAssetRoot {
    private static final String ASSET_DIR = "KaguyaSilent_assets";
    private static volatile Path cached;

    private KaguyaAssetRoot() {
    }

    static Path resolve(Path original) {
        if (original != null && Files.isDirectory(original)) {
            cached = original;
            return original;
        }
        Path value = cached;
        if (value != null && Files.isDirectory(value)) {
            return value;
        }
        value = find();
        if (value != null) {
            cached = value;
            System.out.println("[Kaguya] Assets root resolved: " + value);
            return value;
        }
        return original;
    }

    private static Path find() {
        try {
            URL resource = KaguyaSelect.class.getResource("/kaguya/KaguyaSelect.class");
            if (resource != null) {
                Path jar = jarPath(resource);
                if (jar != null && jar.getParent() != null) {
                    Path candidate = jar.getParent().resolve(ASSET_DIR);
                    if (Files.isDirectory(candidate)) {
                        return candidate;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            URL location = KaguyaSelect.class.getProtectionDomain().getCodeSource().getLocation();
            if (location != null) {
                Path candidate = Paths.get(location.toURI()).getParent().resolve(ASSET_DIR);
                if (Files.isDirectory(candidate)) {
                    return candidate;
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            Path candidate = Paths.get("mods", ASSET_DIR);
            if (Files.isDirectory(candidate)) {
                return candidate;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Path jarPath(URL resource) {
        if ("jar".equals(resource.getProtocol())) {
            try {
                JarURLConnection connection = (JarURLConnection) resource.openConnection();
                URL jarUrl = connection.getJarFileURL();
                if ("file".equals(jarUrl.getProtocol())) {
                    return Paths.get(jarUrl.toURI());
                }
            } catch (IOException | RuntimeException | java.net.URISyntaxException ignored) {
            }
            String text = resource.toString();
            int bang = text.indexOf("!/");
            if (text.startsWith("jar:") && bang > 4) {
                String fileUrl = text.substring(4, bang);
                try {
                    return Paths.get(URI.create(fileUrl));
                } catch (RuntimeException ignored) {
                }
            }
        }
        if ("file".equals(resource.getProtocol())) {
            try {
                return Paths.get(resource.toURI());
            } catch (RuntimeException | java.net.URISyntaxException ignored) {
            }
        }
        return null;
    }
}
