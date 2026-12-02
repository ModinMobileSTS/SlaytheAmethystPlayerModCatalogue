package buffinspect;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.core.Settings;

/**
 * 面板右上角操作提示改为「拖动或滚轮」，让手机端玩家知道可以按住上下拖动。
 */
@SpirePatch2(clz = UiText.class, method = "hintShort", paramtypez = {})
public class BuffHintTextPatch {
    public static SpireReturn<String> Prefix() {
        if (Settings.language == Settings.GameLanguage.ZHT) {
            return SpireReturn.Return("拖動或滾輪捲動 \u00b7 點面板外關閉");
        }
        if (Settings.language == Settings.GameLanguage.ZHS) {
            return SpireReturn.Return("拖动或滚轮滚动 \u00b7 点面板外关闭");
        }
        return SpireReturn.Return("Drag or scroll \u00b7 tap outside to close");
    }
}
