package simplemapvisual.patch;

import com.badlogic.gdx.graphics.Texture;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import simplemap.SimpleMap;
import simplemap.util.TextureLoader;
import simplemapvisual.MapVisualTuning;

/**
 * Simple Map 画“直线路径”时用 5x5 的 dot.png 拉成一条线，
 * 线宽 = 贴图边长 * Settings.scale，所以只有 5 像素左右，横版地图上几乎看不清。
 * 这里在横版地图 + 直线路径模式下，把 dot.png 换成按房间间距计算尺寸的纯白贴图，
 * 几何、层级、起点终点仍然由原模组自己计算，只是线宽变粗。
 */
public class LineThicknessPatch {

    @SpirePatch2(clz = TextureLoader.class, method = "getTexture", paramtypez = { String.class })
    public static class ThickLineTexture {
        @SpirePrefixPatch
        public static SpireReturn<Texture> thickerDot(String filePath) {
            if (!SimpleMap.shrinkMap || !SimpleMap.simpleLinePaths) {
                return SpireReturn.Continue();
            }
            if (filePath == null || !filePath.endsWith("/dot.png")) {
                return SpireReturn.Continue();
            }
            Texture thicker = MapVisualTuning.lineTexture();
            if (thicker == null) {
                return SpireReturn.Continue();
            }
            return SpireReturn.Return(thicker);
        }
    }
}
