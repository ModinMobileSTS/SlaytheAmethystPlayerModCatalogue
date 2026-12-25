package orisonhint;

import basemod.BaseMod;
import basemod.interfaces.PostRenderSubscriber;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;

/**
 * Entry point of the patch mod. Only rendering work is done here; the actual
 * behavior lives in {@link OrisonHintRenderer} and the patch classes.
 */
@SpireInitializer
public class OrisonHintMod implements PostRenderSubscriber {

    public OrisonHintMod() {
        BaseMod.subscribe(this);
    }

    public static void initialize() {
        new OrisonHintMod();
    }

    @Override
    public void receivePostRender(SpriteBatch sb) {
        OrisonHintRenderer.render(sb);
    }
}
