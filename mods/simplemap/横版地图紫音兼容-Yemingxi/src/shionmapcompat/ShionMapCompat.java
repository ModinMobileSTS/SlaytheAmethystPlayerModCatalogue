package shionmapcompat;

import basemod.ReflectionHacks;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.evacipated.cardcrawl.modthespire.lib.SpireField;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.map.DungeonMap;
import com.megacrit.cardcrawl.map.MapEdge;
import com.megacrit.cardcrawl.map.MapRoomNode;
import com.megacrit.cardcrawl.screens.DungeonMapScreen;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import simplemap.SimpleMap;
import simplemap.patch.ShrinkMap;

/**
 * Shared logic for the Simple Map x Shion (VUPShionMod) map compatibility patch.
 *
 * <p>Shion replaces the dungeon map with its own projected map screen. Its connection lines are
 * {@code ShionMapEdge} instances whose position, length and rotation are copied from SpireFields
 * that Shion fills in an insert patch inside the vanilla {@code MapEdge} constructor. Simple Map
 * inserts code much earlier in that same constructor and returns from it, so Shion never captures
 * that data and every line ends up with zero length (invisible). The geometry is captured here in a
 * prefix instead, which always runs before any inserted code.</p>
 *
 * <p>Shion draws the boss icon (and its hitbox) at a fixed vertical position of the scrolling map
 * which the horizontal layout removes, so the icon is redrawn at the horizontal boss position used
 * by Simple Map.</p>
 */
@SpireInitializer
public class ShionMapCompat {
    public static final Logger logger = LogManager.getLogger("ShionMapCompat");

    /** ModTheSpire mod id of VUPShionMod (case sensitive, as written in its ModTheSpire.json). */
    private static final String SHION_MOD_ID = "VUPShionMod";
    private static final String SHION_MAP_CLASS = "VUPShionMod.ui.Map.ShionDungeonMap";
    private static final String SHION_SPECIAL_UI_CLASS = "VUPShionMod.patches.ShionMainMenuSpecialUIPatches";
    private static final String SHION_EDGE_FIELDS_CLASS = "VUPShionMod.patches.MapPatches$AddFields";
    private static final String SHION_EDGE_CLASS = "VUPShionMod.ui.Map.ShionMapEdge";

    private static final float BOSS_ICON_SIZE = 512.0f;
    private static final float BOSS_EDGE_LENGTH = 164.0f;

    private static boolean initialized = false;
    private static boolean shionPresent = false;
    private static Method isSpecialUiMethod = null;
    private static Class<?> shionMapClass = null;

    private static boolean edgeFieldsReady = false;
    private static boolean edgeFieldsFailed = false;
    private static boolean edgeCaptureLogged = false;
    private static boolean edgeRepairLogged = false;
    private static boolean edgeLineFieldsReady = false;
    private static Field edgeLineX = null;
    private static Field edgeLineY = null;
    private static Field edgeLineLength = null;
    private static Field edgeLineAngle = null;
    private static Field shionMapProjMatField = null;
    private static Matrix4 originalMapProjMat = null;
    private static boolean projectionFailed = false;
    private static boolean projectionAppliedLogged = false;
    private static SpireField<Float> edgeX = null;
    private static SpireField<Float> edgeY = null;
    private static SpireField<Float> edgeLength = null;
    private static SpireField<Float> edgeRotation = null;
    private static SpireField<Boolean> edgeIsBoss = null;

    public static void initialize() {
        logger.info("[ShionMapCompat] loaded: Simple Map horizontal map compatibility for the Shion map UI.");
        init();
    }

