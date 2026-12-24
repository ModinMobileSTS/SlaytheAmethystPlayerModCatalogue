package HighlightPath.mobile;

import HighlightPath.HighlightPathInitializer;
import HighlightPath.patches.RightClickMapNodePatch;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireConfig;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.helpers.input.InputHelper;
import com.megacrit.cardcrawl.map.Legend;
import com.megacrit.cardcrawl.map.MapRoomNode;
import com.megacrit.cardcrawl.screens.DungeonMapScreen;

import java.io.IOException;

/**
 * 触屏适配：用圆形标记按钮替代原版“鼠标右键标记”。
 * - 默认位置：地图图例面板左侧、与图例图标列（精英/休息/商人等）垂直居中对齐。
 * - 点按按钮：进入/退出标记模式（按钮中心出现白点表示已开启）。
 * - 标记模式下点击地图节点：切换该节点的路径高亮标记。
 * - 长按按钮并拖动：移动按钮位置，松手后保存（按屏幕比例存储，跨设备生效）。
 */
public class MobileMarkButtonPatch {
    public static boolean markModeActive = false;

    private static final float BUTTON_RADIUS = 50.0f;
    private static final float DRAG_START_TIME = 0.25f;
    private static final float DRAG_START_DIST = 24.0f;

    // 持久化位置（0..1 比例），-1 表示未保存
    private static float savedPosX = -1.0f;
    private static float savedPosY = -1.0f;
    private static boolean configLoaded = false;

    // 拖动中的实时位置（-1 表示未在拖动）
    private static float liveX = -1.0f;
    private static float liveY = -1.0f;

    // 按压/拖动状态
    private static boolean buttonPressed = false;
    private static boolean buttonDragging = false;
    private static float pressTimer = 0.0f;
    private static float pressStartX = 0.0f;
    private static float pressStartY = 0.0f;
    private static float grabOffsetX = 0.0f;
    private static float grabOffsetY = 0.0f;

