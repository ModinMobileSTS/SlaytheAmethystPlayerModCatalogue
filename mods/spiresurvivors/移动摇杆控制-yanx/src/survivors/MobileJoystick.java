package survivors;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.evacipated.cardcrawl.modthespire.lib.ByRef;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.input.InputHelper;

/** Touch joystick and small in-game setup controls for Spire Survivors. */
public final class MobileJoystick {
    private static Preferences prefs;
    private static boolean loaded;
    private static boolean enabled = true;
    private static boolean fixed = true;
    private static boolean leftHalf = true;
    private static int moveLeft = 29, moveRight = 32, moveUp = 47, moveDown = 51;
    private static int bindingSlot = -1;
    private static float baseX = 165.0f;
    private static float baseY = 165.0f;
    private static float radius = 115.0f;
    private static boolean draggingBase;
    private static boolean movingBase;
    private static float knobX;
    private static float knobY;

    private MobileJoystick() {}

    private static void load() {
        if (loaded || Gdx.app == null) return;
        prefs = Gdx.app.getPreferences("spiresurvivors_mobile_joystick");
        enabled = prefs.getBoolean("enabled", true);
        fixed = prefs.getBoolean("fixed", true);
        leftHalf = prefs.getBoolean("leftHalf", true);
        moveLeft = prefs.getInteger("moveLeft", 29);
        moveRight = prefs.getInteger("moveRight", 32);
        moveUp = prefs.getInteger("moveUp", 47);
        moveDown = prefs.getInteger("moveDown", 51);
        baseX = prefs.getFloat("x", 165.0f);
        baseY = prefs.getFloat("y", 165.0f);
        radius = MathUtils.clamp(prefs.getFloat("radius", 115.0f), 85.0f, 175.0f);
        loaded = true;
    }

    private static void save() {
        load();
        if (prefs == null) return;
        prefs.putBoolean("enabled", enabled);
        prefs.putBoolean("fixed", fixed);
        prefs.putBoolean("leftHalf", leftHalf);
        prefs.putInteger("moveLeft", moveLeft);
        prefs.putInteger("moveRight", moveRight);
        prefs.putInteger("moveUp", moveUp);
        prefs.putInteger("moveDown", moveDown);
        prefs.putFloat("x", baseX);
        prefs.putFloat("y", baseY);
        prefs.putFloat("radius", radius);
        prefs.flush();
    }

    private static float boardScale() { return Math.min((float)Settings.WIDTH / 1600.0f, (float)Settings.HEIGHT / 900.0f); }
    private static float boardOffsetX() { return (Settings.WIDTH - 1600.0f * boardScale()) * 0.5f; }
    private static float boardOffsetY() { return (Settings.HEIGHT - 900.0f * boardScale()) * 0.5f; }
    private static float screenX() { return (InputHelper.mX - boardOffsetX()) / boardScale(); }
    private static float screenY() { return 900.0f - (InputHelper.mY - boardOffsetY()) / boardScale(); }

    private static boolean touchDown() { return Gdx.input.isTouched() || InputHelper.isMouseDown; }

