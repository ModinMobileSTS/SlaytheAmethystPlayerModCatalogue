package hallownestwatcherfix.patches;

import com.badlogic.gdx.Gdx;

/**
 * 诊断日志：把守望者骑士的状态变化追加写入 agent 工作区里的 watcherknight-diag.log，
 * 便于在本次修复后如果还出现卡死时直接看到当时的字段状态。写失败就静默忽略。
 */
final class Diag {

    private static final String PATH =
            "/storage/emulated/0/Android/data/io.stamethyst/files/sts/agent_workspace/hallownest/watcherknight-diag.log";

    private Diag() {
    }

    static void log(String msg) {
        try {
            Gdx.files.absolute(PATH).writeString(msg + "\n", true);
        } catch (Throwable ignored) {
        }
    }
}
