package shadowpriestfix;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.Writer;
import java.util.HashSet;
import java.util.Set;

/** 临时日志工具：把补丁运行情况写到工作区，用于定位真正释放纹理的调用点。 */
public final class Diag {
    private static final String DIR = "/storage/emulated/0/Android/data/io.stamethyst/files/sts/agent_workspace/shadowpriest/patch_source/patch-1794635702544-2349ddac/";
    private static final Set<String> SEEN = new HashSet<String>();
    private static Writer out;
    private static int lines;
    private static final int MAX_LINES = 3000;

    private Diag() {
    }

    public static synchronized void log(String s) {
        if (lines >= MAX_LINES) {
            return;
        }
        ++lines;
        System.out.println("[spfix] " + s);
        try {
            if (out == null) {
                out = new OutputStreamWriter(new FileOutputStream(new File(DIR + "guard.txt"), false), "UTF-8");
            }
            out.write(s);
            out.write('\n');
            out.flush();
        } catch (Throwable ignored) {
        }
    }

    /** 同一 key 只记录一次，避免每帧刷屏。 */
    public static void logOnce(String key, String s) {
        synchronized (SEEN) {
            if (!SEEN.add(key)) {
                return;
            }
        }
        log(s);
    }

    public static String id(Object o) {
        return o == null ? "null" : (o.getClass().getSimpleName() + "@" + Integer.toHexString(System.identityHashCode(o)));
    }

    static String stack(Throwable t) {
        StringWriter sw = new StringWriter();
        t.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }

    /** 调用栈（去掉补丁与 ModTheSpire 自身的帧）。 */
    public static String callStack(int max) {
        StringBuilder sb = new StringBuilder();
        int used = 0;
        for (StackTraceElement e : new Throwable().getStackTrace()) {
            if (internal(e.getClassName())) {
                continue;
            }
            sb.append("    at ").append(e).append('\n');
            if (++used >= max) {
                break;
            }
        }
        return sb.toString();
    }

    /** 第一个外部调用点，用来做去重键。 */
    public static String topCaller() {
        for (StackTraceElement e : new Throwable().getStackTrace()) {
            if (internal(e.getClassName())) {
                continue;
            }
            return e.getClassName() + "." + e.getMethodName() + ":" + e.getLineNumber();
        }
        return "?";
    }

    private static boolean internal(String className) {
        return className.startsWith("shadowpriestfix.")
            || className.startsWith("com.evacipated.")
            || className.startsWith("javassist.")
            || className.startsWith("java.lang.Thread");
    }
}
