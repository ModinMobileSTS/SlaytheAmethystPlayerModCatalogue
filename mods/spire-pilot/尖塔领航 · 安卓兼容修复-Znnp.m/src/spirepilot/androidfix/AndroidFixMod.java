package spirepilot.androidfix;

import basemod.BaseMod;
import basemod.interfaces.PostInitializeSubscriber;
import basemod.interfaces.PostRenderSubscriber;
import basemod.interfaces.PostUpdateSubscriber;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import spirepilot.ui.Hud;
import spirepilot.ui.PanelState;

/**
 * Spire Pilot 的 Android 适配补丁入口。
 * 不改父 Mod 的类，只做三件事：
 * 1) 把父 Mod 的运行时目录（日志 / 设置）重定向到可写位置；
 * 2) 启动后把 HUD 面板强制置为可见；
 * 3) 战斗内若父 Mod 面板没有显示出来，画一个最小兜底条。
 */
@SpireInitializer
public final class AndroidFixMod
        implements PostInitializeSubscriber, PostUpdateSubscriber, PostRenderSubscriber {

    public static void initialize() {
        // 此时 Gdx 往往还没起来，能修就修；修不了会在 receivePostInitialize 再试一次。
        RuntimeDir.ensure();
        BaseMod.subscribe(new AndroidFixMod());
    }

    @Override
    public void receivePostInitialize() {
        RuntimeDir.ensure();
        boolean before = safeVisible();
        if (!before) {
            try {
                Hud.toggle();
                RuntimeDir.note("hud was hidden -> forced visible");
            } catch (Throwable t) {
                RuntimeDir.note("force hud visible failed: " + t);
            }
        }
        RuntimeDir.note("postInitialize: " + RuntimeDir.action()
                + " | dir=" + RuntimeDir.dirPath()
                + " | hudVisibleBefore=" + before
                + " | hudVisibleAfter=" + safeVisible()
                + " | panelHidden=" + safeHidden());
    }

    @Override
    public void receivePostUpdate() {
        FallbackHud.update();
    }

    @Override
    public void receivePostRender(SpriteBatch spriteBatch) {
        FallbackHud.render(spriteBatch);
    }

    private static boolean safeVisible() {
        try {
            return Hud.visible();
        } catch (Throwable t) {
            return false;
        }
    }

    private static String safeHidden() {
        try {
            return String.valueOf(PanelState.hidden());
        } catch (Throwable t) {
            return "?";
        }
    }
}
