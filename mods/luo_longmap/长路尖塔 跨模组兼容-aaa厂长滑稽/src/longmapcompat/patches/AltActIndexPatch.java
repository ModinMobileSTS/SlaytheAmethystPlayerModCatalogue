package longmapcompat.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import longmap.LongMap;
import longmapcompat.Compat;

/**
 * 让「长路尖塔」的幕判定支持 ActLikeIt 注册的替代幕（幻想乡 / 圣巢 等）。
 * 原版逻辑只认 Exordium / TheCity / TheBeyond，替代幕的自定义 id 一律返回 -1，
 * 于是层数、节点权重、固定宝箱、连续房间规则全部失效。这里按幕序号（1/2/3）补上。
 */
@SpirePatch(clz = LongMap.class, method = "index")
public class AltActIndexPatch {

    @SpirePrefixPatch
    public static SpireReturn<Integer> Prefix() {
        int alt = Compat.altActIndex(AbstractDungeon.id);
        if (alt >= 0) {
            return SpireReturn.Return(alt);
        }
        return SpireReturn.Continue();
    }
}
