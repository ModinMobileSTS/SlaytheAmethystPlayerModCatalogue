package energyorbit;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 顶层覆盖特效的唯一绘制闸门：<b>每帧只画一次</b>，同时兼作牌型特效的<b>第三个触发点</b>。
 *
 * <p>为什么需要它：{@link SpendFlavorFx}（牌型签名特效）、{@link TrailFx}（拖尾）、
 * {@link DragChargeFx}（拖牌爆闪）都属于“最上层加色光效”，必须画在某段
 * <b>SpriteBatch 仍处于 begin/end 之间</b>的绘制区间里才会显示。
 * 只挂一个点风险太大——如果那个点在当前运行环境里没被执行，整层特效就会静默消失。
 * 因此这里同时挂在三个已经验证可用的绘制点上，用帧号去重，谁先执行谁画：</p>
 *
 * <ol>
 *   <li>{@code MonsterGroup.render} 的 Postfix（怪物与玩家都已画完、UI 未画）——首选，
 *       层级最合适；</li>
 *   <li>{@code AbstractPlayer.render} 的 Postfix（粒子本身就在这里画，必然可用）——备份；</li>
 *   <li>{@code AbstractDungeon.render} 的 Postfix（整帧最后）——备份。</li>
 * </ol>
 *
 * <p>触发兜底：除了补丁里的 {@code useCard} / {@code UseCardAction} 两个触发点，
 * 这里再监听 {@code player.cardInUse} 的实例变化——打出一张牌的瞬间原版一定会给它赋值，
 * 因此这一路完全不依赖任何补丁是否生效。三条路统一经 {@link FlavorTrigger} 去重。</p>
 */
public final class OverlayRender {

    /** 上一次真正尝试绘制的帧号，用于同帧去重。 */
    private static long lastFrame = -1L;

    /** 上一帧看到的“正在打出的牌”，用于兜底触发。 */
    private static AbstractCard lastInUse = null;

    private OverlayRender() {
    }

    /** 三个挂点都调用这个；同一帧内只有第一次生效。 */
    public static void render(SpriteBatch sb) {
        if (sb == null || Gdx.graphics == null) {
            return;
        }
        long frame = Gdx.graphics.getFrameId();
        if (frame == lastFrame) {
            return;
        }
        lastFrame = frame;

        fallbackTrigger();
        SpendFlavorFx.render(sb);
        TrailFx.render(sb);
        DragChargeFx.render(sb);
    }

    /**
     * 兜底触发：{@code cardInUse} 从 null 变成某张牌（或被换成另一张牌）时视为“刚打出一张牌”。
     *
     * <p>原版 {@code AbstractPlayer.useCard} 末尾会执行 {@code this.cardInUse = c}，
     * 由 {@code UseCardAction.update} 在某帧清空；因此同一次出牌只会产生一次实例变化。</p>
     */
    private static void fallbackTrigger() {
        AbstractPlayer p = AbstractDungeon.player;
        if (p == null) {
            return;
        }
        AbstractCard inUse = p.cardInUse;
        if (inUse == lastInUse) {
            return;
        }
        lastInUse = inUse;
        if (inUse != null) {
            FlavorTrigger.fire(inUse);
        }
    }
}
