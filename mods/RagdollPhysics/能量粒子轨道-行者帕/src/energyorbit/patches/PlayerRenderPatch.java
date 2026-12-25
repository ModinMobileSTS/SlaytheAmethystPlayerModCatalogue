package energyorbit.patches;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import energyorbit.EnergyOrbitSystem;
import energyorbit.OverlayRender;

/**
 * 粒子渲染入口（同时是顶层特效的备用挂点）。
 *
 * <p>选择 {@code AbstractPlayer.render()} 的 Postfix 而不是“全局后置渲染”的原因：
 * 原版 {@code AbstractRoom.render()} 的顺序是「玩家 → 怪物 → 战斗中 UI」，
 * 而手牌、能量面板、顶栏、意图提示都在更晚的阶段绘制。因此在该点绘制，
 * 粒子自然位于角色之上、怪物/意图/手牌/费用之下，不会遮挡任何关键信息。</p>
 *
 * <p>参数用 {@code Object[] __args} 接收，避免依赖目标方法的参数名。</p>
 *
 * <p>另外调用一次 {@link OverlayRender}：这是“粒子本体一定可见”的挂点，
 * 用它兜底可以保证牌型签名特效 / 拖尾 / 爆闪即便在首选挂点失效时也能画出来
 * （同一帧只画一次，不会重复叠加）。</p>
 */
@SpirePatch2(clz = AbstractPlayer.class, method = "render", paramtypez = {SpriteBatch.class})
public class PlayerRenderPatch {

    @SpirePostfixPatch
    public static void Postfix(AbstractPlayer __instance, Object[] __args) {
        if (__args == null || __args.length == 0) {
            return;
        }
        SpriteBatch sb = (SpriteBatch) __args[0];
        EnergyOrbitSystem.get().render(sb, __instance);
        OverlayRender.render(sb);
    }
}
