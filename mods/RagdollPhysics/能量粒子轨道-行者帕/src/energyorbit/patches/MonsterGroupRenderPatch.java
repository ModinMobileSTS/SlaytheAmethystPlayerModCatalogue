package energyorbit.patches;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.monsters.MonsterGroup;
import energyorbit.EnergyOrbitSystem;
import energyorbit.OverlayRender;
import energyorbit.RippleRenderer;

/**
 * 冲击环 / 闪光 / 冲击波 + 顶层特效（牌型签名、拖尾、爆闪）的渲染挂点。
 *
 * <p>挂在 {@code MonsterGroup.render(SpriteBatch)} 的 Postfix：此刻所有怪物（含意图）已经画完，
 * 手牌、费用面板、退出按钮还没画，因此特效既不会被怪物贴图挡住，也不会压住关键 UI；
 * 同时这个位置一定处于 SpriteBatch 的 begin/end 之间，绘制必然生效。</p>
 *
 * <p>分三层绘制：{@code renderOverlayEffects} 画细线环与闪光（细节），
 * {@link RippleRenderer} 画厚能量带、能量盘与白热前缘（冲击波的量感），
 * {@link OverlayRender} 画牌型签名特效 / 拖尾 / 拖牌爆闪（按帧去重，三个挂点共享）。</p>
 */
@SpirePatch2(clz = MonsterGroup.class, method = "render", paramtypez = {SpriteBatch.class})
public class MonsterGroupRenderPatch {

    @SpirePostfixPatch
    public static void Postfix(Object[] __args) {
        if (__args == null || __args.length == 0) {
            return;
        }
        SpriteBatch sb = (SpriteBatch) __args[0];
        EnergyOrbitSystem.get().renderOverlayEffects(sb);
        RippleRenderer.render(sb);
        OverlayRender.render(sb);
    }
}
