package longmapcompat.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import longmap.LongMap;
import longmapcompat.Compat;

/**
 * 长路的 last() 只用在「幕末行」的两处比较里：
 * DungeonMap.update 的 BOSS 图标判定、AbstractDungeon.populatePathTaken 的路线复原。
 * 崩坠恶人模式把地图倒过来后，幕末行变成 y = 0，所以这里返回 0（其余情况仍返回行数-1）。
 */
@SpirePatch(clz = LongMap.class, method = "last")
public class EvilLastRowPatch {

    @SpirePrefixPatch
    public static SpireReturn<Integer> Prefix() {
        if (Compat.evilMapActive()) {
            return SpireReturn.Return(Compat.evilRowEnd());
        }
        return SpireReturn.Continue();
    }
}