    private static synchronized void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        ClassLoader loader = ShionMapCompat.class.getClassLoader();
        try {
            // Load without initializing: Shion's map classes build FrameBuffers in their static
            // initializers and must only be initialized by the game itself.
            Class<?> specialUi = Class.forName(SHION_SPECIAL_UI_CLASS, false, loader);
            isSpecialUiMethod = specialUi.getMethod("isSpecialUI");
        } catch (Throwable t) {
            isSpecialUiMethod = null;
        }
        try {
            shionMapClass = Class.forName(SHION_MAP_CLASS, false, loader);
        } catch (Throwable t) {
            shionMapClass = null;
        }
        shionPresent = isSpecialUiMethod != null && shionMapClass != null;
        if (shionPresent) {
            logger.info("[ShionMapCompat] " + SHION_MOD_ID + " detected, Shion map compatibility enabled.");
        } else {
            logger.info("[ShionMapCompat] " + SHION_MOD_ID + " not installed (or incompatible), compat stays idle.");
        }
    }

    /** True while Shion's own (non vanilla) map/UI skin is active. */
    public static boolean isShionUiActive() {
        init();
        if (!shionPresent || isSpecialUiMethod == null) {
            return false;
        }
        try {
            Object result = isSpecialUiMethod.invoke(null);
            return result instanceof Boolean && ((Boolean) result).booleanValue();
        } catch (Throwable t) {
            return false;
        }
    }

    /** True when the given map instance is Shion's custom dungeon map. */
    public static boolean isShionMap(DungeonMap map) {
        if (map == null) {
            return false;
        }
        init();
        if (!shionPresent) {
            return false;
        }
        if (shionMapClass != null) {
            return shionMapClass.isInstance(map);
        }
        return SHION_MAP_CLASS.equals(map.getClass().getName());
    }

    /**
     * Recomputes the edge geometry Shion expects and stores it on the Shion side. Called from a
     * prefix on the vanilla {@code MapEdge} constructor so it also runs when another mod (Simple
     * Map) returns from that constructor early.
     */
    public static void captureEdgeData(MapEdge edge, int srcX, int srcY, float srcOffsetX, float srcOffsetY,
                                       int dstX, int dstY, float dstOffsetX, float dstOffsetY, boolean isBoss) {
        if (edge == null || !isShionUiActive() || !ensureEdgeFields()) {
            return;
        }
        try {
            // Same math as MapEdge's own constructor (see com.megacrit.cardcrawl.map.MapEdge),
            // using the map space coordinates Shion renders its projected map in.
            float spaceX = edgeSpaceX();
            float tmpSX = (float) srcX * spaceX + MapRoomNode.OFFSET_X + srcOffsetX;
            float tmpSY = (float) srcY * Settings.MAP_DST_Y + srcOffsetY;
            float tmpDX = (float) dstX * spaceX + MapRoomNode.OFFSET_X + dstOffsetX;
            float tmpDY = (float) dstY * Settings.MAP_DST_Y + dstOffsetY;
            if (isBoss && SimpleMap.shrinkMap) {
                // In the horizontal layout the map is drawn flat, so the boss edge points at the
                // boss icon drawn on the right side of the screen.
                tmpDX = ShrinkMap.BOSS_X;
                tmpDY = ShrinkMap.BOSS_Y;
            }
            float length = Vector2.dst(tmpSX, tmpSY, tmpDX, tmpDY);
            float rotation = new Vector2(tmpSX - tmpDX, tmpSY - tmpDY).nor().angle() + 90.0f;
            edgeX.set(edge, Float.valueOf(tmpSX));
            edgeY.set(edge, Float.valueOf(tmpSY));
            edgeLength.set(edge, Float.valueOf(length));
            edgeRotation.set(edge, Float.valueOf(rotation));
            edgeIsBoss.set(edge, Boolean.valueOf(isBoss));
            if (!edgeCaptureLogged) {
                edgeCaptureLogged = true;
                logger.info("[ShionMapCompat] captured Shion edge geometry, first edge length=" + length);
            }
        } catch (Throwable t) {
            edgeFieldsFailed = true;
            edgeFieldsReady = false;
            logger.warn("[ShionMapCompat] could not write Shion edge data: " + t);
        }
    }

    private static synchronized boolean ensureEdgeFields() {
        if (edgeFieldsReady) {
            return true;
        }
        if (edgeFieldsFailed) {
            return false;
        }
        try {
            Class<?> addFields = Class.forName(SHION_EDGE_FIELDS_CLASS);
            edgeX = getSpireField(addFields, "current_X");
            edgeY = getSpireField(addFields, "current_y");
            edgeLength = getSpireField(addFields, "length");
            edgeRotation = getSpireField(addFields, "rotation");
            edgeIsBoss = getSpireField(addFields, "isBoss");
            if (edgeX == null || edgeY == null || edgeLength == null || edgeRotation == null || edgeIsBoss == null) {
                edgeFieldsFailed = true;
                return false;
            }
            edgeFieldsReady = true;
        } catch (Throwable t) {
            edgeFieldsFailed = true;
            logger.warn("[ShionMapCompat] could not read Shion edge fields: " + t);
        }
        return edgeFieldsReady;
    }

    @SuppressWarnings("unchecked")
    private static <T> SpireField<T> getSpireField(Class<?> owner, String name) throws Exception {
        Field field = owner.getField(name);
        field.setAccessible(true);
        Object value = field.get(null);
        return value instanceof SpireField ? (SpireField<T>) value : null;
    }

    /**
     * Recomputes the geometry of Shion's own line objects from the finished map. Shion copies that
     * geometry out of the vanilla edge constructor, which Simple Map leaves early, so the lines can
     * still be zero length even when the construction time capture was missed.
     */
    public static void repairEdgeGeometry(DungeonMapScreen screen) {
        if (screen == null || !isShionUiActive() || !isShionMap(screen.map)) {
            return;
        }
        ArrayList rows = mapRows();
        if (rows == null) {
            return;
        }
        int repaired = 0;
        for (Object rowObject : rows) {
            if (!(rowObject instanceof ArrayList)) {
                continue;
            }
            for (Object nodeObject : (ArrayList<?>) rowObject) {
                if (!(nodeObject instanceof MapRoomNode)) {
                    continue;
                }
                MapRoomNode node = (MapRoomNode) nodeObject;
                if (!node.hasEdges()) {
                    continue;
                }
                for (MapEdge edge : node.getEdges()) {
                    if (edge == null || !SHION_EDGE_CLASS.equals(edge.getClass().getName())) {
                        continue;
                    }
                    if (recomputeEdgeGeometry(edge, node)) {
                        repaired++;
                    }
                }
            }
        }
        if (repaired > 0 && !edgeRepairLogged) {
            edgeRepairLogged = true;
            logger.info("[ShionMapCompat] repaired the geometry of " + repaired + " Shion map edges.");
        }
    }

    private static boolean recomputeEdgeGeometry(MapEdge edge, MapRoomNode src) {
        if (!ensureShionEdgeLineFields()) {
            return false;
        }
        try {
            float spaceX = edgeSpaceX();
            float tmpSX = (float) src.x * spaceX + MapRoomNode.OFFSET_X + src.offsetX;
            float tmpSY = (float) src.y * Settings.MAP_DST_Y + src.offsetY;
            MapRoomNode dst = findNode(edge.dstX, edge.dstY);
            float tmpDX;
            float tmpDY;
            float length;
            if (dst != null) {
                tmpDX = (float) dst.x * spaceX + MapRoomNode.OFFSET_X + dst.offsetX;
                tmpDY = (float) dst.y * Settings.MAP_DST_Y + dst.offsetY;
                length = Vector2.dst(tmpSX, tmpSY, tmpDX, tmpDY);
            } else if (SimpleMap.shrinkMap) {
                // No node with that position: the edge leads to the boss room, which sits at the
                // boss icon on the right side of the horizontal map.
                tmpDX = ShrinkMap.BOSS_X;
                tmpDY = ShrinkMap.BOSS_Y;
                float distance = Vector2.dst(tmpSX, tmpSY, tmpDX, tmpDY);
                length = Math.max(0.0f, distance - BOSS_ICON_SIZE * 0.5f * shrunkScale());
            } else {
                // Vanilla vertical layout: Shion draws the boss edge as a fixed length stub.
                tmpDX = (float) edge.dstX * spaceX + MapRoomNode.OFFSET_X;
                tmpDY = (float) edge.dstY * Settings.MAP_DST_Y;
                length = BOSS_EDGE_LENGTH * Settings.scale;
            }
            float rotation = new Vector2(tmpSX - tmpDX, tmpSY - tmpDY).nor().angle() + 90.0f;
            edgeLineX.setFloat(edge, tmpSX);
            edgeLineY.setFloat(edge, tmpSY);
            edgeLineLength.setFloat(edge, length);
            edgeLineAngle.setFloat(edge, rotation);
            return true;
        } catch (Throwable t) {
            edgeLineFieldsReady = false;
            logger.warn("[ShionMapCompat] could not repair Shion edge geometry: " + t);
            return false;
        }
    }

    private static ArrayList mapRows() {
        AbstractDungeon dungeon = CardCrawlGame.dungeon;
        if (dungeon == null) {
            return null;
        }
        return dungeon.getMap();
    }

    private static MapRoomNode findNode(int x, int y) {
        ArrayList rows = mapRows();
        if (rows == null) {
            return null;
        }
        for (Object rowObject : rows) {
            if (!(rowObject instanceof ArrayList)) {
                continue;
            }
            for (Object nodeObject : (ArrayList<?>) rowObject) {
                if (!(nodeObject instanceof MapRoomNode)) {
                    continue;
                }
                MapRoomNode node = (MapRoomNode) nodeObject;
                if (node.x == x && node.y == y) {
                    return node;
                }
            }
        }
        return null;
    }

    private static synchronized boolean ensureShionEdgeLineFields() {
        if (edgeLineFieldsReady) {
            return true;
        }
        if (!shionPresent) {
            return false;
        }
        try {
            Class<?> edgeClass = Class.forName(SHION_EDGE_CLASS, false, ShionMapCompat.class.getClassLoader());
            edgeLineX = edgeClass.getField("x");
            edgeLineY = edgeClass.getField("y");
            edgeLineLength = edgeClass.getField("length");
            edgeLineAngle = edgeClass.getField("angle");
            edgeLineFieldsReady = true;
        } catch (Throwable t) {
            logger.warn("[ShionMapCompat] could not read Shion edge geometry fields: " + t);
        }
        return edgeLineFieldsReady;
    }

    /** Horizontal spacing between two map columns, same value the vanilla edge uses. */
    private static float edgeSpaceX() {
        return Settings.isMobile ? 140.8f * Settings.xScale : 128.0f * Settings.xScale;
    }

    /**
     * Shion renders the dungeon map through a perspective matrix that is narrow at the top and wide
     * at the bottom, so the lowest rows of the horizontal layout can end up outside of the screen.
     * While the horizontal layout is active, the map is drawn with the plain screen projection
     * instead, which matches Simple Map's rectangular layout.
     */
    public static void applyFlatMapProjection(DungeonMapScreen screen, SpriteBatch sb) {
        if (screen == null || sb == null || !isShionUiActive() || !isShionMap(screen.map)) {
            return;
        }
        if (shionMapProjMatField == null) {
            if (projectionFailed) {
                return;
            }
            try {
                shionMapProjMatField = Class.forName(SHION_MAP_CLASS, false, ShionMapCompat.class.getClassLoader())
                        .getField("mapProjMat");
            } catch (Throwable t) {
                projectionFailed = true;
                logger.warn("[ShionMapCompat] could not read Shion's map projection: " + t);
                return;
            }
        }
        try {
            Object value = shionMapProjMatField.get(null);
            if (!(value instanceof Matrix4)) {
                return;
            }
            // Mutate in place: Shion keeps reading the same Matrix4 instance.
            Matrix4 projection = (Matrix4) value;
            if (originalMapProjMat == null) {
                originalMapProjMat = new Matrix4(projection);
            }
            if (SimpleMap.shrinkMap) {
                projection.set(sb.getProjectionMatrix());
                if (!projectionAppliedLogged) {
                    projectionAppliedLogged = true;
                    logger.info("[ShionMapCompat] horizontal map layout uses a flat map projection.");
                }
            } else {
                projection.set(originalMapProjMat);
            }
        } catch (Throwable t) {
            projectionFailed = true;
            logger.warn("[ShionMapCompat] could not apply the flat map projection: " + t);
        }
    }

    /**
     * Draws the boss icon of Shion's map at the horizontal boss position used by Simple Map, since
     * Shion's own icon is placed at a vertical spot that the horizontal layout does not show.
     */
    public static void drawBossIconOverlay(DungeonMapScreen screen, SpriteBatch sb) {
        if (screen == null || sb == null) {
            return;
        }
        DungeonMap map = screen.map;
        if (map == null || !SimpleMap.shrinkMap || !isShionUiActive() || !isShionMap(map)) {
            return;
        }
        Color bossColor = bossColor(map);
        if (bossColor == null || bossColor.a <= 0.01f) {
            return;
        }
        Texture boss = DungeonMap.boss;
        Texture outline = DungeonMap.bossOutline;
        if (boss == null || outline == null) {
            return;
        }
        float size = BOSS_ICON_SIZE * shrunkScale();
        float x = ShrinkMap.BOSS_X - size / 2.0f;
        float y = ShrinkMap.BOSS_Y - size / 2.0f;
        sb.setColor(1.0f, 1.0f, 1.0f, bossColor.a);
        sb.draw(outline, x, y, size, size);
        sb.setColor(bossColor);
        sb.draw(boss, x, y, size, size);
        sb.setColor(Color.WHITE);
        // Keep the clickable area on the visible icon; Shion moves it to its own projected spot
        // during DungeonMap.update().
        positionBossHitbox(map);
    }

    private static Color bossColor(DungeonMap map) {
        try {
            Object value = ReflectionHacks.getPrivate(map, DungeonMap.class, "bossNodeColor");
            if (value instanceof Color) {
                return (Color) value;
            }
        } catch (Throwable ignored) {
            // fall back to a plain white icon below
        }
        return Color.WHITE.cpy();
    }

    /** Keeps the boss hitbox on the visible boss icon so the boss room stays clickable. */
    public static void positionBossHitbox(DungeonMap map) {
        if (map == null || map.bossHb == null || !SimpleMap.shrinkMap) {
            return;
        }
        float scale = shrunkScale();
        map.bossHb.resize(400.0f * scale, 360.0f * scale);
        map.bossHb.move(ShrinkMap.BOSS_X, ShrinkMap.BOSS_Y);
    }

    /**
     * Positions the boss hitbox and refreshes its hover state. Called right before the vanilla
     * boss room click check, because Shion moves the hitbox to its own projected position inside
     * {@code DungeonMap.update()}, which would otherwise make the icon unclickable.
     */
    public static void alignBossHitbox(DungeonMap map) {
        if (map == null || map.bossHb == null || !SimpleMap.shrinkMap) {
            return;
        }
        positionBossHitbox(map);
        map.bossHb.update();
    }

    /** Same scale factor Simple Map uses for its shrunken horizontal map. */
    public static float shrunkScale() {
        float horizontal = (float) Settings.WIDTH / 3000.0f;
        float vertical = (float) Settings.HEIGHT / 1500.0f;
        return Math.max(horizontal, vertical);
    }
}
