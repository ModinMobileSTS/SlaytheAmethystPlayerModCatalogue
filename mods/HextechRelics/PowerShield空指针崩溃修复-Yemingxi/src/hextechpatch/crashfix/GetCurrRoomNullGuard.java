package hextechpatch.crashfix;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.rooms.AbstractRoom;

/**
 * AbstractDungeon.getCurrRoom() 的原实现是 {@code return currMapNode.getRoom();}，
 * currMapNode 为 null 时抛 NullPointerException。
 *
 * 由于大量 mod（包括 HextechRelics 里其它遗物、以及各 mod 的每帧 update）都会用
 * {@code getCurrRoom() != null} 这种写法做判空，把"抛异常"改成"返回 null"可以让这些
 * 本来正确的判空真正生效；原本就会解引用 null 的代码行为不变（仍然在这里返回 null 后
 * 在调用处报错），不会让任何原本正常的调用变坏。
 */
@SpirePatch2(clz = AbstractDungeon.class, method = "getCurrRoom", paramtypez = {})
public class GetCurrRoomNullGuard {

    @SpirePrefixPatch
    public static SpireReturn<AbstractRoom> Prefix() {
        if (AbstractDungeon.currMapNode == null) {
            return SpireReturn.Return(null); // 房间状态已被清空，返回 null 而不是抛 NPE
        }
        return SpireReturn.Continue();
    }
}
