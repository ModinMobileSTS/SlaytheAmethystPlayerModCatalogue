package rachelcompat;

import com.badlogic.gdx.files.FileHandle;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;

/**
 * rachel.Assets.resource(String) is the single place where the skin mod turns a jar-relative path into a
 * FileHandle. Returning a handle whose exists()/length() match the classpath resource keeps every consumer
 * (index.json parsing, texture creation, music) on the same code path while making RamSaver's texture
 * validation succeed instead of crashing with "Couldn't load file".
 */
@SpirePatch2(cls = "rachel.Assets", method = "resource", paramtypez = { String.class })
public class RachelResourceHandlePatch {
    @SpirePrefixPatch
    public static SpireReturn<FileHandle> prefix(String path) {
        if (path == null) {
            return SpireReturn.Continue();
        }
        return SpireReturn.Return(new RachelResourceHandle(path));
    }
}
