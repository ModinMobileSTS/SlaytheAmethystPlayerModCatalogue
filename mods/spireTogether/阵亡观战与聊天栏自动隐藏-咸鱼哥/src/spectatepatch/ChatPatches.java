package spectatepatch;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import spireTogether.chat.ChatConsole;

/**
 * Hooks into the mod's chat console: drives the auto hide timers, the click handling and
 * the extra close button, and replaces the mod's permanent "Press TAB to open chat" bar.
 */
public final class ChatPatches {

    private ChatPatches() {
    }

    @SpirePatch2(clz = ChatConsole.class, method = "receivePostUpdate", paramtypez = {})
    public static class ChatUpdate {
        public static void Prefix() {
            ChatTweaks.onUpdate();
        }

        public static void Postfix() {
            ChatTweaks.animateTranscript();
            ChatTweaks.onUpdateEnd();
        }
    }

    @SpirePatch2(clz = ChatConsole.class, method = "receiveRender", paramtypez = { SpriteBatch.class })
    public static class ChatRender {
        public static void Postfix(Object[] __args) {
            SpriteBatch sb = null;
            if (__args != null && __args.length > 0 && __args[0] instanceof SpriteBatch) {
                sb = (SpriteBatch) __args[0];
            }
            if (ChatConsole.visible) {
                ChatTweaks.renderOpen(sb);
            } else {
                ChatTweaks.renderClosed(sb);
            }
        }
    }
}
