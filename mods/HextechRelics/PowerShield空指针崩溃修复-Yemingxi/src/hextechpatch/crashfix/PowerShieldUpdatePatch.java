package hextechpatch.crashfix;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.example.hextech_relic.PowerShield;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * PowerShield.update():
 *
 * <pre>
 * public void update() {
 *     super.update();
 *     if (AbstractDungeon.isPlayerInDungeon() &amp;&amp; AbstractDungeon.currMapNode != null
 *             &amp;&amp; AbstractDungeon.player != null
 *             &amp;&amp; AbstractDungeon.getCurrRoom() != null ...) { ... }
 * }
 * </pre>
 *
 * 原版 {@code AbstractDungeon.getCurrRoom()} 的实现是 {@code currMapNode.getRoom()}，
 * 一旦 currMapNode 被清空（QuickRestart2 的房间重启、主菜单/图鉴界面等场景），
 * 调用它就抛 NullPointerException。这个方法每帧都会被 RelicViewScreen.updateList
 * 等渲染链路调用，异常直接抛到渲染线程，CardCrawlGame 会关闭进程。
 *
 * 这里在 update() 之前挡一层：只要当前的房间状态不完整，就直接跳过本次 update，
 * 连 super.update() 一起跳过（AbstractRelic.update 内部同样有无保护的
 * AbstractDungeon.getCurrRoom() 调用），保证不会有任何空指针抛出。
 */
@SpirePatch2(clz = PowerShield.class, method = "update", paramtypez = {})
public class PowerShieldUpdatePatch {

    @SpirePrefixPatch
    public static SpireReturn<Void> Prefix() {
        // currMapNode 为空时 getCurrRoom() 必定抛 NPE；player 为空时后续属性结算也无意义。
        if (AbstractDungeon.currMapNode == null || AbstractDungeon.player == null) {
            return SpireReturn.Return(null); // 跳过原方法（含 super.update()）
        }
        return SpireReturn.Continue();
    }
}
