package orisonhint;

import basemod.ReflectionHacks;
import basemod.abstracts.AbstractCardModifier;
import basemod.helpers.CardModifierManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.TipHelper;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import orison.core.abstracts.AbstractOrison;

/**
 * Draws a dedicated hint panel next to the hovered / held hand card in combat,
 * listing every attached Orison with its name, full effect text and remaining
 * uses.
 *
 * The panel layout (texts and measured heights) is cached and only rebuilt when
 * the hovered card or its orisons change, or after a short refresh interval, so
 * the per-frame cost stays negligible on mobile.
 */
public final class OrisonHintRenderer {

    private static final Logger logger = LogManager.getLogger(OrisonHintRenderer.class);

    /** how long a measured layout may be reused before it is rebuilt */
    private static final long LAYOUT_REFRESH_MS = 250L;

    private static boolean ready = false;
    private static ReflectionHacks.RStaticMethod renderTipBox;
    private static float cardTipPad;
    private static float boxEdgeH;
    private static float boxW;
    private static float bodyTextWidth;
    private static float tipDescLineSpacing;

    // cached layout of the currently hovered card
    private static AbstractCard cachedCard = null;
    private static int cachedCount = -1;
    private static long cachedSignature = 0L;
    private static long cachedAt = 0L;
    private static String[] cachedTitles = new String[0];
    private static String[] cachedBodies = new String[0];
    private static float[] cachedHeights = new float[0];
    private static float cachedTotalHeight = 0.0f;
    private static long lastWarnedSignature = -1L;

    // reused scratch list so the render path does not allocate every frame
    private static final ArrayList<AbstractOrison> scratch = new ArrayList<AbstractOrison>();

    private OrisonHintRenderer() {
    }

    private static void init() {
        if (ready) {
            return;
        }
        try {
            renderTipBox = ReflectionHacks.privateStaticMethod(TipHelper.class, "renderTipBox",
                    float.class, float.class, SpriteBatch.class, String.class, String.class);
            cardTipPad = ((Float) ReflectionHacks.getPrivateStatic(TipHelper.class, "CARD_TIP_PAD")).floatValue();
            boxEdgeH = ((Float) ReflectionHacks.getPrivateStatic(TipHelper.class, "BOX_EDGE_H")).floatValue();
            boxW = ((Float) ReflectionHacks.getPrivateStatic(TipHelper.class, "BOX_W")).floatValue();
            bodyTextWidth = ((Float) ReflectionHacks.getPrivateStatic(TipHelper.class, "BODY_TEXT_WIDTH")).floatValue();
            tipDescLineSpacing = ((Float) ReflectionHacks.getPrivateStatic(TipHelper.class, "TIP_DESC_LINE_SPACING")).floatValue();
            ready = true;
        } catch (Throwable t) {
            logger.error("[OrisonHint] failed to read TipHelper internals", t);
        }
    }

