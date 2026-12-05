package spectatepatch;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.helpers.input.InputHelper;
import com.megacrit.cardcrawl.ui.DialogWord;
import java.lang.reflect.Method;
import java.util.ArrayList;
import spireTogether.SpireTogetherMod;
import spireTogether.chat.ChatConsole;

/**
 * Client side chat quality of life: the mod's chat panel can now be closed and hides itself.
 *
 * - new messages pop the transcript up for a few seconds, then it hides again
 * - the open chat input closes itself after a while without typing
 * - a small close button is drawn on the panel, and the mod's permanent
 *   "Press TAB to open chat" bar is replaced by a compact clickable chat button
 */
public final class ChatTweaks {

    private static final float TRANSCRIPT_SECONDS = 6.0f;
    private static final float IDLE_CLOSE_SECONDS = 20.0f;

    private static final float BOX_X = 200.0f;
    private static final float BOX_Y = 200.0f;
    private static final float BOX_W = 800.0f;
    private static final float LINE_H = 40.0f;
    private static final float CLOSE_SIZE = 40.0f;
    private static final float BAR_W = 150.0f;
    private static final float BAR_H = 34.0f;

    private static final Color BAR_BG = new Color(0.1f, 0.12f, 0.15f, 0.85f);
    private static final Color BAR_BORDER = new Color(0.78f, 0.73f, 0.62f, 0.95f);
    private static final Color BAR_TEXT = new Color(0.92f, 0.9f, 0.84f, 1.0f);

    private static final String CHAT_KEYBOARD_SOURCE = "system_keyboard_preview:together_in_spire_chat";

    private static float transcriptTimer = 0.0f;
    private static float idleTimer = 0.0f;
    private static int lastHistorySize = -1;
    private static String lastText = "";
    private static boolean wasVisible = false;

    private static Method keyboardRequest = null;
    private static boolean keyboardRequestResolved = false;

    private ChatTweaks() {
    }

    // ------------------------------------------------------------------ update

    public static void onUpdate() {
        float delta = Gdx.graphics.getDeltaTime();
        if (!SpireTogetherMod.isConnected) {
            reset();
            return;
        }
        // Our compact chat button replaces the mod's idle hint bar, so that bar must not show.
        ChatConsole.openedChat = true;

        int size = ChatConsole.history == null ? 0 : ChatConsole.history.size();
        if (lastHistorySize < 0) {
            lastHistorySize = size;
        } else {
            if (size > lastHistorySize) {
                transcriptTimer = TRANSCRIPT_SECONDS;
            }
            lastHistorySize = size;
        }
        if (transcriptTimer > 0.0f) {
            transcriptTimer -= delta;
        }

        boolean visible = ChatConsole.visible;
        if (visible && !wasVisible) {
            idleTimer = 0.0f;
        }
        wasVisible = visible;

        String text = ChatConsole.currentText == null ? "" : ChatConsole.currentText;
        if (!text.equals(lastText)) {
            lastText = text;
            idleTimer = 0.0f;
        } else if (visible) {
            idleTimer += delta;
        }
        if (visible && idleTimer > IDLE_CLOSE_SECONDS) {
            closeChat();
        }
    }

    public static void animateTranscript() {
        if (!transcriptActive() || ChatConsole.historyToRender == null) {
            return;
        }
        for (Object lineObject : ChatConsole.historyToRender) {
            if (!(lineObject instanceof ArrayList)) {
                continue;
            }
            for (Object wordObject : (ArrayList) lineObject) {
                if (wordObject instanceof DialogWord) {
                    ((DialogWord) wordObject).update();
                }
            }
        }
    }

    public static void onUpdateEnd() {
        if (!SpireTogetherMod.isConnected || !InputHelper.justClickedLeft) {
            return;
        }
        float mx = InputHelper.mX;
        float my = InputHelper.mY;
        if (ChatConsole.visible) {
            if (inside(mx, my, closeX(), closeY(), closeSize(), closeSize())) {
                InputHelper.justClickedLeft = false;
                closeChat();
            }
            return;
        }
        if (transcriptActive()) {
            if (inside(mx, my, closeX(), closeY(), closeSize(), closeSize())) {
                InputHelper.justClickedLeft = false;
                transcriptTimer = 0.0f;
                return;
            }
            if (inside(mx, my, boxX(), boxY(), boxW(), boxHeight())) {
                InputHelper.justClickedLeft = false;
                transcriptTimer = 0.0f;
                openChat();
            }
            return;
        }
        if (inside(mx, my, boxX(), boxY(), BAR_W * Settings.scale, BAR_H * Settings.scale)) {
            InputHelper.justClickedLeft = false;
            openChat();
        }
    }

    private static void openChat() {
        ChatConsole.open();
        requestAndroidKeyboard();
    }

    private static void closeChat() {
        transcriptTimer = 0.0f;
        idleTimer = 0.0f;
        ChatConsole.close();
    }

    private static void reset() {
        transcriptTimer = 0.0f;
        idleTimer = 0.0f;
        lastHistorySize = -1;
        lastText = "";
        wasVisible = false;
    }

    /** Best effort: let the bundled Amethyst runtime compat mod pop the Android keyboard. */
    private static void requestAndroidKeyboard() {
        if (!keyboardRequestResolved) {
            keyboardRequestResolved = true;
            try {
                Class<?> clazz = Class.forName("io.stamethyst.compatmod.compatibility.TogetherInSpireInputFieldKeyboardPatches");
                Method method = clazz.getDeclaredMethod("requestAndroidKeyboard", String.class, String.class,
                        int.class, String.class);
                method.setAccessible(true);
                keyboardRequest = method;
            } catch (Throwable ignored) {
                keyboardRequest = null;
            }
        }
        if (keyboardRequest == null) {
            return;
        }
        try {
            keyboardRequest.invoke(null, ChatConsole.currentText == null ? "" : ChatConsole.currentText, "",
                    Integer.valueOf(-1), CHAT_KEYBOARD_SOURCE);
        } catch (Throwable ignored) {
            // keyboard stays hidden, the player can still type on desktop
        }
    }

