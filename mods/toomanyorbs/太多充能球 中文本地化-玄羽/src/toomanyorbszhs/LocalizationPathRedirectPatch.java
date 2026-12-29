package toomanyorbszhs;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import toomanyorbs.TooManyOrbs;

/**
 * Too many orbs 本体只自带 eng 语言文件，在中文环境下 loadLocalization("zhs") 会因找不到文件而失败，
 * 于是卡牌/充能球/能力/遗物以及关键字全部回退成英文。
 * 这里把本体的 localizationPath(lang, file) 重定向到本补丁自带的 zhs 资源，
 * 让本体自己的加载与关键字注册逻辑直接吃上中文文本。
 */
@SpirePatch2(clz = TooManyOrbs.class, method = "localizationPath", paramtypez = {String.class, String.class})
public class LocalizationPathRedirectPatch {
    private static final String ZH_ROOT = "toomanyorbszhs/localization/zhs/";

    @SpirePrefixPatch
    public static SpireReturn<String> Prefix(String lang, String file) {
        if (lang == null || file == null) {
            return SpireReturn.Continue();
        }
        if (!"zhs".equalsIgnoreCase(lang)) {
            return SpireReturn.Continue();
        }
        String candidate = ZH_ROOT + file;
        boolean exists = false;
        try {
            FileHandle handle = Gdx.files.internal(candidate);
            exists = handle != null && handle.exists();
        } catch (Exception e) {
            exists = false;
        }
        if (!exists) {
            return SpireReturn.Continue();
        }
        return SpireReturn.Return(candidate);
    }
}