    private static void ensureConfigLoaded() {
        if (configLoaded) {
            return;
        }
        configLoaded = true;
        try {
            SpireConfig cfg = new SpireConfig("HighlightPathMobile", "HighlightPathMobileConfig");
            cfg.load();
            if (cfg.has("buttonX") && cfg.has("buttonY")) {
                savedPosX = cfg.getFloat("buttonX");
                savedPosY = cfg.getFloat("buttonY");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void savePosition(float x, float y) {
        savedPosX = clamp01(x / (float) Settings.WIDTH);
        savedPosY = clamp01(y / (float) Settings.HEIGHT);
        try {
            SpireConfig cfg = new SpireConfig("HighlightPathMobile", "HighlightPathMobileConfig");
            cfg.setFloat("buttonX", savedPosX);
            cfg.setFloat("buttonY", savedPosY);
            cfg.save();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static float clamp01(float v) {
        if (v < 0.0f) {
            return 0.0f;
        }
        if (v > 1.0f) {
            return 1.0f;
        }
        return v;
    }

    public static float buttonX() {
        if (liveX >= 0.0f) {
            return liveX;
        }
        ensureConfigLoaded();
        if (savedPosX >= 0.0f) {
            return savedPosX * Settings.WIDTH;
        }
        // 默认：图例面板左边缘再往左一段距离，与图标列大致对齐
        return Legend.X - 330.0f * Settings.xScale;
    }

    public static float buttonY() {
        if (liveY >= 0.0f) {
            return liveY;
        }
        ensureConfigLoaded();
        if (savedPosY >= 0.0f) {
            return savedPosY * Settings.HEIGHT;
        }
        // 默认：图例图标列（6 行图标）的垂直中点
        return Legend.Y - 50.0f * Settings.yScale;
    }

    private static boolean isPointInButton(int mx, int my) {
        float dx = (float) mx - buttonX();
        float dy = (float) my - buttonY();
        float r = BUTTON_RADIUS * Settings.scale;
        return dx * dx + dy * dy <= r * r;
    }

    /** 处理按钮点按（切换标记模式）与长按拖动（移动按钮位置）。 */
    @SpirePatch2(clz = DungeonMapScreen.class, method = "update", paramtypez = {})
    public static class UpdatePatch {
        @SpirePrefixPatch
        public static void prefix(DungeonMapScreen __instance) {
            if (AbstractDungeon.screen != AbstractDungeon.CurrentScreen.MAP) {
                if (buttonPressed) {
                    buttonPressed = false;
                    buttonDragging = false;
                    liveX = -1.0f;
                    liveY = -1.0f;
                }
                return;
            }
            float r = BUTTON_RADIUS * Settings.scale;

            if (InputHelper.justClickedLeft && isPointInButton(InputHelper.mX, InputHelper.mY)) {
                buttonPressed = true;
                buttonDragging = false;
                pressTimer = 0.0f;
                pressStartX = InputHelper.mX;
                pressStartY = InputHelper.mY;
                grabOffsetX = buttonX() - InputHelper.mX;
                grabOffsetY = buttonY() - InputHelper.mY;
                InputHelper.justClickedLeft = false;
            }

            if (buttonPressed) {
                if (InputHelper.justReleasedClickLeft) {
                    boolean wasDragging = buttonDragging;
                    buttonPressed = false;
                    buttonDragging = false;
                    InputHelper.justReleasedClickLeft = false;
                    if (wasDragging) {
                        savePosition(liveX, liveY);
                        System.out.println("HighlightPath: 按钮已移动到 (" + (int) liveX + "," + (int) liveY + ")");
                    } else {
                        markModeActive = !markModeActive;
                        System.out.println("HighlightPath: 标记模式 " + (markModeActive ? "开启" : "关闭"));
                    }
                    liveX = -1.0f;
                    liveY = -1.0f;
                } else {
                    pressTimer += Gdx.graphics.getDeltaTime();
                    if (!buttonDragging) {
                        float dx = InputHelper.mX - pressStartX;
                        float dy = InputHelper.mY - pressStartY;
                        float dist2 = DRAG_START_DIST * DRAG_START_DIST * Settings.scale * Settings.scale;
                        if (pressTimer > DRAG_START_TIME || dx * dx + dy * dy > dist2) {
                            buttonDragging = true;
                        }
                    }
                    if (buttonDragging) {
                        float nx = InputHelper.mX + grabOffsetX;
                        float ny = InputHelper.mY + grabOffsetY;
                        float minX = r + 4.0f;
                        float maxX = Settings.WIDTH - r - 4.0f;
                        float minY = r + 4.0f;
                        float maxY = Settings.HEIGHT - r - 4.0f;
                        if (nx < minX) {
                            nx = minX;
                        } else if (nx > maxX) {
                            nx = maxX;
                        }
                        if (ny < minY) {
                            ny = minY;
                        } else if (ny > maxY) {
                            ny = maxY;
                        }
                        liveX = nx;
                        liveY = ny;
                    }
                }
            }
        }
    }

    /** 标记模式下，点击节点切换标记，并吞掉选择逻辑。 */
    @SpirePatch2(clz = MapRoomNode.class, method = "update", paramtypez = {})
    public static class NodeUpdatePatch {
        @SpirePrefixPatch
        public static void prefix(MapRoomNode __instance) {
            if (!markModeActive) {
                return;
            }
            if (AbstractDungeon.screen != AbstractDungeon.CurrentScreen.MAP) {
                return;
            }
            if (__instance.hb == null || !__instance.hb.hovered) {
                return;
            }
            if (InputHelper.justClickedLeft) {
                boolean highlighted = RightClickMapNodePatch.HighlightedField.isHighlighted.get(__instance);
                RightClickMapNodePatch.HighlightedField.isHighlighted.set(__instance, !highlighted);
                InputHelper.justClickedLeft = false;
                System.out.println("HighlightPath: 标记节点 (" + __instance.x + "," + __instance.y + ") -> " + (!highlighted ? "标记" : "取消标记"));
            }
            // 防止标记模式下释放手指时触发“进入该节点”。
            if (AbstractDungeon.dungeonMapScreen.clicked) {
                AbstractDungeon.dungeonMapScreen.clicked = false;
            }
        }
    }

    /** 打开地图时重置标记模式与按压状态，避免状态残留。 */
    @SpirePatch2(clz = DungeonMapScreen.class, method = "open", paramtypez = { boolean.class })
    public static class OpenPatch {
        @SpirePostfixPatch
        public static void postfix(DungeonMapScreen __instance, boolean doScrollingAnimation) {
            markModeActive = false;
            buttonPressed = false;
            buttonDragging = false;
            liveX = -1.0f;
            liveY = -1.0f;
        }
    }

    /** 在地图界面绘制圆形标记按钮。 */
    @SpirePatch2(clz = DungeonMapScreen.class, method = "render", paramtypez = { SpriteBatch.class })
    public static class RenderPatch {
        @SpirePostfixPatch
        public static void postfix(DungeonMapScreen __instance, SpriteBatch sb) {
            if (AbstractDungeon.screen != AbstractDungeon.CurrentScreen.MAP) {
                return;
            }
            drawButton(sb);
        }
    }

    private static void drawButton(SpriteBatch sb) {
        Color highlight = HighlightPathInitializer.highlightColorObject;
        if (highlight == null) {
            highlight = Color.MAGENTA;
        }

        float r = BUTTON_RADIUS * Settings.scale;
        float cx = buttonX();
        float cy = buttonY();

        // 深色底盘，提高对比度
        drawDisc(sb, cx, cy, r, new Color(0.0f, 0.0f, 0.0f, 0.60f));
        // 白色圆环（未开启时轻微呼吸，开启时常亮）
        float pulse = 0.85f + 0.15f * ((float) Math.cos(System.currentTimeMillis() / 450.0) * 0.5f + 0.5f);
        float ringAlpha = markModeActive ? 1.0f : pulse;
        drawDisc(sb, cx, cy, r, new Color(1.0f, 1.0f, 1.0f, ringAlpha));
        drawDisc(sb, cx, cy, r * 0.72f, new Color(0.05f, 0.05f, 0.08f, 0.96f));
        // 中心圆点 = 模组当前高亮颜色
        drawDisc(sb, cx, cy, r * 0.46f, new Color(highlight.r, highlight.g, highlight.b, 1.0f));
        if (markModeActive) {
            drawDisc(sb, cx, cy, r * 0.22f, new Color(1.0f, 1.0f, 1.0f, 1.0f));
        }
        sb.setColor(Color.WHITE);
    }

    private static void drawDisc(SpriteBatch sb, float cx, float cy, float radius, Color color) {
        sb.setColor(color);
        sb.draw(ImageMaster.MAP_CIRCLE_5, cx - radius, cy - radius, radius, radius, radius * 2.0f, radius * 2.0f, 1.0f, 1.0f, 0.0f, 0, 0, 192, 192, false, false);
    }
}
