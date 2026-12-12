package shadowpriestfix;

import com.badlogic.gdx.graphics.Texture;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;

/**
 * 保护影牧师卡牌纹理：任何路径调用 Texture.dispose() 时，如果目标是 MOD 缓存里的
 * 卡面纹理，就跳过释放（这类纹理由 MOD 的缓存长期复用，释放后无法重建）。
 * 同时把所有 dispose 调用点记到 guard.txt，用来找出真正的元凶。
 */
@SpirePatch2(
    clz = Texture.class,
    method = "dispose",
    paramtypez = {}
)
public final class TextureDisposeGuard {
    private TextureDisposeGuard() {
    }

    @SpirePrefixPatch
    public static SpireReturn<Void> Prefix(Texture __instance) {
        try {
            String owner = ShadowCardTextures.reason(__instance);
            if (owner != null) {
                Diag.logOnce("blocked:" + Diag.topCaller(),
                    "BLOCKED-DISPOSE owner=" + owner + " tex=" + Diag.id(__instance) + "\n" + Diag.callStack(14));
                return SpireReturn.Return();
            }
            Diag.logOnce("dispose:" + Diag.topCaller(),
                "DISPOSE tex=" + Diag.id(__instance) + "\n" + Diag.callStack(8));
        } catch (Throwable ignored) {
        }
        return SpireReturn.Continue();
    }
}
