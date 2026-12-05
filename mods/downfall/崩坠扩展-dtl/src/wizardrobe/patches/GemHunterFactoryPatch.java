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
import wizardrobe.blights.Gemification;

/** BlightHelper factory for the Gem Hunter blight, plus optional integrations wired in at patch time. */
@SpirePatch2(cls = "com.megacrit.cardcrawl.helpers.BlightHelper", method = "getBlight", paramtypez = {String.class})
public final class GemHunterFactoryPatch {
    private GemHunterFactoryPatch() {
    }

    @SpireRawPatch
    public static void optionalIntegrations(CtBehavior target) throws Exception {
        ClassPool pool = target.getDeclaringClass().getClassPool();
        if (Loader.isModLoaded("spireTogether")) {
            CtClass starting = pool.get("spireTogether.patches.StartingItemsPatches");
            javassist.CtMethod give = starting.getDeclaredMethod("GiveRewards", new CtClass[0]);
            give.insertBefore("{ if (wizardrobe.StartingRelicQueue.skipRepeatedBatch()) return; wizardrobe.StartingRelicQueue.beginCapture(); }");
            give.instrument(new javassist.expr.ExprEditor() {
                @Override public void edit(javassist.expr.MethodCall call) throws javassist.CannotCompileException {
                    if ("Obtain".equals(call.getMethodName())) {
                        call.replace("{ if (!wizardrobe.StartingRelicQueue.capture($0)) { $proceed($$); } }");
                    } else if ("com.megacrit.cardcrawl.characters.AbstractPlayer".equals(call.getClassName())
                            && "hasRelic".equals(call.getMethodName())) {
                        // GiveRewards checks globals after startingRelics; deferred relics must count as owned here.
                        call.replace("{ $_ = $proceed($$) || wizardrobe.StartingRelicQueue.hasQueuedRelic($1); }");
                    }
                }
            });
            give.insertAfter("{ wizardrobe.StartingRelicQueue.endCapture(); }", true);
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
        if (Gemification.ID.equals(__args[0])) {
            return SpireReturn.Return(new Gemification());
        }
        if (GemHunter.ID.equals(__args[0])) {
            return SpireReturn.Return(new GemHunter());
        }
        return SpireReturn.Continue();
    }
}