    @SpirePatch(clz = survivors.Survivors.Wave.class, method = "input", paramtypez = {})
    public static class TouchInput {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(survivors.Survivors.Wave __instance) {
            float px = screenX();
            float py = screenY();
            if (__instance.paused) {
                if (InputHelper.justClickedLeft && px >= 980.0f && px <= 1590.0f && py >= 785.0f && py <= 875.0f) {
                    int button = (int)((px - 990.0f) / 120.0f);
                    if (button == 0) enabled = !enabled;
                    else if (button == 1) fixed = !fixed;
                    else if (button == 2) leftHalf = !leftHalf;
                    else if (button == 3) radius = radius >= 150.0f ? 85.0f : radius + 30.0f;
                    else if (button == 4) movingBase = true;
                    save();
                    InputHelper.justClickedLeft = false;
                } else if (InputHelper.justClickedLeft && px >= 980.0f && px <= 1590.0f && py >= 700.0f && py < 780.0f) {
                    int slot = (int)((px - 990.0f) / 145.0f);
                    if (slot >= 0 && slot < 4) bindingSlot = slot;
                    InputHelper.justClickedLeft = false;
                }
                if (bindingSlot >= 0) {
                    for (int key = 1; key < 256; key++) {
                        if (!Gdx.input.isKeyJustPressed(key)) continue;
                        if (bindingSlot == 0) moveLeft = key;
                        else if (bindingSlot == 1) moveRight = key;
                        else if (bindingSlot == 2) moveUp = key;
                        else moveDown = key;
                        bindingSlot = -1;
                        save();
                        break;
                    }
                }
            }
            if (movingBase && InputHelper.justClickedLeft && py > 90.0f && py < 810.0f) {
                baseX = MathUtils.clamp(px, radius, 1600.0f - radius);
                baseY = MathUtils.clamp(py, radius, 900.0f - radius);
                movingBase = false;
                fixed = true;
                save();
                InputHelper.justClickedLeft = false;
            } else if (InputHelper.justClickedLeft && py < 80.0f) {
                if (px > 1190.0f && px < 1286.0f) enabled = !enabled;
                else if (px >= 1292.0f && px < 1388.0f) fixed = !fixed;
                else if (px >= 1394.0f && px < 1490.0f) radius = radius >= 150.0f ? 85.0f : radius + 30.0f;
                else if (px >= 1496.0f && px < 1592.0f) movingBase = true;
                save();
                InputHelper.justClickedLeft = false;
            }
            if (enabled && __instance.arenaShown && !__instance.hand() && !__instance.paused && !__instance.closing) {
                if (touchDown() && (leftHalf ? px < 800.0f : px >= 800.0f)) {
                    if (!fixed && !draggingBase) {
                        baseX = px;
                        baseY = py;
                        draggingBase = true;
                    }
                    float ax = baseX;
                    float ay = baseY;
                    float dx = px - ax;
                    float dy = py - ay;
                    float len = (float)Math.sqrt(dx * dx + dy * dy);
                    float dead = radius * 0.12f;
                    if (len > dead) {
                        float amount = Math.min(1.0f, (len - dead) / (radius - dead));
                        TouchInputState.x = dx / len * amount;
                        TouchInputState.y = dy / len * amount;
                    } else {
                        TouchInputState.x = 0.0;
                        TouchInputState.y = 0.0;
                    }
                    float response = Math.min(1.0f, len / Math.max(1.0f, radius * 0.72f));
                    TouchInputState.x *= response;
                    TouchInputState.y *= response;
                    knobX = ax + dx * Math.min(1.0f, 1.0f / Math.max(1.0f, len / radius));
                    knobY = ay + dy * Math.min(1.0f, 1.0f / Math.max(1.0f, len / radius));
                } else {
                    draggingBase = false;
                    TouchInputState.x = 0.0;
                    TouchInputState.y = 0.0;
                }
            } else {
                draggingBase = false;
                TouchInputState.x = 0.0;
                TouchInputState.y = 0.0;
            }
            return SpireReturn.Continue();
        }
    }

    @SpirePatch(clz = survivors.Survivors.Wave.class, method = "tick", paramtypez = {double.class, double.class})
    public static class Movement {
        @SpirePrefixPatch
        public static void prefix(survivors.Survivors.Wave __instance, @ByRef double[] dx, @ByRef double[] dy) {
            if (enabled && __instance.arenaShown && !__instance.hand() && !__instance.paused && !__instance.closing && touchDown()) {
                dx[0] = TouchInputState.x;
                dy[0] = TouchInputState.y;
            }
        }
    }

