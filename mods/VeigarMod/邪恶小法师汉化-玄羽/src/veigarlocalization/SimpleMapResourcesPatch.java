package veigarlocalization;

import com.badlogic.gdx.Files;
import com.badlogic.gdx.files.FileHandle;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;

/**
 * 修复「横版地图 Simple Map」启动崩溃：
 * simplemap.SimpleMap 的静态初始化会检查 simplemap/images 与 simplemap/localization
 * 两个资源目录是否存在（FileType.Internal）。当前 Amethyst/Android 运行时里这两个目录
 * 探测返回 false，于是抛出 RuntimeException，整个游戏在模组初始化阶段直接退出。
 * 这两个目录确实存在于模组 jar 中（其中文件都能正常通过类路径读取），因此这里只对
 * 这两个精确路径让 exists() 返回 true。
 */
@SpirePatch2(clz = FileHandle.class, method = "exists", paramtypez = {})
public class SimpleMapResourcesPatch {

    @SpirePrefixPatch
    public static SpireReturn<Boolean> prefix(FileHandle __instance) {
        if (__instance.type() == Files.FileType.Internal) {
            String path = __instance.path();
            if ("simplemap/images".equals(path) || "simplemap/localization".equals(path)) {
                return SpireReturn.Return(Boolean.TRUE);
            }
        }
        return SpireReturn.Continue();
    }
}
