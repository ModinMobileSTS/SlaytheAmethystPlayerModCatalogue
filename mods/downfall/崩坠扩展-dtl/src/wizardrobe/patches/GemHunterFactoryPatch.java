package wizardrobe.patches;

import com.evacipated.cardcrawl.modthespire.Loader;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireRawPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.blights.AbstractBlight;
import javassist.ClassPool;
import javassist.CtBehavior;
import javassist.CtClass;
import wizardrobe.blights.GemHunter;

/** BlightHelper factory for the Gem Hunter blight, plus optional integrations wired in at patch time. */
@SpirePatch2(cls = "com.megacrit.cardcrawl.helpers.BlightHelper", method = "getBlight", paramtypez = {String.class})
public final class GemHunterFactoryPatch {
    private GemHunterFactoryPatch() {
    }

    @SpireRawPatch
    public static void optionalIntegrations(CtBehavior target) throws Exception {
        ClassPool pool = target.getDeclaringClass().getClassPool();
        if (Loader.isModLoaded("spireTogether")) {
            CtClass screen = pool.get("spireTogether.screens.misc.BlightSelectScreen");
            screen.getDeclaredConstructor(new CtClass[]{pool.get("java.util.ArrayList"), pool.get("java.util.ArrayList"), CtClass.intType})
                    .insertBeforeBody("{ wizardrobe.patches.GemHunterLobbyPatch.addOption($1); }");
        }
        if (Loader.isModLoaded("CampfireAuction")) {
            CtClass loot = pool.get("campfireauction.Loot");
            loot.getDeclaredMethod("generate", new CtClass[0]).insertAfter("{ $_ = wizardrobe.patches.AuctionExclusivePatch.addExclusive($_); }");
        }
    }

    @SpirePrefixPatch
    public static SpireReturn<AbstractBlight> Prefix(Object[] __args) {
        if (GemHunter.ID.equals(__args[0])) {
            return SpireReturn.Return(new GemHunter());
        }
        return SpireReturn.Continue();
    }
}
