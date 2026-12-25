package longmapcompat.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import longmap.Patches;
import longmapcompat.Compat;

/**
 * 替代幕下 ActLikeIt 的 ScrollLimit 已经按地图行数设好 mapScrollUpperLimit，
 * 长路尖塔的 Scroll 后置补丁会再减一次 extra（= (height-15)*MAP_DST_Y），导致地图能滚到地图外的空白区。
 * 这里在替代幕下直接让该补丁让路：原版 open() 自己会按当前层算好镜头位置。
 */
@SpirePatch(clz = Patches.Scroll.class, method = "after")
public class AltActScrollPatch {

    @SpirePrefixPatch
    public static SpireReturn<Void> Prefix() {
        if (Compat.altActActive()) {
            return SpireReturn.Return(null);
        }
        return SpireReturn.Continue();
    }
}
