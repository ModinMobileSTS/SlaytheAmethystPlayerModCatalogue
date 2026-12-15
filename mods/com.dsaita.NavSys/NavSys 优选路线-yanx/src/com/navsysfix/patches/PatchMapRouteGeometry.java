package com.navsysfix.patches;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.*;
import com.megacrit.cardcrawl.map.MapRoomNode;
import com.megacrit.cardcrawl.map.MapEdge;
import com.megacrit.cardcrawl.screens.DungeonMapScreen;
import com.navsysfix.RoutePainter;
import javassist.CannotCompileException;
import javassist.expr.ExprEditor;
import javassist.expr.MethodCall;

/** Draw in place, with the original call's exact arguments and active map state. */
public final class PatchMapRouteGeometry {
    @SpirePatch2(clz = DungeonMapScreen.class, method = "render", paramtypez = {SpriteBatch.class})
    public static class Frame {
        @SpirePrefixPatch
        public static void before() { RoutePainter.beginMapFrame(); }
        @SpirePostfixPatch
        public static void after() { RoutePainter.endMapFrame(); }
    }

    @SpirePatch2(clz = MapRoomNode.class, method = "render", paramtypez = {SpriteBatch.class})
    public static class Icon {
        @SpireInstrumentPatch
        public static ExprEditor instrument() {
            return new ExprEditor() {
                @Override
                public void edit(MethodCall call) throws CannotCompileException {
                    if (call.getClassName().equals(SpriteBatch.class.getName())
                            && call.getMethodName().equals("draw")
                            && call.getSignature().equals("(Lcom/badlogic/gdx/graphics/Texture;FFFFFFFFFIIIIZZ)V")) {
                        call.replace("{ $proceed($$); float routeOldColor = $0.getPackedColor(); try { if (com.navsysfix.RoutePainter.beginTint(this, $0, $1)) { $proceed($$); } } finally { $0.setColor(routeOldColor); } }");
                    }
                }
            };
        }
    }

    @SpirePatch2(clz = MapEdge.class, method = "render", paramtypez = {SpriteBatch.class})
    public static class Edge {
        @SpireInstrumentPatch
        public static ExprEditor instrument() {
            return new ExprEditor() {
                @Override
                public void edit(MethodCall call) throws CannotCompileException {
                    if (call.getClassName().equals(SpriteBatch.class.getName())
                            && call.getMethodName().equals("setColor")
                            && call.getSignature().equals("(Lcom/badlogic/gdx/graphics/Color;)V")) {
                        call.replace("{ $proceed($$); com.navsysfix.RoutePainter.tintEdge(this, $0); }");
                    }
                }
            };
        }
    }
}
