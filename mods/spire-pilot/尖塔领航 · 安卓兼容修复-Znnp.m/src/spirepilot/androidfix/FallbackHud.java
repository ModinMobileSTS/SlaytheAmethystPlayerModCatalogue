package spirepilot.androidfix;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.helpers.input.InputHelper;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import spirepilot.Gameplay;
import spirepilot.ui.Hud;
import spirepilot.ui.PhaseGate;

/**
 * 兜底条：只有当 Spire Pilot 自己的战斗面板没有画出来时（渲染抛异常、或相位门把它挡下），
 * 才在屏幕右侧画一个小条，显示当前的门控状态，并给出「计算 / 自动出牌 / 关掉」三个按钮。
 * 父 Mod 面板正常时这里什么都不画。
 */
public final class FallbackHud {

    private static final int BTN_COUNT = 3;
    private static final String[] LABELS = {"计算", "自动出牌", "关掉"};

    private static boolean off;
    private static int failures;

    private FallbackHud() {
    }

    private static float s() {
        return Settings.scale;
    }

    private static float[] box() {
        float sc = s();
        float w = 360.0f * sc;
        float h = 112.0f * sc;
        float x = Settings.WIDTH - w - 16.0f * sc;
        float y = Settings.HEIGHT - 136.0f * sc - h;
        return new float[]{x, y, w, h};
    }

    private static float[] btn(int index) {
        float sc = s();
        float[] b = box();
        float gap = 6.0f * sc;
        float pad = 8.0f * sc;
        float bw = (b[2] - pad * 2.0f - gap * (BTN_COUNT - 1)) / BTN_COUNT;
        float bh = 30.0f * sc;
        float x = b[0] + pad + index * (bw + gap);
        float y = b[1] + pad;
        return new float[]{x, y, bw, bh};
    }

    private static boolean inCombatRoom() {
        try {
            AbstractRoom room = AbstractDungeon.getCurrRoom();
            return room != null && room.phase == AbstractRoom.RoomPhase.COMBAT;
        } catch (Throwable t) {
            return false;
        }
    }

    /** 只有在战斗房间里、且父 Mod 的战斗面板没能显示时才启用。 */
    public static boolean active() {
        if (off) {
            return false;
        }
        try {
            if (CardCrawlGame.mode != CardCrawlGame.GameMode.GAMEPLAY) {
                return false;
            }
            if (AbstractDungeon.isFadingIn || AbstractDungeon.isFadingOut) {
                return false;
            }
            if (!inCombatRoom()) {
                return false;
            }
            // 面板被隐藏时父 Mod 自己会画「显示面板」按钮，不需要兜底。
            if (!Hud.visible()) {
                return false;
            }
            return Hud.failures() > 0 || !PhaseGate.fighting();
        } catch (Throwable t) {
            return false;
        }
    }

    private static String diagLine() {
        String gate;
        try {
            gate = PhaseGate.fighting() ? "fighting" : "blocked";
        } catch (Throwable t) {
            gate = "?";
        }
        int fail;
        try {
            fail = Hud.failures();
        } catch (Throwable t) {
            fail = -1;
        }
        String mode;
        try {
            mode = CardCrawlGame.mode == null ? "null" : CardCrawlGame.mode.name();
        } catch (Throwable t) {
            mode = "?";
        }
        return "fail=" + fail + " gate=" + gate + " mode=" + mode;
    }

    private static String detailLine() {
        try {
            String last = Hud.lastFailure();
            if (last == null || last.isEmpty()) {
                return "";
            }
            if (last.length() > 52) {
                last = last.substring(0, 52) + "...";
            }
            return last;
        } catch (Throwable t) {
            return "";
        }
    }

    private static BitmapFont font() {
        if (FontHelper.charDescFont != null) {
            return FontHelper.charDescFont;
        }
        if (FontHelper.topPanelInfoFont != null) {
            return FontHelper.topPanelInfoFont;
        }
        return FontHelper.buttonLabelFont;
    }

    public static void render(SpriteBatch sb) {
        if (!active() || sb == null) {
            return;
        }
        BitmapFont font = font();
        if (font == null) {
            return;
        }
        boolean drawing = sb.isDrawing();
        Color oldBatch = new Color(sb.getColor());
        Color oldFont = font.getColor() == null ? null : new Color(font.getColor());
        if (!drawing) {
            sb.begin();
        }
        try {
            float sc = s();
            float[] b = box();
            float pad = 8.0f * sc;
            if (ImageMaster.WHITE_SQUARE_IMG != null) {
                sb.setColor(0.0f, 0.0f, 0.0f, 0.72f);
                sb.draw(ImageMaster.WHITE_SQUARE_IMG, b[0], b[1], b[2], b[3]);
            }
            sb.setColor(Color.WHITE);
            font.setColor(1.0f, 1.0f, 1.0f, 1.0f);
            float top = b[1] + b[3] - 18.0f * sc;
            font.draw(sb, "Spire Pilot 面板未显示（安卓兜底）", b[0] + pad, top);
            font.draw(sb, diagLine(), b[0] + pad, top - 18.0f * sc);
            String detail = detailLine();
            if (!detail.isEmpty()) {
                font.draw(sb, detail, b[0] + pad, top - 36.0f * sc);
            }
            for (int i = 0; i < BTN_COUNT; i++) {
                float[] r = btn(i);
                if (ImageMaster.WHITE_SQUARE_IMG != null) {
                    sb.setColor(0.24f, 0.43f, 0.67f, 0.9f);
                    sb.draw(ImageMaster.WHITE_SQUARE_IMG, r[0], r[1], r[2], r[3]);
                    sb.setColor(Color.WHITE);
                }
                font.setColor(1.0f, 1.0f, 1.0f, 1.0f);
                font.draw(sb, LABELS[i], r[0] + 8.0f * sc, r[1] + r[3] - 9.0f * sc);
            }
        } catch (Throwable t) {
            if (failures++ == 0) {
                RuntimeDir.note("fallback render failed: " + t);
            }
        } finally {
            if (oldFont != null) {
                font.setColor(oldFont);
            }
            sb.setColor(oldBatch);
            if (!drawing) {
                sb.end();
            }
        }
    }

    public static void update() {
        if (!active()) {
            return;
        }
        try {
            if (!InputHelper.justClickedLeft) {
                return;
            }
            float mx = InputHelper.mX;
            float my = InputHelper.mY;
            for (int i = 0; i < BTN_COUNT; i++) {
                float[] r = btn(i);
                if (mx >= r[0] && mx <= r[0] + r[2] && my >= r[1] && my <= r[1] + r[3]) {
                    InputHelper.justClickedLeft = false;
                    activate(i);
                    return;
                }
            }
        } catch (Throwable t) {
            if (failures++ == 0) {
                RuntimeDir.note("fallback click handling failed: " + t);
            }
        }
    }

    private static void activate(int index) {
        try {
            if (index == 0) {
                Gameplay.startQuickSolve();
                RuntimeDir.note("fallback: startQuickSolve()");
            } else if (index == 1) {
                Gameplay.toggleAutopilot();
                RuntimeDir.note("fallback: toggleAutopilot() -> " + Gameplay.autopilot());
            } else {
                off = true;
                RuntimeDir.note("fallback: closed by user");
            }
        } catch (Throwable t) {
            RuntimeDir.note("fallback button " + index + " failed: " + t);
        }
    }
}
