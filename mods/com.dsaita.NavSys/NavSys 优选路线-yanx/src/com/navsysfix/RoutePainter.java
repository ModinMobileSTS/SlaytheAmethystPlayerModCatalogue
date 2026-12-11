package com.navsysfix;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.dsaita.NavSys.NavSysMod;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.map.MapRoomNode;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.screens.DungeonMapScreen;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Paints the two routes: a thin line under the icons plus a dyed-paper tint on
 * the icons themselves.
 *
 * Tint: nothing is drawn *around* the icon (a bigger silhouette or an outline
 * ring can only look like a sticker hovering over the map, and because
 * MapRoomNode.oscillateColor changes this.scale every frame such a halo breathed
 * with the animation). The very same icon texture is drawn once more, on top of
 * itself, with the route colour at a partial alpha - a sheet of tinted rice paper
 * over the artwork. Because it is the same texture at the exact same transform as
 * MapRoomNode.render() uses, the colour follows every pixel edge and every pulse,
 * so it cannot drift, hover or lag.
 *
 * Line: the endpoints are computed from x/y here instead of taken from the node
 * hitboxes. NavSys' own drawEdges() uses hb.cX/hb.cY, but DungeonMapScreen only
 * updates the hitboxes of nodes that have outgoing edges (updateImage() skips
 * everything else), so the last node of a route - the one just below the boss -
 * still sits at its constructor position near (0,0). Its segment therefore ran
 * straight off to the corner of the map. The same formula the game uses for
 * hb.move() is used here instead, which also makes the line independent of any
 * other mod that repositions or hides map nodes.
 *
 * Colours are used exactly as configured - no grey blending.
 *
 * The route is recomputed when the player's floor changes, when a node is walked,
 * or when a weight slider moves; nodes already walked are not tinted, so the
 * colour never marks a floor the player has left.
 */
public final class RoutePainter {

    /** Map icons are drawn from a 128px source with the origin at its centre. */
    private static final float SRC = 128.0f;
    private static final float ICON_HALF = 64.0f;

    /** Route line: same width NavSys used, slightly stronger so it reads well. */
    private static final float LINE_WIDTH = 6.0f;
    private static final float LINE_ALPHA = 0.30f;

    private static Field nodeScale;

    /** MapRoomNode's private layout constants, read once. */
    private static boolean geometryTried;
    private static boolean geometryOk;
    private static float spacingX;
    private static float offsetX;
    private static float offsetY;

    private static List<MapRoomNode> safePath;
    private static List<MapRoomNode> aggroPath;
    private static MapRoomNode lastNode;
    private static int lastAct = -1;
    private static int lastSignature = Integer.MIN_VALUE;
    private static boolean dirty = true;
    private static boolean failureLogged;

    private RoutePainter() {
    }

    public static void invalidate() {
        dirty = true;
    }

    public static void paint(NavSysMod mod, SpriteBatch sb) {
        try {
            paintUnsafe(mod, sb);
        } catch (Throwable t) {
            // Drawing must never take the map screen down; report once instead.
            if (!failureLogged) {
                failureLogged = true;
                log("route painting failed: " + t);
            }
        }
    }

    private static void paintUnsafe(NavSysMod mod, SpriteBatch sb) {
        MapRoomNode current = AbstractDungeon.getCurrMapNode();
        int act = AbstractDungeon.actNum;
        int signature = signature();
        if (dirty || current != lastNode || act != lastAct || signature != lastSignature) {
            recompute(current, act);
            lastNode = current;
            lastAct = act;
            lastSignature = signature;
            dirty = false;
        }
        if (!geometry()) {
            // The layout constants could not be read, so neither the line nor the
            // tint could be placed on the icons exactly. Nothing is drawn rather
            // than drawing a misaligned copy over the map.
            return;
        }
        // Aggressive first so the safe tint sits on top where both routes meet.
        if (NavSysConfigPanel.showAggroRoute && aggroPath != null) {
            apply(mod, sb, aggroPath, aggroColor());
        }
        if (NavSysConfigPanel.showSafeRoute && safePath != null) {
            apply(mod, sb, safePath, safeColor());
        }
    }

    public static Color safeColor() {
        return new Color(NavSysConfigPanel.safeR / 255.0f,
                NavSysConfigPanel.safeG / 255.0f,
                NavSysConfigPanel.safeB / 255.0f, 1.0f);
    }

