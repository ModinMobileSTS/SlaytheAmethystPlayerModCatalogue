package animeartmerge;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;

/**
 * AbstractCard.initialize() 建好 cardAtlas 之后立刻执行合成，
 * 此时尚未创建任何卡牌实例，替换纹理不会留下旧引用。
 */
@SpirePatch2(
    cls = "com.megacrit.cardcrawl.cards.AbstractCard",
    method = "initialize",
    paramtypez = {}
)
public final class CardAtlasInitializePatch {
    private CardAtlasInitializePatch() {
    }

    @SpirePostfixPatch
    public static void Postfix() {
        CardAtlasMerger.merge();
    }
}
