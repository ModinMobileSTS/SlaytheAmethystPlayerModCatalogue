package shadowpriestfix;

import com.badlogic.gdx.graphics.Texture;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.screens.SingleCardViewPopup;
import java.lang.reflect.Field;

/**
 * 影牧师（shadowpriest）卡牌的大图来自 MOD 自己的纹理缓存：
 * PriestCard.getPortraitImage() 返回 StarterCardArt 缓存的 1024 大图，
 * BaseMod 的 SingleCardViewPopup.OpenFix.OpenTextureFix 把它直接塞进
 * SingleCardViewPopup.portraitImg。原版 close() 会 dispose() portraitImg，
 * 于是缓存里留下已释放的纹理，之后任何一次重新打开该卡都会在渲染时抛出
 * GdxRuntimeException: Texture has been disposed 并闪退。
 *
 * 这里在 close() 之前把影牧师卡牌的 portraitImg 置空，让原版逻辑跳过 dispose，
 * 纹理继续归 MOD 缓存所有。其它卡牌（含原版卡与其它 MOD 卡）行为不变。
 *
 * 注意：这里不引用 shadowpriest.cards.PriestCard，改用类名前缀判断，
 * 避免补丁类与父 MOD 类加载器不一致时 instanceof 悄悄失效。
 */
@SpirePatch2(
    clz = SingleCardViewPopup.class,
    method = "close",
    paramtypez = {}
)
public final class SharedPortraitDisposeFix {
    private static Field portraitImgField;
    private static Field cardField;
    private static boolean reflectFailed = false;
    private static int keptCount = 0;

    private SharedPortraitDisposeFix() {
    }

    public static boolean isAvailable() {
        return !reflectFailed;
    }

    @SpirePrefixPatch
    public static void Prefix(SingleCardViewPopup __instance) {
        try {
            if (reflectFailed) {
                return;
            }
            if (portraitImgField == null || cardField == null) {
                Field p = SingleCardViewPopup.class.getDeclaredField("portraitImg");
                p.setAccessible(true);
                Field c = SingleCardViewPopup.class.getDeclaredField("card");
                c.setAccessible(true);
                portraitImgField = p;
                cardField = c;
            }
            Texture portrait = (Texture) portraitImgField.get(__instance);
            if (portrait == null) {
                return;
            }
            AbstractCard card = (AbstractCard) cardField.get(__instance);
            if (!ShadowCardTextures.isShadowpriestCard(card)) {
                return;
            }
            ShadowCardTextures.guard(portrait, card.cardID + ":portraitImg");
            portraitImgField.set(__instance, null);
            ++keptCount;
            Diag.logOnce("keep:" + card.cardID,
                "close KEEP card=" + card.cardID + " class=" + card.getClass().getName()
                    + " portrait=" + Diag.id(portrait) + " totalKept=" + keptCount);
        } catch (Throwable t) {
            reflectFailed = true;
            Diag.log("close prefix failed: " + t + "\n" + Diag.stack(t));
        }
    }
}