    private static AbstractRoom currentRoom() {
        if (AbstractDungeon.currMapNode == null) {
            return null;
        }
        try {
            return AbstractDungeon.getCurrRoom();
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * @return the hand card the player is currently hovering / dragging, or null if
     *         no hand card should show the panel right now.
     */
    public static AbstractCard getHoveredHandCard() {
        AbstractPlayer p = AbstractDungeon.player;
        if (p == null || p.hand == null) {
            return null;
        }
        AbstractRoom room = currentRoom();
        if (room == null || room.phase != AbstractRoom.RoomPhase.COMBAT) {
            return null;
        }
        if (AbstractDungeon.isScreenUp || Settings.hideCards) {
            return null;
        }
        AbstractCard c = p.hoveredCard;
        if (c == null || !p.hand.contains(c)) {
            return null;
        }
        return c;
    }

    public static boolean hasOrison(AbstractCard card) {
        if (card == null) {
            return false;
        }
        ArrayList<AbstractCardModifier> mods = CardModifierManager.modifiers(card);
        if (mods == null) {
            return false;
        }
        for (AbstractCardModifier mod : mods) {
            if (mod instanceof AbstractOrison) {
                return true;
            }
        }
        return false;
    }

    private static void collectOrisons(AbstractCard card, List<AbstractOrison> out) {
        out.clear();
        if (card == null) {
            return;
        }
        ArrayList<AbstractCardModifier> mods = CardModifierManager.modifiers(card);
        if (mods == null) {
            return;
        }
        for (AbstractCardModifier mod : mods) {
            if (mod instanceof AbstractOrison) {
                out.add((AbstractOrison) mod);
            }
        }
    }

    /**
     * True when this card is handled by the custom panel and therefore the vanilla
     * tooltip for it should be suppressed to avoid duplicates.
     */
    public static boolean shouldUseOwnPanel(AbstractCard card) {
        if (card == null) {
            return false;
        }
        if (card != getHoveredHandCard()) {
            return false;
        }
        return hasOrison(card);
    }

    private static long signature(List<AbstractOrison> orisons) {
        long sig = 1125899906842597L;
        for (int i = 0; i < orisons.size(); i++) {
            String title = null;
            try {
                title = orisons.get(i).getTitle();
            } catch (Throwable ignored) {
                // treated as a failed entry below
            }
            sig = 31L * sig + (title == null ? 0 : title.hashCode());
        }
        return sig;
    }

    private static void updateLayout(AbstractCard card, List<AbstractOrison> orisons) {
        int count = orisons.size();
        long sig = signature(orisons);
        long now = System.currentTimeMillis();
        if (card == cachedCard && count == cachedCount && sig == cachedSignature
                && now - cachedAt < LAYOUT_REFRESH_MS) {
            return;
        }
        cachedCard = card;
        cachedCount = count;
        cachedSignature = sig;
        cachedAt = now;
        if (cachedTitles.length != count) {
            cachedTitles = new String[count];
            cachedBodies = new String[count];
            cachedHeights = new float[count];
        }
        float total = 0.0f;
        boolean failed = false;
        for (int i = 0; i < count; i++) {
            String title = null;
            String body = null;
            float h = 0.0f;
            try {
                AbstractOrison orison = orisons.get(i);
                title = orison.getTitle();
                if (title == null) {
                    title = "";
                }
                body = orison.getTotalDescription();
                if (body == null) {
                    body = "";
                }
                h = -FontHelper.getSmartHeight(FontHelper.tipHeaderFont, title, bodyTextWidth,
                        tipDescLineSpacing)
                        - FontHelper.getSmartHeight(FontHelper.tipBodyFont, body, bodyTextWidth,
                                tipDescLineSpacing)
                        - 7.0f * Settings.scale;
            } catch (Throwable t) {
                // one broken orison must not hide the others
                failed = true;
                title = null;
                body = null;
                h = 0.0f;
            }
            cachedTitles[i] = title;
            cachedBodies[i] = body;
            cachedHeights[i] = h;
            if (title != null) {
                total += h + boxEdgeH * 3.15f;
            }
        }
        cachedTotalHeight = total;
        if (failed && lastWarnedSignature != sig) {
            lastWarnedSignature = sig;
            logger.warn("[OrisonHint] skipped an orison whose hint text could not be built");
        }
    }

    public static void render(SpriteBatch sb) {
        if (sb == null) {
            return;
        }
        AbstractCard card = getHoveredHandCard();
        if (card == null) {
            return;
        }
        if (!hasOrison(card)) {
            return;
        }
        if (!ready) {
            init();
        }
        if (!ready) {
            return;
        }
        try {
            collectOrisons(card, scratch);
            if (scratch.isEmpty()) {
                return;
            }
            updateLayout(card, scratch);
            if (cachedCount <= 0 || cachedTotalHeight <= 0.0f) {
                return;
            }

            // anchor the panel to the left of the card, falling back to the right side
            // when there is not enough room on the left
            float x = card.current_x - AbstractCard.IMG_WIDTH / 2.0f - cardTipPad - boxW;
            if (x < 16.0f * Settings.scale) {
                x = card.current_x + AbstractCard.IMG_WIDTH / 2.0f + cardTipPad;
            }
            float y = card.current_y + AbstractCard.IMG_HEIGHT / 2.0f - boxEdgeH;

            float minY = 40.0f * Settings.scale;
            if (y - cachedTotalHeight < minY) {
                y = minY + cachedTotalHeight;
            }
            float maxY = Settings.HEIGHT - 60.0f * Settings.scale;
            if (y > maxY) {
                y = maxY;
            }
            if (x + boxW > Settings.WIDTH - 8.0f * Settings.scale) {
                x = Settings.WIDTH - 8.0f * Settings.scale - boxW;
            }
            if (x < 8.0f * Settings.scale) {
                x = 8.0f * Settings.scale;
            }

            sb.setColor(Color.WHITE);
            for (int i = 0; i < cachedCount; i++) {
                if (cachedTitles[i] == null) {
                    continue;
                }
                ReflectionHacks.setPrivateStatic(TipHelper.class, "textHeight", Float.valueOf(cachedHeights[i]));
                renderTipBox.invoke(new Object[] { Float.valueOf(x), Float.valueOf(y), sb, cachedTitles[i],
                        cachedBodies[i] });
                y -= cachedHeights[i] + boxEdgeH * 3.15f;
            }
            sb.setColor(Color.WHITE);
        } catch (Throwable t) {
            logger.error("[OrisonHint] failed to render the orison hint panel", t);
        }
    }
}
