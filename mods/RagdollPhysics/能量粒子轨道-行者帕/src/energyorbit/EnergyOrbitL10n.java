package energyorbit;

import com.megacrit.cardcrawl.core.Settings;

/**
 * 极简双语文本工具。
 *
 * <p>设置面板的文字必须跟随游戏语言：原版的 {@code FontHelper} 字体是按语言包生成的，
 * 英文环境下没有中文字形（会显示成方块）。因此这里按 {@link Settings#language}
 * 在中文 / 英文之间二选一，其余语言一律用英文（ASCII 一定有字形）。</p>
 */
final class EnergyOrbitL10n {

    private EnergyOrbitL10n() {
    }

    /** 当前是否为中文环境。 */
    static boolean zh() {
        Settings.GameLanguage lang = Settings.language;
        return lang == Settings.GameLanguage.ZHS || lang == Settings.GameLanguage.ZHT;
    }

    /** 按语言选择文案。 */
    static String t(String zhText, String enText) {
        return zh() ? zhText : enText;
    }
}
