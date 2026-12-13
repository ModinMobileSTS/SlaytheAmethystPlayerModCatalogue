package cardmaskoff;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;

import gongsunshaolib.cardmask.CardMaskRenderer;

/**
 * 取消所有卡面贴片（cardMasks）的绘制。
 *
 * GongSunShaoLib 的 CardMaskRenderer 中，render(Context, SpriteBatch, boolean)
 * 是所有贴片绘制的唯一出口：战斗手牌 (card/cardBeta)、卡牌放大弹窗 (popup)、
 * 异画立绘弹窗 (insideSignaturePopupPortrait/afterPopupPortrait) 最终都调用它，
 * 且 MaskGeometry.polygon 也只被它调用。
 * 在该方法入口直接返回即可让全部模组的卡面不再叠加 Coin/Flame/Mosaic/FuckMe 等贴图，
 * 数据解析与注册逻辑保持原样，不影响任何玩法数值。
 */
@SpirePatch2(clz = CardMaskRenderer.class, method = "render")
public class DisableCardMaskRenderPatch {
	@SpirePrefixPatch
	public static SpireReturn<Void> prefix() {
		return SpireReturn.Return();
	}
}