    // ------------------------------------------------------------------ render

    public static void renderClosed(SpriteBatch sb) {
        if (sb == null || ChatConsole.visible || !SpireTogetherMod.isConnected) {
            return;
        }
        if (transcriptActive()) {
            drawTranscript(sb);
            drawCloseButton(sb);
        } else {
            drawChatButton(sb);
        }
    }

    public static void renderOpen(SpriteBatch sb) {
        if (sb == null || !ChatConsole.visible) {
            return;
        }
        drawCloseButton(sb);
    }

    private static void drawTranscript(SpriteBatch sb) {
        if (ChatConsole.consoleBackground == null || ChatConsole.historyToRender == null) {
            return;
        }
        Color previous = sb.getColor().cpy();
        sb.setColor(Color.BLUE);
        sb.draw(ChatConsole.consoleBackground, boxX(), boxY(), boxW(), boxHeight());
        sb.setColor(Color.WHITE);
        int lines = linesShown();
        int drawn = 0;
        for (Object lineObject : ChatConsole.historyToRender) {
            if (drawn >= lines - 1) {
                break;
            }
            drawn++;
            if (!(lineObject instanceof ArrayList)) {
                continue;
            }
            for (Object wordObject : (ArrayList) lineObject) {
                if (wordObject instanceof DialogWord) {
                    ((DialogWord) wordObject).render(sb);
                }
            }
        }
        sb.setColor(previous);
    }

    private static void drawChatButton(SpriteBatch sb) {
        Color previous = sb.getColor().cpy();
        float x = boxX();
        float y = boxY();
        float w = BAR_W * Settings.scale;
        float h = BAR_H * Settings.scale;
        float border = 1.5f * Settings.scale;
        sb.setColor(BAR_BG);
        sb.draw(ImageMaster.WHITE_SQUARE_IMG, x, y, w, h);
        sb.setColor(BAR_BORDER);
        sb.draw(ImageMaster.WHITE_SQUARE_IMG, x, y, w, border);
        sb.draw(ImageMaster.WHITE_SQUARE_IMG, x, y + h - border, w, border);
        sb.draw(ImageMaster.WHITE_SQUARE_IMG, x, y, border, h);
        sb.draw(ImageMaster.WHITE_SQUARE_IMG, x + w - border, y, border, h);
        sb.setColor(previous);
        if (FontHelper.charDescFont != null) {
            FontHelper.renderFontCentered(sb, FontHelper.charDescFont, chatLabel(), x + w / 2.0f, y + h / 2.0f,
                    BAR_TEXT);
        }
    }

    private static void drawCloseButton(SpriteBatch sb) {
        Color previous = sb.getColor().cpy();
        float size = closeSize();
        float x = closeX();
        float y = closeY();
        float border = 1.5f * Settings.scale;
        sb.setColor(BAR_BG);
        sb.draw(ImageMaster.WHITE_SQUARE_IMG, x, y, size, size);
        sb.setColor(BAR_BORDER);
        sb.draw(ImageMaster.WHITE_SQUARE_IMG, x, y, size, border);
        sb.draw(ImageMaster.WHITE_SQUARE_IMG, x, y + size - border, size, border);
        sb.draw(ImageMaster.WHITE_SQUARE_IMG, x, y, border, size);
        sb.draw(ImageMaster.WHITE_SQUARE_IMG, x + size - border, y, border, size);
        sb.setColor(previous);
        if (FontHelper.charDescFont != null) {
            FontHelper.renderFontCentered(sb, FontHelper.charDescFont, "X", x + size / 2.0f, y + size / 2.0f,
                    BAR_TEXT);
        }
    }

    // ------------------------------------------------------------------ geometry

    private static String chatLabel() {
        try {
            return Settings.language == Settings.GameLanguage.ZHS ? "\u804a\u5929" : "CHAT";
        } catch (Throwable ignored) {
            return "CHAT";
        }
    }

    public static boolean transcriptActive() {
        return !ChatConsole.visible && transcriptTimer > 0.0f;
    }

    private static int linesShown() {
        int count = ChatConsole.history == null ? 1 : ChatConsole.history.size() + 1;
        int cap = ChatConsole.largeMode ? 20 : 8;
        if (count > cap) {
            count = cap;
        }
        return count < 1 ? 1 : count;
    }

    private static float boxX() {
        return BOX_X * Settings.scale;
    }

    private static float boxY() {
        return BOX_Y * Settings.scale;
    }

    private static float boxW() {
        return BOX_W * Settings.scale;
    }

    private static float boxHeight() {
        return (LINE_H + LINE_H * (linesShown() - 1)) * Settings.scale;
    }

    private static float closeSize() {
        return CLOSE_SIZE * Settings.scale;
    }

    private static float closeX() {
        return boxX() + BOX_W * Settings.scale - closeSize() - 8.0f * Settings.scale;
    }

    private static float closeY() {
        return boxY() + boxHeight() + 4.0f * Settings.scale;
    }

    private static boolean inside(float x, float y, float rx, float ry, float rw, float rh) {
        return x >= rx && x <= rx + rw && y >= ry && y <= ry + rh;
    }
}