    @SpirePatch(clz = survivors.Board.class, method = "render", paramtypez = {SpriteBatch.class, survivors.Survivors.Wave.class})
    public static class DrawJoystick {
        @SpirePostfixPatch
        public static void postfix(survivors.Board __instance, SpriteBatch b, survivors.Survivors.Wave w) {
            if (w == null) return;
            Color old = b.getColor().cpy();
            if (w.paused) {
                __instance.rect(970.0f, 680.0f, 620.0f, 210.0f, 0x101820, 0.94f);
                __instance.text("移动控制设置", 1280.0f, 865.0f, 22.0f, 0xFFFFFF, 580.0f);
                String[] labels = new String[]{enabled ? "摇杆：开启" : "摇杆：关闭", fixed ? "模式：固定" : "模式：跟随", leftHalf ? "区域：左半屏" : "区域：右半屏", "大小：" + (int)radius, movingBase ? "点选位置" : "设置位置"};
                for (int i = 0; i < labels.length; i++) {
                    __instance.rect(990.0f + i * 120.0f, 800.0f, 112.0f, 58.0f, 0x243541, 0.96f);
                    __instance.text(labels[i], 1046.0f + i * 120.0f, 832.0f, 13.0f, 0xA6F4FA, 108.0f);
                }
                __instance.text("移动方向键（点击后按下新键）", 1280.0f, 770.0f, 16.0f, 0xFFFFFF, 580.0f);
                String[] binds = new String[]{"左键 " + moveLeft, "右键 " + moveRight, "上键 " + moveUp, "下键 " + moveDown};
                for (int i = 0; i < 4; i++) {
                    __instance.rect(990.0f + i * 145.0f, 700.0f, 137.0f, 56.0f, bindingSlot == i ? 0x5B4A27 : 0x243541, 0.96f);
                    __instance.text((bindingSlot == i ? "按键… " : "重绑 ") + binds[i], 1058.0f + i * 145.0f, 730.0f, 13.0f, 0xFFFFFF, 132.0f);
                }
                b.setColor(old);
                return;
            }
            if (!enabled || w.hand() || !w.arenaShown) return;
            float x = fixed ? baseX : (draggingBase ? baseX : (leftHalf ? 400.0f : 1200.0f));
            float y = fixed ? baseY : (draggingBase ? baseY : 165.0f);
            float r = radius;
            float kx = draggingBase ? knobX : x;
            float ky = draggingBase ? knobY : y;
            __instance.ring(x, y, r, fixed ? 0x65E6F2 : 0xF4B85C, fixed ? 0.28f : 0.42f);
            __instance.ring(kx, ky, r * 0.22f, 0xA6F4FA, 0.72f);
            // Compact touch controls at the bottom-right of the board.
            __instance.text((leftHalf ? "左半屏" : "右半屏") + (fixed ? " · 固定" : " · 跟随"), x, y - r - 22.0f, 13.0f, fixed ? 0xA6F4FA : 0xF4B85C, 220.0f);
            b.setColor(old);
        }
    }

    /** Keyboard alternatives: F9 toggles; F10 cycles size; F11 switches fixed/dynamic; F12+drag repositions. */
    @SpirePatch2(clz = survivors.Survivors.class, method = "held", paramtypez = {int.class})
    public static class RemapKeys {
        @SpirePrefixPatch
        public static SpireReturn<Boolean> prefix(Object[] __args) {
            load();
            int key = ((Integer)__args[0]).intValue();
            if (key == 29 || key == 21) return Gdx.input.isKeyPressed(moveLeft) ? SpireReturn.Return(Boolean.TRUE) : SpireReturn.Continue();
            if (key == 32 || key == 22) return Gdx.input.isKeyPressed(moveRight) ? SpireReturn.Return(Boolean.TRUE) : SpireReturn.Continue();
            if (key == 47 || key == 20) return Gdx.input.isKeyPressed(moveUp) ? SpireReturn.Return(Boolean.TRUE) : SpireReturn.Continue();
            if (key == 51 || key == 19) return Gdx.input.isKeyPressed(moveDown) ? SpireReturn.Return(Boolean.TRUE) : SpireReturn.Continue();
            return SpireReturn.Continue();
        }
    }

    @SpirePatch(clz = survivors.Survivors.Wave.class, method = "input", paramtypez = {})
    public static class SetupKeys {
        @SpirePostfixPatch
        public static void postfix() {
            if (Gdx.input.isKeyJustPressed(120)) { enabled = !enabled; save(); }
            if (Gdx.input.isKeyJustPressed(121)) { radius = radius >= 150.0f ? 85.0f : radius + 30.0f; save(); }
            if (Gdx.input.isKeyJustPressed(122)) { fixed = !fixed; draggingBase = false; save(); }
            if (Gdx.input.isKeyPressed(123) && touchDown()) {
                baseX = MathUtils.clamp(screenX(), radius, 1600.0f-radius);
                baseY = MathUtils.clamp(screenY(), radius, 900.0f-radius);
                fixed = true;
                save();
            }
        }
    }

    private static final class TouchInputState {
        static double x;
        static double y;
    }
}
