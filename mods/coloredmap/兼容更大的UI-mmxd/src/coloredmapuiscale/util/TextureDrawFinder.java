package coloredmapuiscale.util;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.LineFinder;
import com.evacipated.cardcrawl.modthespire.lib.Matcher;
import com.evacipated.cardcrawl.modthespire.patcher.PatchingException;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import java.util.ArrayList;
import java.util.List;
import javassist.CannotCompileException;
import javassist.CtBehavior;
import javassist.expr.ExprEditor;
import javassist.expr.MethodCall;

/**
 * Locates the {@code SpriteBatch.draw(...)} calls that render a room icon, anchored on the
 * {@link AbstractRoom} texture getter that feeds them.
 *
 * <p>Vanilla {@code MapRoomNode.render} contains the icon drawing code twice: once for the desktop
 * layout ({@code if (!Settings.isMobile)}) and once for the enlarged mobile layout ({@code else}).
 * Both branches are present in the bytecode, so the getter anchor finds the draw call in both of
 * them, unlike a fixed {@code SpriteBatch.draw} index.
 *
 * <p>ModTheSpire rethrows a {@code PatchingException} raised by a locator, which aborts startup, so
 * the anchor search is not allowed to be the only way out: if the semantic scan finds nothing (game
 * or mod update changed the method structure) this falls back to the old "nth draw call" ordering,
 * which reproduces the original mod's behaviour plus the mobile branch instead of blocking launch.
 */
public final class TextureDrawFinder {
    private TextureDrawFinder() {
    }

    /**
     * @param fallbackStartIndex index of the first {@code SpriteBatch.draw} call to use when the
     *                           semantic scan fails; the next call is used as the second location
     */
    public static int[] find(CtBehavior method, String textureGetter, int fallbackStartIndex, String description) throws CannotCompileException, PatchingException {
        int[] semantic = afterTextureGetter(method, textureGetter);
        if (semantic.length > 0) {
            return semantic;
        }

        int[] ordered = drawCallLines(method);
        int second = fallbackStartIndex + 1;
        if (ordered.length > second) {
            System.out.println("[coloredmap-uiscale] Semantic insert location for " + description
                    + " not found; falling back to SpriteBatch.draw #" + fallbackStartIndex + " and #" + second);
            return new int[] {ordered[fallbackStartIndex], ordered[second]};
        }

        throw new PatchingException(method, "Could not locate the room icon draw for " + description);
    }

    private static int[] afterTextureGetter(CtBehavior method, final String textureGetter) throws CannotCompileException {
        final List<Integer> lines = new ArrayList<Integer>();
        method.instrument(new ExprEditor() {
            private boolean waitingForDraw = false;

            @Override
            public void edit(MethodCall call) {
                if (AbstractRoom.class.getName().equals(call.getClassName()) && textureGetter.equals(call.getMethodName())) {
                    this.waitingForDraw = true;
                    return;
                }
                if (this.waitingForDraw && SpriteBatch.class.getName().equals(call.getClassName()) && "draw".equals(call.getMethodName())) {
                    lines.add(Integer.valueOf(call.getLineNumber()));
                }
                this.waitingForDraw = false;
            }
        });
        return toArray(lines);
    }

    private static int[] drawCallLines(CtBehavior method) throws CannotCompileException {
        try {
            return LineFinder.findAllInOrder(method, new Matcher.MethodCallMatcher(SpriteBatch.class, "draw"));
        } catch (PatchingException e) {
            return new int[0];
        }
    }

    private static int[] toArray(List<Integer> lines) {
        int[] result = new int[lines.size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = lines.get(i).intValue();
        }
        return result;
    }
}
