package kaguya;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireInstrumentPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import javassist.CannotCompileException;
import javassist.expr.ExprEditor;
import javassist.expr.MethodCall;

/**
 * Makes the R18 variants optional: when an R18 art folder is missing from the
 * installed asset pack, fall back to the closest existing variant so the mod
 * skin keeps rendering.
 */
public final class KaguyaR18FallbackPatch {
    private KaguyaR18FallbackPatch() {
    }

    @SpirePatch2(clz = KaguyaSelect.class, method = "root", paramtypez = {})
    public static class AssetRoot {
        @SpirePostfixPatch
        public static java.nio.file.Path postfix(java.nio.file.Path __result) {
            return KaguyaAssetRoot.resolve(__result);
        }
    }

    @SpirePatch2(clz = KaguyaSelect.class, method = "selectVariant", paramtypez = {})
    public static class SelectVariant {
        @SpirePostfixPatch
        public static String postfix(String __result) {
            return KaguyaR18Resolver.select(__result);
        }
    }

    @SpirePatch2(clz = KaguyaBattleRig.class, method = "variantFolder", paramtypez = {})
    public static class BattleVariant {
        @SpirePostfixPatch
        public static String postfix(String __result) {
            return KaguyaR18Resolver.battle(__result);
        }
    }

    @SpirePatch2(clz = KaguyaRest.class, method = "folderFor", paramtypez = {int.class})
    public static class RestFolder {
        @SpirePostfixPatch
        public static String postfix(String __result) {
            return KaguyaR18Resolver.rest(__result);
        }
    }

    @SpirePatch2(
        clz = KaguyaMerchant.PlayerImage.class,
        method = "prefix",
        paramtypez = {AbstractPlayer.class, SpriteBatch.class}
    )
    public static class MerchantVariant {
        @SpireInstrumentPatch
        public static ExprEditor instrument() {
            return new ExprEditor() {
                @Override
                public void edit(MethodCall call) throws CannotCompileException {
                    if ("java.nio.file.Path".equals(call.getClassName())
                        && "resolve".equals(call.getMethodName())) {
                        call.replace("$_ = $proceed(kaguya.KaguyaR18Resolver.merchant($1));");
                    }
                }
            };
        }
    }

    @SpirePatch2(clz = KaguyaRigPack.class, method = "register", paramtypez = {})
    public static class ScenePackFallback {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix() {
            try {
                if (KaguyaR18Resolver.registerFallbackIfNeeded()) {
                    return SpireReturn.Return();
                }
            } catch (Throwable throwable) {
                System.err.println("[Kaguya] Campfire scene fallback failed: " + throwable);
            }
            return SpireReturn.Continue();
        }
    }
}
