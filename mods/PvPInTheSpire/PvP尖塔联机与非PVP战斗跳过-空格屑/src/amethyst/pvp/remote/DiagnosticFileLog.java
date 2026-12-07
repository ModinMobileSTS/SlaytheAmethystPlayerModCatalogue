package amethyst.pvp.remote;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.Writer;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * 把补丁自己的诊断信息和未捕获异常写进一个**很小**的文件，方便实机反馈。
 *
 * <p>游戏原本的 {@code SlayTheSpire.log} 动辄几十上百 MB（尤其装了上百个 mod 时），
 * 手机上既难打开也发不出来。这里只记录：
 *
 * <ul>
 *   <li>补丁自己的 {@code [PvPRemote]} / {@code [PvP-Diag]} 日志；</li>
 *   <li>任何线程未捕获异常的完整堆栈（这才是闪退的直接证据）。</li>
 * </ul>
 *
 * <p>文件是 {@code pvp-diag.log}，和 {@code hs_err_pid*.log} 在同一个目录
 * （游戏工作目录 {@code steamapps/common/SlayTheSpire/}）。超过 512 KB 会轮转成
 * {@code pvp-diag.log.old}，保证体积永远可发。
 *
 * <p>异常处理器是**串联**在原有处理器之前的：先写文件，再调用原本的处理器，
 * 所以 Amethyst / BaseMod 自己的崩溃弹窗行为完全不变。
 */
public final class DiagnosticFileLog {

    private static final String FILE_NAME = "pvp-diag.log";
    private static final long MAX_BYTES = 512L * 1024L;

    private static final Object LOCK = new Object();

    private static Writer writer = null;
    private static boolean opened = false;
    private static boolean handlerInstalled = false;
    private static String path = "";

    private DiagnosticFileLog() {
    }

    /** 文件绝对路径，写进第一行日志，方便直接去找。 */
    static String path() {
        synchronized (LOCK) {
            openLocked();
            return path;
        }
    }

    /** 装一次未捕获异常处理器（串联原有处理器）。 */
    static void installOnce() {
        if (handlerInstalled) {
            return;
        }
        synchronized (LOCK) {
            if (handlerInstalled) {
                return;
            }
            handlerInstalled = true;
            try {
                final Thread.UncaughtExceptionHandler previous =
                        Thread.getDefaultUncaughtExceptionHandler();
                Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
                    @Override
                    public void uncaughtException(Thread thread, Throwable throwable) {
                        try {
                            write("=== uncaught exception on thread "
                                    + (thread == null ? "?" : thread.getName()) + " ===");
                            write(stackTrace(throwable));
                        } catch (Throwable ignored) {
                            // 记录失败也绝不能影响原流程
                        }
                        if (previous != null) {
                            try {
                                previous.uncaughtException(thread, throwable);
                            } catch (Throwable ignored) {
                                // 原处理器的问题不归我们管
                            }
                        }
                    }
                });
            } catch (Throwable ignored) {
                // 装不上就只写普通日志
            }
        }
    }

    static void write(String line) {
        synchronized (LOCK) {
            Writer out = openLocked();
            if (out == null) {
                return;
            }
            try {
                out.write(new SimpleDateFormat("MM-dd HH:mm:ss.SSS", Locale.US).format(new Date()));
                out.write(' ');
                out.write(line == null ? "null" : line);
                out.write('\n');
                out.flush();
            } catch (Throwable ignored) {
                // 写失败静默
            }
        }
    }

    static String stackTrace(Throwable throwable) {
        if (throwable == null) {
            return "null";
        }
        StringWriter buffer = new StringWriter();
        PrintWriter printer = new PrintWriter(buffer);
        try {
            throwable.printStackTrace(printer);
            printer.flush();
        } catch (Throwable ignored) {
            return String.valueOf(throwable);
        }
        return buffer.toString();
    }

    private static Writer openLocked() {
        if (opened) {
            return writer;
        }
        opened = true;
        try {
            File file = new File(FILE_NAME);
            path = file.getAbsolutePath();
            if (file.exists() && file.length() > MAX_BYTES) {
                File old = new File(FILE_NAME + ".old");
                if (old.exists()) {
                    old.delete();
                }
                file.renameTo(old);
            }
            writer = new OutputStreamWriter(new FileOutputStream(FILE_NAME, true), "UTF-8");
            writer.write("=== PvP patch diag log === " + path + "\n");
            writer.flush();
        } catch (Throwable t) {
            writer = null;
        }
        return writer;
    }
}
