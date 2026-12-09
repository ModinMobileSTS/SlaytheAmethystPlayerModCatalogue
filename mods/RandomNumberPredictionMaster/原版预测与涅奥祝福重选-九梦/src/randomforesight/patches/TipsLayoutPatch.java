package randomforesight.patches;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.ByRef;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.helpers.TipHelper;
import randomforesight.Config;
import randomforesight.OverlayLayout;
import randomforesight.Reflect;

import java.util.ArrayList;

/**
 * 原版关键词提示与预测卡面互相避让：提示和预测卡落在同一侧时，把提示整体挪到预测卡下方。
 *
 * <p>{@code renderKeywords} 的 {@code x}/{@code y} 是提示框的锚点（左上角），直接改这两个值就能
 * 整体搬家，不缩放、不失真，比变换矩阵干净得多。按约定<b>只改 Y，X 保持原版</b>「贴着牌」的位置。</p>
 *
 * <p>正被绘制提示的那张牌从静态字段 {@code TipHelper.card} 读（{@link Reflect#getStatic}），
 * 因此手牌、事件对话等其它场景的提示不会被误改：只有和「我们的预测卡」同一侧时才会动。</p>
 */
@SpirePatch2(clz = TipHelper.class, method = "renderKeywords",
        paramtypez = {float.class, float.class, SpriteBatch.class, ArrayList.class})
public class TipsLayoutPatch {

    @SpirePrefixPatch
    public static void Prefix(@ByRef float[] x, @ByRef float[] y, ArrayList<String> keywords) {
        try {
            if (keywords == null || keywords.isEmpty()) {
                return;
            }
            Object cardObj = Reflect.getStatic(TipHelper.class, "card");
            if (!(cardObj instanceof AbstractCard)) {
                return;
            }
            float w = AbstractCard.IMG_WIDTH * Config.imageScale();
            float h = AbstractCard.IMG_HEIGHT * Config.imageScale();
            y[0] = OverlayLayout.tipY((AbstractCard) cardObj, x[0], y[0], keywords.size(), w, h);
        } catch (Throwable ignored) {
        }
    }
}
