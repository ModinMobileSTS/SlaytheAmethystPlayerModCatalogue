package intentgraphauto;

import basemod.BaseMod;
import basemod.interfaces.PostRenderSubscriber;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@SpireInitializer
public class AutoGraphMod implements PostRenderSubscriber {

    public static final Logger LOGGER = LogManager.getLogger(AutoGraphMod.class.getName());

    private static boolean errorLogged;

    public static void initialize() {
        LOGGER.info("Initializing automatic intent graph for uncovered monsters");
        BaseMod.subscribe(new AutoGraphMod());
    }

    @Override
    public void receivePostRender(SpriteBatch sb) {
        try {
            Observations.observe();
        } catch (Throwable t) {
            logError(t);
        }
    }

    public static void logError(Throwable t) {
        if (!errorLogged) {
            errorLogged = true;
            LOGGER.warn("Automatic intent graph failed", t);
        }
    }
}
