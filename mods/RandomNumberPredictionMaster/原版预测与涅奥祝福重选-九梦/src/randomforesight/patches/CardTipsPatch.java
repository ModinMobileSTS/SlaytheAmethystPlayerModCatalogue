package randomforesight.patches;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.helpers.TipHelper;
import randomforesight.Config;

import java.util.ArrayList;

/**
 * 「设置 → 原版关键词提示 → 关」时不再画卡牌的关键词提示（「格挡」这类）。
 *
 * <p>关键词提示由 {@code TipHelper.renderTipForCard} 绘制，而 {@code TipHelper.render} 是整帧最后一个
 * 绘制的，所以它永远压在卡面预览上面。关掉它，牌的左右两侧就空出来了，
 * 预览可以改到左右显示（见 {@code TransformPredictor.drawBesideCard}）。</p>
 *
 * <p>只拦「卡牌」这条路径：遗物／药水／能力的提示框（{@code queuePowerTips}）不受影响，
 * 本模组自己的遗物／药水详情也照常显示。</p>
 */
@SpirePatch2(clz = TipHelper.class, method = "renderTipForCard",
        paramtypez = {AbstractCard.class, SpriteBatch.class, ArrayList.class})
public class CardTipsPatch {

    @SpirePrefixPatch
    public static SpireReturn<Void> Prefix() {
        try {
            if (Config.keywordTipsHidden()) {
                return SpireReturn.Return(null);
            }
        } catch (Throwable ignored) {
        }
        return SpireReturn.Continue();
    }
}
