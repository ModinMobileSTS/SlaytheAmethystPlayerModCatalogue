package intentgraphauto.patch;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import intentgraphauto.AutoGraphMod;
import intentgraphauto.AutoGraphRenderer;
import io.chaofan.sts.intentgraph.IntentGraphMod;

/**
 * The parent mod returns early inside renderIntentGraphForMonster when it has no hand written
 * graph for the hovered monster. This postfix runs at that early return (and after the normal
 * render) and draws a self generated graph instead, so the parent's hover detection, toggle key
 * and cursor handling stay in charge.
 */
@SpirePatch2(clz = IntentGraphMod.class, method = "renderIntentGraphForMonster",
        paramtypez = {AbstractMonster.class, SpriteBatch.class})
public class RenderIntentGraphForMonsterPatch {

    @SpirePostfixPatch
    public static void postfix(AbstractMonster monster, SpriteBatch sb) {
        if (monster == null || sb == null) {
            return;
        }
        try {
            if (hasExplicitGraph(monster)) {
                return;
            }
            AutoGraphRenderer.render(monster, sb);
        } catch (Throwable t) {
            AutoGraphMod.logError(t);
        }
    }

    private static boolean hasExplicitGraph(AbstractMonster monster) {
        IntentGraphMod mod = IntentGraphMod.instance;
        if (mod == null) {
            return true;
        }
        if (mod.getIntentGraph(monster.getClass().getName()) != null) {
            return true;
        }
        return monster.id != null && mod.getIntentGraph(monster.id) != null;
    }
}
