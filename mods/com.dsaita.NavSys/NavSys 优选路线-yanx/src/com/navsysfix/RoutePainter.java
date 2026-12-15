package com.navsysfix;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.dsaita.NavSys.NavSysMod;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.map.MapEdge;
import com.megacrit.cardcrawl.map.MapRoomNode;

import java.util.ArrayList;
import java.util.List;

/** Route selection only. Actual drawing stays inside the game's map draw calls. */
public final class RoutePainter {
    private static List<MapRoomNode> safePath;
    private static List<MapRoomNode> aggroPath;
    private static MapRoomNode lastNode;
    private static int lastAct = -1;
    private static int lastSignature = Integer.MIN_VALUE;
    private static boolean dirty = true;
    private static boolean failureLogged;
    private static int mapRenderDepth;
    private static boolean iconLogged;
    private static boolean edgeLogged;

    private RoutePainter() { }

    public static void invalidate() { dirty = true; }

    public static void beginMapFrame() {
        ++mapRenderDepth;
        refresh();
    }

    public static void endMapFrame() {
        mapRenderDepth = Math.max(0, mapRenderDepth - 1);
    }

    /** Kept for the parent callback; deliberately submits no geometry or icons. */
    public static void paint(NavSysMod mod, SpriteBatch sb) { refresh(); }

    private static void refresh() {
        try {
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
        } catch (Throwable t) {
            if (!failureLogged) {
                failureLogged = true;
                log("route refresh failed: " + t);
            }
        }
    }

    /** Only sets batch colour. The instrumented original call draws the overlay. */
    public static boolean beginTint(MapRoomNode node, SpriteBatch sb, Texture texture) {
        if (mapRenderDepth <= 0 || AbstractDungeon.screen != AbstractDungeon.CurrentScreen.MAP
                || node == null || node.taken || node.getRoom() == null
                || texture != node.getRoom().getMapImg()) return false;
        Color color = nodeColor(node);
        float alpha = Math.max(0, Math.min(100, NavSysConfigPanel.tintPercent)) / 100.0f;
        if (color == null || alpha <= 0.0f) return false;
        // Keep the original node fade while using the configured route colour.
        sb.setColor(color.r, color.g, color.b, alpha * sb.getColor().a);
        if (!iconLogged) {
            iconLogged = true;
            log("inline icon tint active; no deferred geometry");
        }
        return true;
    }

    /** Runs after MapEdge's own setColor and before its existing MapDot draws. */
    public static void tintEdge(MapEdge edge, SpriteBatch sb) {
        if (mapRenderDepth <= 0 || edge == null || edge.taken
                || AbstractDungeon.screen != AbstractDungeon.CurrentScreen.MAP) return;
        Color color = null;
        if (NavSysConfigPanel.showSafeRoute && containsEdge(safePath, edge)) color = safeColor();
        else if (NavSysConfigPanel.showAggroRoute && containsEdge(aggroPath, edge)) color = aggroColor();
        if (color == null) return;
        sb.setColor(color.r, color.g, color.b, 0.70f);
        if (!edgeLogged) {
            edgeLogged = true;
            log("inline route edges active; using original map dots");
        }
    }

    private static Color nodeColor(MapRoomNode node) {
        if (NavSysConfigPanel.showSafeRoute && safePath != null && safePath.contains(node)) return safeColor();
        if (NavSysConfigPanel.showAggroRoute && aggroPath != null && aggroPath.contains(node)) return aggroColor();
        return null;
    }

    private static boolean containsEdge(List<MapRoomNode> path, MapEdge edge) {
        if (path == null) return false;
        for (int i = 0; i + 1 < path.size(); i++) {
            MapRoomNode a = path.get(i), b = path.get(i + 1);
            if (a != null && b != null && a.x == edge.srcX && a.y == edge.srcY
                    && b.x == edge.dstX && b.y == edge.dstY) return true;
        }
        return false;
    }

    public static Color safeColor() {
        return new Color(NavSysConfigPanel.safeR / 255.0f, NavSysConfigPanel.safeG / 255.0f,
                NavSysConfigPanel.safeB / 255.0f, 1.0f);
    }

    public static Color aggroColor() {
        return new Color(NavSysConfigPanel.aggroR / 255.0f, NavSysConfigPanel.aggroG / 255.0f,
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
        log("act=" + act + " floor=" + AbstractDungeon.floorNum
                + " current=" + (current == null ? "null" : current.x + "," + current.y)
                + " safe=" + describe(safePath, RouteScoring.Kind.SAFE)
                + " aggro=" + describe(aggroPath, RouteScoring.Kind.AGGRESSIVE)
                + " hp=" + Math.round(RouteWeights.hpRatio() * 100.0f)
                + " gold=" + RouteWeights.gold());
    }

    private static String describe(List<MapRoomNode> path, RouteScoring.Kind kind) {
        return path == null ? "none" : path.size() + "@" + Math.round(RouteScoring.lastScore(kind));
    }

    private static int signature() {
        int signature = (AbstractDungeon.floorNum * 31 + AbstractDungeon.actNum) * 31;
        ArrayList<ArrayList<MapRoomNode>> map = AbstractDungeon.map;
        int walked = 0;
        if (map != null) {
            for (ArrayList<MapRoomNode> row : map) {
                if (row == null) continue;
                for (MapRoomNode node : row) {
                    if (node == null || !node.taken) continue;
                    ++walked;
                    signature = signature * 31 + node.y * 16 + node.x;
                }
            }
        }
        signature = signature * 31 + walked;
        return signature * 31 + RouteWeights.configVersion();
    }

    private static void log(String message) {
        try { basemod.BaseMod.logger.info("NavSysFix: " + message); }
        catch (Throwable ignored) { }
    }
}
