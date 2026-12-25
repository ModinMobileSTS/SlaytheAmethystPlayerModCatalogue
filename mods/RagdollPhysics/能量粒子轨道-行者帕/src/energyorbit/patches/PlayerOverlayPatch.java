package energyorbit.patches;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import energyorbit.OverlayRender;

/**
 * 顶层特效挂点 3（整帧最后）：把 {@link OverlayRender} 的绘制请求排在
 * {@code AbstractDungeon.render} 末尾，层级最高。
 *
 * <p>真正的绘制由 {@link OverlayRender} 按帧号去重，与另外两个挂点（怪物组 / 玩家）
 * 不会重复绘制。</p>
 */
@SpirePatch2(clz = AbstractDungeon.class, method = "render", paramtypez = {SpriteBatch.class})
public class PlayerOverlayPatch {

    @SpirePostfixPatch
    public static void Postfix(Object[] __args) {
        if (__args == null || __args.length == 0) {
            return;
        }
        OverlayRender.render((SpriteBatch) __args[0]);
    }
}
