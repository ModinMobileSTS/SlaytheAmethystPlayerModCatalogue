package longmapcompat.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import longmap.Patches;
import longmapcompat.Compat;

/**
 * ActLikeIt 的 DungeonMapPatches.CalculateMapSize 已经用 AbstractDungeon.map.size() 算出替代幕的地图高度，
 * 长路尖塔的 Size 后置补丁会再加一次 (height - 15) * MAP_DST_Y，导致地图高度翻倍。
 * 替代幕下保持 ActLikeIt 的结果。
 */
@SpirePatch(clz = Patches.Size.class, method = "Postfix")
public class AltActSizePatch {

    @SpirePrefixPatch
    public static SpireReturn<Float> Prefix(float __result) {
        if (Compat.altActActive()) {
            return SpireReturn.Return(__result);
        }
        return SpireReturn.Continue();
    }
}