    public static Color aggroColor() {
        return new Color(NavSysConfigPanel.aggroR / 255.0f,
                NavSysConfigPanel.aggroG / 255.0f,
                NavSysConfigPanel.aggroB / 255.0f, 1.0f);
    }

    private static void recompute(MapRoomNode current, int act) {
        try {
            safePath = RouteScoring.bestRoute(RouteScoring.Kind.SAFE);
            aggroPath = RouteScoring.bestRoute(RouteScoring.Kind.AGGRESSIVE);
        } catch (Throwable t) {
            safePath = null;
            aggroPath = null;
            log("route search failed: " + t);
        }
        // One line per refresh: makes it obvious in the log whether a missing
        // line on the map came from "no route left to suggest" or from a drawing
        // problem.
        log("act=" + act + " floor=" + AbstractDungeon.floorNum
                + " firstRoomChosen=" + AbstractDungeon.firstRoomChosen
                + " current=" + (current == null ? "null" : (current.x + "," + current.y))
                + " start=" + startDescription()
                + " safe=" + describe(safePath, RouteScoring.Kind.SAFE)
                + " aggro=" + describe(aggroPath, RouteScoring.Kind.AGGRESSIVE)
                + " risk=" + RouteScoring.riskPercent(RouteScoring.Kind.SAFE)
                + "/" + RouteScoring.riskPercent(RouteScoring.Kind.AGGRESSIVE)
                + " hp=" + Math.round(RouteWeights.hpRatio() * 100.0f)
                + " gold=" + RouteWeights.gold());
    }

    private static String describe(List<MapRoomNode> path, RouteScoring.Kind kind) {
        return path == null ? "none" : (path.size() + "@" + Math.round(RouteScoring.lastScore(kind)));
    }

    /** Which node the suggestion starts from, for the log. */
    private static String startDescription() {
        MapRoomNode start = RouteEnumerator.startNode();
        if (start == null) {
            return "bottom-floor";
        }
        MapRoomNode current = AbstractDungeon.getCurrMapNode();
        return (start == current ? "current" : "walked") + "(" + start.x + "," + start.y + ")";
    }

    /**
     * A cheap fingerprint of the player's progress: floor, act, which nodes have
     * been walked, and every weight setting. Any change invalidates the cache.
     */
    private static int signature() {
        int signature = (AbstractDungeon.floorNum * 31 + AbstractDungeon.actNum) * 31;
        ArrayList<ArrayList<MapRoomNode>> map = AbstractDungeon.map;
        int walked = 0;
        if (map != null) {
            for (ArrayList<MapRoomNode> row : map) {
                if (row == null) {
                    continue;
                }
                for (MapRoomNode node : row) {
                    if (node == null || !node.taken) {
                        continue;
                    }
                    ++walked;
                    signature = signature * 31 + (node.y * 16 + node.x);
                }
            }
        }
        signature = signature * 31 + walked;
        // A slider move must repaint at once, so the weight settings are part of
        // the fingerprint as well.
        return signature * 31 + RouteWeights.configVersion();
    }

    private static void log(String message) {
        logText("NavSysFix: " + message);
    }

    private static void logText(String message) {
        try {
            basemod.BaseMod.logger.info(message);
        } catch (Throwable ignored) {
        }
    }

    private static void apply(NavSysMod mod, SpriteBatch sb, List<MapRoomNode> path, Color color) {
        if (path == null || path.size() < 2) {
            return;
        }
        // The line keeps every node of the route (it follows the map's own edges),
        // the tint only marks the floors that are still ahead.
        drawLine(mod, sb, path, color);
        tintNodes(sb, path, color);
    }

    /**
     * The route line, drawn with this patch's own geometry.
     *
     * ShapeRenderer and SpriteBatch cannot be used at the same time, so the batch
     * is stopped and restarted; the finally block guarantees the batch is running
     * again even if the renderer throws half way through.
     */
    private static void drawLine(NavSysMod mod, SpriteBatch sb, List<MapRoomNode> path, Color color) {
        ShapeRenderer renderer = Reflect.shapeRenderer(mod);
        if (renderer == null) {
            return;
        }
        boolean drawing = false;
        sb.end();
        try {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            renderer.setProjectionMatrix(sb.getProjectionMatrix());
            renderer.begin(ShapeRenderer.ShapeType.Filled);
            drawing = true;
            renderer.setColor(new Color(color.r, color.g, color.b, LINE_ALPHA));
            for (int i = 0; i + 1 < path.size(); i++) {
                MapRoomNode from = path.get(i);
                MapRoomNode to = path.get(i + 1);
                if (from == null || to == null) {
                    continue;
                }
                thickLine(renderer, centerX(from), centerY(from), centerX(to), centerY(to),
                        LINE_WIDTH * Settings.xScale);
            }
        } catch (Throwable t) {
            if (!failureLogged) {
                failureLogged = true;
                log("route line failed: " + t);
            }
        } finally {
            if (drawing && renderer.isDrawing()) {
                renderer.end();
            }
            sb.begin();
            sb.setColor(Color.WHITE);
        }
    }

