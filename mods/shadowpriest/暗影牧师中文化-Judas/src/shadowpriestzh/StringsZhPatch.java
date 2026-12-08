package shadowpriestzh;

import basemod.BaseMod;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.CharacterStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import shadowpriest.ShadowPriestMod;

/**
 * Loads the Chinese localization for the Shadow Priest mod after the parent mod
 * has loaded its English files. Card/relic/character strings are keyed, so the
 * later load replaces the English entries.
 *
 * The JSON is read through the class loader (the files are packaged inside this
 * mod jar) and handed to BaseMod.loadCustomStrings.
 */
public final class StringsZhPatch {

    /** Tries the packaged layout and the raw workspace layout. */
    private static final String[] ROOTS = {
            "/shadowpriestzh/localization/zhs/",
            "/resources/shadowpriestzh/localization/zhs/"
    };

    private StringsZhPatch() {
    }

    public static boolean chinese() {
        return Settings.language == Settings.GameLanguage.ZHS;
    }

    private static void load(Class<?> type, String file) {
        for (String root : ROOTS) {
            if (loadFrom(type, root + file)) {
                return;
            }
        }
    }

    private static boolean loadFrom(Class<?> type, String path) {
        InputStream in = null;
        try {
            in = StringsZhPatch.class.getResourceAsStream(path);
            if (in == null) {
                return false;
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
            }
            BaseMod.loadCustomStrings(type, new String(out.toByteArray(), StandardCharsets.UTF_8));
            return true;
        } catch (Throwable ignored) {
            // A broken resource must never stop the game from starting.
            return false;
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    @SpirePatch2(clz = ShadowPriestMod.class, method = "receiveEditStrings", paramtypez = {})
    public static class LoadZhStrings {
        @SpirePostfixPatch
        public static void postfix() {
            if (!chinese()) {
                return;
            }
            load(CardStrings.class, "CardStrings.json");
            load(CardStrings.class, "CardStringsOverride.json");
            load(RelicStrings.class, "RelicStrings.json");
            load(CharacterStrings.class, "CharacterStrings.json");
        }
    }

    @SpirePatch2(clz = ShadowPriestMod.class, method = "receiveEditKeywords", paramtypez = {})
    public static class LoadZhKeywords {
        @SpirePostfixPatch
        public static void postfix() {
            if (!chinese()) {
                return;
            }
            // Registered without a namespace so the Chinese words can be used as
            // plain space-delimited tokens in card descriptions.
            BaseMod.addKeyword(null, "\u541e\u566c", new String[]{"\u541e\u566c"},
                    "\u6d88\u8017\u624b\u724c\u4e2d\u7684\u4e00\u5f20\u8bc5\u5492\u724c\u4ee5\u89e6\u53d1\u8be5\u989d\u5916\u6548\u679c\u3002");
            BaseMod.addKeyword(null, "\u5c4f\u969c", new String[]{"\u5c4f\u969c"},
                    "\u6301\u7eed\u5b58\u5728\u7684\u683c\u6321\uff0c\u5148\u4e8e\u5176\u4ed6\u683c\u6321\u5438\u6536\u4f24\u5bb3\uff0c\u5e76\u5728\u56de\u5408\u95f4\u4fdd\u7559\u3002\u666e\u901a\u83b7\u5f97\u683c\u6321\u4e0d\u4f1a\u589e\u52a0\u5b83\uff1b\u53ea\u6709\u660e\u786e\u7684\u8f6c\u5316\u624d\u4f1a\u3002\u91cd\u65b0\u6253\u51fa\u771f\u8a00\u672f\uff1a\u969c\u4f1a\u5c06\u50a8\u5907\u8865\u6ee1\u81f3\u5361\u724c\u6570\u503c\uff08\u53d7\u4fee\u6b63\u5f71\u54cd\uff09\uff0c\u4e0d\u53e0\u52a0\uff0c\u4e5f\u4e0d\u4f1a\u51cf\u5c11\u66f4\u5f3a\u7684\u50a8\u5907\u3002");
            BaseMod.addKeyword(null, "\u8d4e\u7f6a", new String[]{"\u8d4e\u7f6a"},
                    "\u8d1f\u9762\u6548\u679c\uff1a\u4f60\u5bf9\u6b64\u654c\u4eba\u7684\u76f4\u63a5\u653b\u51fb\u547d\u4e2d\u65f6\uff0c\u83b7\u5f97\u7b49\u540c\u5176\u5c42\u6570\u7684\u683c\u6321\u3002\u4e0d\u53d7\u654f\u6377\u52a0\u6210\u3002\u591a\u6b21\u65bd\u52a0\u53ef\u53e0\u52a0\u3002\u4e0d\u662f\u6301\u7eed\u4f24\u5bb3\u3002");
            BaseMod.addKeyword(null, "\u75af\u72c2", new String[]{"\u75af\u72c2"},
                    "\u6bcf\u6b21\u76f4\u63a5\u653b\u51fb\u547d\u4e2d\u83b7\u5f97 #b10 \u70b9\uff0c\u6bcf\u8df3\u4e00\u6b21\u6301\u7eed\u4f24\u5bb3\uff08\u5305\u62ec\u89e6\u53d1\u7684\u8df3\u6570\uff09\u83b7\u5f97 #b1 \u70b9\u3002\u56e0\u4f24\u5bb3\u800c\u5931\u53bb\u751f\u547d\u7684\u4e8b\u4ef6\u83b7\u5f97 #b5 \u70b9\u3002\u8fbe\u5230 #b100 \u70b9\u65f6\uff0c\u83b7\u5f97\u201c\u8fdb\u5165\u865a\u7a7a\u5f62\u6001\u201d\u3002\u5728\u9884\u5907\u3001\u6fc0\u6d3b\u6216\u51b7\u5374\u72b6\u6001\u4e0b\u4e0d\u4f1a\u83b7\u5f97\u3002");
            BaseMod.addKeyword(null, "\u4f20\u5947", new String[]{"\u4f20\u5947"},
                    "\u4f60\u7684\u724c\u7ec4\u4e2d\u53ea\u80fd\u6709\u4e00\u5f20\u4f20\u5947\u724c\u3002\u6218\u6597\u5f00\u59cb\u65f6\u81ea\u52a8\u88c5\u5907\uff0c\u65e0\u9700\u62bd\u5230\u6216\u6253\u51fa\u3002\u65e0\u6cd5\u88ab\u590d\u5236\u8fdb\u4f60\u7684\u724c\u7ec4\u3002");
            BaseMod.addKeyword(null, "\u503a\u52a1", new String[]{"\u503a\u52a1"},
                    "\u5728\u6bcf\u4e2a\u56de\u5408\u5f00\u59cb\u65f6\uff0c\u5931\u53bb\u7b49\u540c\u4e8e\u4f60\u7d2f\u8ba1\u503a\u52a1\u7684\u751f\u547d\u503c\u3002\u6301\u7eed\u6574\u573a\u6218\u6597\u3002");
            BaseMod.addKeyword(null, "\u5438\u8840\u9b3c\u4e4b\u89e6", new String[]{"\u5438\u8840\u9b3c\u4e4b\u89e6"},
                    "\u5728\u654c\u4eba\u884c\u52a8\u524d\uff0c\u9020\u6210 #b5 \u70b9\u52a0\u4e0a\u7cbe\u901a\u7684\u4f24\u5bb3\u5e76\u79fb\u9664\u4e00\u5c42\u3002\u65e0\u89c6\u683c\u6321\u4e0e\u529b\u91cf\u3002\u65bd\u52a0\u65f6\u589e\u52a0\u5269\u4f59\u8df3\u6570\uff0c\u6700\u591a #b5 \u5c42\u3002");
            BaseMod.addKeyword(null, "\u75db\u695a", new String[]{"\u75db\u695a"},
                    "\u5728\u654c\u4eba\u884c\u52a8\u524d\uff0c\u9020\u6210 #b3 \u70b9\u52a0\u4e0a\u7cbe\u901a\u7684\u4f24\u5bb3\u5e76\u79fb\u9664\u4e00\u5c42\u3002\u65e0\u89c6\u683c\u6321\u4e0e\u529b\u91cf\u3002\u65bd\u52a0\u65f6\u589e\u52a0\u5269\u4f59\u8df3\u6570\uff0c\u6700\u591a #b5 \u5c42\u3002");
            BaseMod.addKeyword(null, "\u766b\u72c2", new String[]{"\u766b\u72c2"},
                    "\u5728\u4f60\u7684\u56de\u5408\u7ed3\u675f\u65f6\uff0c\u9020\u6210\u76f8\u5f53\u4e8e\u5c42\u6570\u4e00\u534a\uff08\u5411\u4e0a\u53d6\u6574\uff09\u52a0\u4e0a\u7cbe\u901a\u7684\u4f24\u5bb3\uff0c\u65e0\u89c6\u683c\u6321\u3002\u79fb\u9664 #b1 \u5c42\u3002\u5c42\u6570\u65e0\u4e0a\u9650\u3002");
            BaseMod.addKeyword(null, "\u5ef6\u957f", new String[]{"\u5ef6\u957f"},
                    "\u4e3a\u5df2\u6709\u7684\u5438\u8840\u9b3c\u4e4b\u89e6\u548c\u75db\u695a\u589e\u52a0\u5c42\u6570\u3002\u4e0d\u4f1a\u521b\u9020\u4e0d\u5b58\u5728\u7684\u6301\u7eed\u4f24\u5bb3\uff0c\u4e0d\u6d88\u8017\u4eba\u5de5\u5236\u54c1\u3002");
            BaseMod.addKeyword(null, "\u6025\u901f", new String[]{"\u6025\u901f"},
                    "\u6bcf\u5c42\u4f7f\u5361\u724c\u7684\u660e\u786e\u91cd\u590d\u6b21\u6570\u6216\u6709\u6548 X \u503c\u589e\u52a0 #b1 \uff0c\u4ec5\u751f\u6548\u4e00\u6b21\u3002\u96f6\u80fd\u91cf\u65f6\u4e5f\u751f\u6548\u3002\u4e0d\u6539\u53d8\u201c\u6bcf\u2026\u2026\u201d\u6548\u679c\u3001\u6301\u7eed\u56de\u5408\u6216\u5468\u671f\u89e6\u53d1\u3002\u56de\u5408\u7ed3\u675f\u65f6\u5931\u53bb\u4e00\u534a\uff08\u5411\u4e0a\u53d6\u6574\uff09\uff0c\u9664\u975e\u53d7\u5230\u80fd\u91cf\u704c\u6ce8\u4fdd\u62a4\u3002");
            BaseMod.addKeyword(null, "\u51b7\u5374", new String[]{"\u51b7\u5374"},
                    "\u865a\u7a7a\u5f62\u6001\u7ed3\u675f\u540e\uff0c\u76f4\u5230\u4f60\u7684\u4e0b\u4e00\u4e2a\u73a9\u5bb6\u56de\u5408\u7ed3\u675f\u524d\u90fd\u65e0\u6cd5\u83b7\u5f97\u75af\u72c2\u3002");
            BaseMod.addKeyword(null, "\u6301\u7eed\u4f24\u5bb3", new String[]{"\u6301\u7eed\u4f24\u5bb3"},
                    "\u5438\u8840\u9b3c\u4e4b\u89e6\u3001\u75db\u695a\u4e0e\u766b\u72c2\u3002\u5bf9\u6bcf\u4e2a\u654c\u4eba\u5404\u8ba1\u4e00\u6b21\u3002\u5728\u56de\u5408\u7ed3\u675f\u65f6\u7ed3\u7b97\uff0c\u65e0\u89c6\u683c\u6321\u4e0e\u653b\u51fb\u4fee\u6b63\uff1b\u7cbe\u901a\u4f1a\u63d0\u9ad8\u5176\u4f24\u5bb3\u3002\u6bcf\u6b21\u7ed3\u7b97\uff08\u5305\u62ec\u89e6\u53d1\u7684\u7ed3\u7b97\uff09\u83b7\u5f97 #b1 \u70b9\u75af\u72c2\u3002\u989d\u5916\u7ed3\u7b97\u4e0d\u4f1a\u79fb\u9664\u5c42\u6570\u3002");
            BaseMod.addKeyword(null, "\u7cbe\u901a", new String[]{"\u7cbe\u901a"},
                    "\u6bcf\u70b9\u4f7f\u9020\u6210\u4f24\u5bb3\u7684\u6301\u7eed\u4f24\u5bb3\u7ed3\u7b97\u589e\u52a0 #b1 \u70b9\u4f24\u5bb3\u3002\u53ef\u4ee5\u4e3a\u8d1f\u6570\uff1b\u7ed3\u7b97\u4f24\u5bb3\u4e0d\u4f1a\u4f4e\u4e8e\u96f6\u3002");
            BaseMod.addKeyword(null, "\u865a\u7a7a\u5f62\u6001", new String[]{"\u865a\u7a7a\u5f62\u6001"},
                    "\u653b\u51fb\u724c\u8017\u80fd\u51cf\u5c11 #b1 \uff0c\u4f24\u5bb3\u63d0\u9ad8 #b50% \u3002X \u8017\u80fd\u4e0d\u53d8\u3002\u901a\u5e38\u5728\u4f60\u7684\u56de\u5408\u7ed3\u675f\u65f6\u7ed3\u675f\uff1b\u5411\u75af\u72c2\u6295\u964d\u4f1a\u8ba9\u5b83\u6301\u7eed\u5230\u6218\u6597\u7ed3\u675f\u3002");
        }
    }
}
