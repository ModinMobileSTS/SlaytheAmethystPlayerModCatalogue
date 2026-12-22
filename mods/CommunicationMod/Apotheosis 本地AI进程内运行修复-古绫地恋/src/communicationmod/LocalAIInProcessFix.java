package communicationmod;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * On Android the Apotheosis local AI runtime is started through a separate
 * app_process worker (LocalAI.runWorker). On this device that child is killed
 * by the system with exit code 137 right after it starts loading its native
 * libraries, so the local search never initializes.
 *
 * This patch tries the embedded in-process path (LocalAI.load(path, "local"),
 * the same entry point the worker process uses) inside the game JVM first and
 * only falls back to the original worker subprocess when that fails.
 */
public final class LocalAIInProcessFix {

    private static final AtomicBoolean triedInProcess = new AtomicBoolean(false);
    private static final AtomicBoolean loggedEnvironment = new AtomicBoolean(false);

    @SpirePatch2(clz = LocalAI.class, method = "runWorker", paramtypez = { Path.class })
    public static class RunWorker {
        @SpirePrefixPatch
        public static SpireReturn<Integer> Prefix(Object[] __args) {
            Path path = (Path) __args[0];
            if (loggedEnvironment.compareAndSet(false, true)) {
                logEnvironment(path);
            }
            if (triedInProcess.compareAndSet(false, true)) {
                try {
                    System.out.println("[ApotheosisFix] Loading local AI runtime inside game JVM: " + path);
                    LocalAI.load(path, "local");
                    System.out.println("[ApotheosisFix] In-process AI runtime returned normally");
                    return SpireReturn.Return(Integer.valueOf(0));
                } catch (Throwable t) {
                    System.out.println("[ApotheosisFix] In-process AI runtime failed, falling back to worker process: " + t);
                    t.printStackTrace();
                }
            }
            return SpireReturn.Continue();
        }
    }

    private static void logEnvironment(Path path) {
        try {
            Runtime rt = Runtime.getRuntime();
            System.out.println("[ApotheosisFix] runtime=" + path + " maxMemory=" + rt.maxMemory()
                    + " totalMemory=" + rt.totalMemory() + " freeMemory=" + rt.freeMemory());
            Path lib = path.resolve("lib");
            if (Files.isDirectory(lib)) {
                DirectoryStream<Path> stream = Files.newDirectoryStream(lib);
                try {
                    for (Path p : stream) {
                        System.out.println("[ApotheosisFix] lib " + p.getFileName() + " size=" + Files.size(p));
                    }
                } finally {
                    stream.close();
                }
            }
            String[] names = new String[] { "worker.dex", "complete", "port", "site/recipe_full.json", "search-mode" };
            for (int i = 0; i < names.length; i++) {
                Path p = path.resolve(names[i]);
                System.out.println("[ApotheosisFix] " + names[i] + " exists=" + Files.exists(p)
                        + (Files.isRegularFile(p) ? " size=" + Files.size(p) : ""));
            }
        } catch (Throwable t) {
            System.out.println("[ApotheosisFix] env diagnostics failed: " + t);
        }
    }
}