    /** Two triangles per segment: a thick line without a line-width shader. */
    private static void thickLine(ShapeRenderer renderer, float x1, float y1, float x2, float y2,
                                  float thickness) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float length = (float) Math.sqrt(dx * dx + dy * dy);
        if (length <= 0.0f) {
            return;
        }
        float nx = -dy / length * thickness / 2.0f;
        float ny = dx / length * thickness / 2.0f;
        renderer.triangle(x1 + nx, y1 + ny, x1 - nx, y1 - ny, x2 + nx, y2 + ny);
        renderer.triangle(x1 - nx, y1 - ny, x2 - nx, y2 - ny, x2 + nx, y2 + ny);
    }

    private static void tintNodes(SpriteBatch sb, List<MapRoomNode> path, Color color) {
        float alpha = tintAlpha();
        if (alpha <= 0.01f) {
            return;
        }
        for (MapRoomNode node : path) {
            if (node == null || node.taken) {
                continue;
            }
            AbstractRoom room = node.getRoom();
            if (room == null) {
                continue;
            }
            Texture icon = room.getMapImg();
            if (icon == null) {
                continue;
            }
            tintIcon(sb, node, icon, color, alpha);
        }
        // Leave the batch in a neutral state for whatever renders next.
        sb.setColor(Color.WHITE);
    }

    /**
     * One extra draw of the node's own icon with the route colour.
     *
     * The transform is copied from MapRoomNode.render(): position from x/y plus
     * the node's own random offsets, origin in the middle of the 128px source,
     * scale = node scale * Settings.scale (*2 on mobile, as the game does).
     */
    private static void tintIcon(SpriteBatch sb, MapRoomNode node, Texture icon, Color color, float alpha) {
        float device = Settings.isMobile ? 2.0f : 1.0f;
        float scale = nodeScale(node) * Settings.scale * device;
        if (scale <= 0.01f) {
            return;
        }
        float x = centerX(node) - ICON_HALF;
        float y = centerY(node) - ICON_HALF;
        sb.setColor(color.r, color.g, color.b, alpha);
        sb.draw(icon, x, y, ICON_HALF, ICON_HALF, SRC, SRC, scale, scale,
                0.0f, 0, 0, 128, 128, false, false);
    }

    /** Where MapRoomNode.hb.move() would put the centre of this node. */
    private static float centerX(MapRoomNode node) {
        return node.x * spacingX + offsetX + node.offsetX;
    }

    private static float centerY(MapRoomNode node) {
        return node.y * Settings.MAP_DST_Y + offsetY + DungeonMapScreen.offsetY + node.offsetY;
    }

    /** Config value 0-100 -> 0.0-1.0; read every frame so the slider is live. */
    private static float tintAlpha() {
        int percent = NavSysConfigPanel.tintPercent;
        if (percent <= 0) {
            return 0.0f;
        }
        return Math.min(percent, 100) / 100.0f;
    }

    /** MapRoomNode.scale is private; it drives the drawn icon size. */
    private static float nodeScale(MapRoomNode node) {
        try {
            if (nodeScale == null) {
                nodeScale = MapRoomNode.class.getDeclaredField("scale");
                nodeScale.setAccessible(true);
            }
            float value = nodeScale.getFloat(node);
            return value > 0.05f ? value : 1.0f;
        } catch (Throwable t) {
            return 1.0f;
        }
    }

    private static boolean geometry() {
        if (geometryTried) {
            return geometryOk;
        }
        geometryTried = true;
        try {
            spacingX = staticFloat("SPACING_X");
            offsetX = staticFloat("OFFSET_X");
            offsetY = staticFloat("OFFSET_Y");
            geometryOk = spacingX != 0.0f;
        } catch (Throwable t) {
            geometryOk = false;
        }
        return geometryOk;
    }

    private static float staticFloat(String name) throws ReflectiveOperationException {
        Field f = MapRoomNode.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.getFloat(null);
    }
}
