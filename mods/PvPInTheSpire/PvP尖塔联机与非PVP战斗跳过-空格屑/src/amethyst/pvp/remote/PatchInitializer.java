package amethyst.pvp.remote;

import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;

/**
 * 补丁初始化入口：保证 {@code pvp-diag.log} 和未捕获异常处理器在游戏最早阶段就装好，
 * 这样即使闪退发生在菜单之前，也能留下堆栈。
 *
 * <p>ModTheSpire 会在加载补丁时调用带 {@link SpireInitializer} 注解的类里的
 * {@code public static void initialize()}。
 */
@SpireInitializer
public final class PatchInitializer {

    private PatchInitializer() {
    }

    public static void initialize() {
        try {
            DiagnosticFileLog.installOnce();
            DiagnosticFileLog.write("patch initialised, diag file: " + DiagnosticFileLog.path());
        } catch (Throwable ignored) {
            // 初始化失败不影响补丁本身
        }
    }
}
