package longmapcompat.patches;

import basemod.ReflectionHacks;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.map.MapRoomNode;
import longmap.LongMap;
import longmapcompat.Compat;
import longmapcompat.EvilFill;

import java.util.ArrayList;

/**
 * 崩坠恶人模式下接管房间分配：
 * 先确保地图已被崩坠翻转，再按「翻转后」的方向分配房间（起点普通敌人、BOSS 前篝火、宝箱层镜像分布）。
 */
@SpirePatch(clz = LongMap.class, method = "assign")
public class EvilMapFillPatch {

    @SpirePrefixPatch
    public static SpireReturn<ArrayList<ArrayList<MapRoomNode>>> Prefix(
            ArrayList<ArrayList<MapRoomNode>> map) {
        if (!Compat.evilMapActive()) {
            return SpireReturn.Continue();
        }
        try {
            Compat.ensureEvilFlip(map);
            ArrayList<ArrayList<MapRoomNode>> filled = EvilFill.fill(map, LongMap.current);
            ReflectionHacks.setPrivateStatic(LongMap.class, "owned", filled);
            return SpireReturn.Return(filled);
        } catch (Throwable t) {
            Compat.logger.error("[LongMapCompat] 恶人模式房间分配失败，回退崩坠/原版逻辑", t);
            return SpireReturn.Continue();
        }
    }
}
