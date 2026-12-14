package rachelcompat;

import com.badlogic.gdx.files.FileHandle;
import java.io.InputStream;
import java.net.URL;

/**
 * FileHandle for an asset that lives inside the RachelDefectSkin jar (e.g. "tower1_ui/cracked_core_hud.png").
 *
 * <p>The original mod used an anonymous FileHandle subclass created with {@code new FileHandle(path)} and only
 * overrode {@link #read()}. That handle is FileType.Absolute with a jar-relative path, so {@link #exists()} and
 * {@link #length()} consulted the real file system and reported "missing". Vanilla libGDX never asked, but
 * RamSaver's replacement Texture constructor validates {@code file.exists()} and throws
 * "Couldn't load file: ..." for such handles.</p>
 *
 * <p>This class keeps the original identity (same {@link #type()}, {@link #path()}, {@link #name()} and
 * {@link #extension()}, so RamSaver texture keys and audio loading are unchanged) while making
 * {@link #exists()}, {@link #length()} and {@link #read()} agree with the classpath resource.</p>
 */
public final class RachelResourceHandle extends FileHandle {
    private static final String RESOURCE_PREFIX = "/rachel/";

    private static Class<?> anchor;

    private final String resourcePath;

    public RachelResourceHandle(String path) {
        super(path);
        this.resourcePath = path;
    }

    /**
     * The RachelDefectSkin class that owns the resources, used so lookups go through the class loader that can
     * actually see the parent mod jar. Klasse resolution is lazy: resource() runs while rachel.Assets itself is
     * still being constructed.
     */
    private static Class<?> anchor() {
        Class<?> cached = anchor;
        if (cached != null) {
            return cached;
        }
        Class<?> resolved;
        try {
            resolved = Class.forName("rachel.Assets", false, RachelResourceHandle.class.getClassLoader());
        } catch (Throwable ignored) {
            resolved = RachelResourceHandle.class;
        }
        anchor = resolved;
        return resolved;
    }

    private URL url() {
        try {
            return anchor().getResource(RESOURCE_PREFIX + resourcePath);
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Override
    public InputStream read() {
        InputStream stream = anchor().getResourceAsStream(RESOURCE_PREFIX + resourcePath);
        if (stream == null) {
            throw new IllegalArgumentException("Missing Rachel asset: " + resourcePath);
        }
        return stream;
    }

    @Override
    public boolean exists() {
        return url() != null;
    }

    @Override
    public long length() {
        URL resource = url();
        if (resource != null) {
            try {
                return resource.openConnection().getContentLength();
            } catch (Throwable ignored) {
                // fall through to the stream based estimate
            }
        }
        InputStream stream = read();
        try {
            return stream.available();
        } catch (Throwable ignored) {
            return 0L;
        } finally {
            try {
                stream.close();
            } catch (Throwable ignored) {
                // nothing useful to do
            }
        }
    }

    @Override
    public long lastModified() {
        URL resource = url();
        if (resource != null) {
            try {
                return resource.openConnection().getLastModified();
            } catch (Throwable ignored) {
                // ignore, treat as unknown
            }
        }
        return 0L;
    }

    @Override
    public FileHandle child(String name) {
        return new RachelResourceHandle(resourcePath + "/" + name);
    }

    @Override
    public FileHandle sibling(String name) {
        int slash = resourcePath.lastIndexOf('/');
        if (slash < 0) {
            return new RachelResourceHandle(name);
        }
        return new RachelResourceHandle(resourcePath.substring(0, slash + 1) + name);
    }
}
