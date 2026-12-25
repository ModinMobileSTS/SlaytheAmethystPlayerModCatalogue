package energyorbit.patches;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import energyorbit.EnergyOrbitSystem;

/**
 * 调试面板渲染入口（位于整帧最上层，不会被手牌或提示框盖住）。默认关闭。
 *
 * <p>冲击环特效不在这里画，而是由 {@link MonsterGroupRenderPatch} 在怪物之后、UI 之前绘制，
 * 这样既有正确的遮挡关系，又不会压住手牌与费用。</p>
 */
@SpirePatch2(clz = AbstractDungeon.class, method = "render", paramtypez = {SpriteBatch.class})
public class DungeonDebugRenderPatch {

    @SpirePostfixPatch
    public static void Postfix(Object[] __args) {
        if (__args == null || __args.length == 0) {
            return;
        }
        EnergyOrbitSystem.get().renderDebugOverlay((SpriteBatch) __args[0]);
    }
}
