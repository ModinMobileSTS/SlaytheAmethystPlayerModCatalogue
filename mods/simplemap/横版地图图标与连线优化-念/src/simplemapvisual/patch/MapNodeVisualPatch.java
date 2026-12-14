package simplemapvisual.patch;

import basemod.ReflectionHacks;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireField;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.map.MapEdge;
import com.megacrit.cardcrawl.map.MapRoomNode;
import java.util.ArrayList;
import simplemap.SimpleMap;
import simplemapvisual.MapVisualTuning;

/**
 * 横版地图渲染房间节点时：
 * 1) 把房间图标缩放到合适的尺寸（并压缩原版“可前往”时图标被放大的幅度）；
 * 2) 按房间类型给图标上色（精英/火堆/宝箱/事件）；
 * 3) 提亮房间之间的连线颜色，配合加粗后的连线更好辨认。
 * 渲染结束后把原版字段恢复，避免影响下一帧的 update 逻辑。
 */
public class MapNodeVisualPatch {

    @SpirePatch2(clz = MapRoomNode.class, method = SpirePatch.CLASS)
    public static class Fields {
        public static SpireField<Float> visualSavedScale = new SpireField<Float>(() -> null);
        public static SpireField<Color> visualSavedNodeColor = new SpireField<Color>(() -> null);
    }

    @SpirePatch2(clz = MapRoomNode.class, method = "render", paramtypez = { SpriteBatch.class })
    public static class RenderHook {

        @SpirePrefixPatch
        public static void beforeRender(MapRoomNode __instance) {
            if (!SimpleMap.shrinkMap) {
                return;
            }
            Float vanillaScale = ReflectionHacks.getPrivate(__instance, MapRoomNode.class, "scale");
            if (vanillaScale == null) {
                return;
            }
            Fields.visualSavedScale.set(__instance, vanillaScale);
            ReflectionHacks.setPrivate(__instance, MapRoomNode.class, "scale",
                    MapVisualTuning.iconScale(vanillaScale.floatValue()));

            Fields.visualSavedNodeColor.set(__instance, __instance.color);
            if (!__instance.taken) {
                Color tinted = MapVisualTuning.tintedNodeColor(__instance);
                if (tinted != null) {
                    __instance.color = tinted;
                }
            }

            if (SimpleMap.simpleLinePaths) {
                ArrayList<MapEdge> edges = __instance.getEdges();
                if (edges != null) {
                    for (MapEdge edge : edges) {
                        if (edge == null) {
                            continue;
                        }
                        Color brighter = MapVisualTuning.edgeColor(edge);
                        if (brighter != null) {
                            edge.color = brighter;
                        }
                    }
                }
            }
        }

        @SpirePostfixPatch
        public static void afterRender(MapRoomNode __instance) {
            Float savedScale = Fields.visualSavedScale.get(__instance);
            if (savedScale != null) {
                Fields.visualSavedScale.set(__instance, null);
                ReflectionHacks.setPrivate(__instance, MapRoomNode.class, "scale", savedScale);
            }
            Color savedColor = Fields.visualSavedNodeColor.get(__instance);
            if (savedColor != null) {
                Fields.visualSavedNodeColor.set(__instance, null);
                __instance.color = savedColor;
            }
        }
    }
}
