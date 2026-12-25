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
 */
public final class OrisonHintRenderer {

    private static final Logger logger = LogManager.getLogger(OrisonHintRenderer.class);

    private static boolean ready = false;
    private static ReflectionHacks.RStaticMethod renderTipBox;
    private static float cardTipPad;
    private static float boxEdgeH;
    private static float boxW;
    private static float bodyTextWidth;
    private static float tipDescLineSpacing;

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

    public static List<AbstractOrison> getOrisons(AbstractCard card) {
        List<AbstractOrison> result = new ArrayList<AbstractOrison>();
        if (card == null) {
            return result;
        }
        ArrayList<AbstractCardModifier> mods = CardModifierManager.modifiers(card);
        if (mods == null) {
            return result;
        }
        for (AbstractCardModifier mod : mods) {
            if (mod instanceof AbstractOrison) {
                result.add((AbstractOrison) mod);
            }
        }
        return result;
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
        return !getOrisons(card).isEmpty();
    }

    public static void render(SpriteBatch sb) {
        if (sb == null) {
            return;
        }
        AbstractCard card = getHoveredHandCard();
        if (card == null) {
            return;
        }
        List<AbstractOrison> orisons = getOrisons(card);
        if (orisons.isEmpty()) {
            return;
        }
        if (!ready) {
            init();
        }
        if (!ready) {
            return;
        }
        try {
            int count = orisons.size();
            String[] titles = new String[count];
            String[] bodies = new String[count];
            float[] heights = new float[count];
            float totalHeight = 0.0f;
            for (int i = 0; i < count; i++) {
                AbstractOrison orison = orisons.get(i);
                String title = orison.getTitle();
                String body = orison.getTotalDescription();
                if (title == null) {
                    title = "";
                }
                if (body == null) {
                    body = "";
                }
                titles[i] = title;
                bodies[i] = body;
                float h = -FontHelper.getSmartHeight(FontHelper.tipHeaderFont, TipHelper.capitalize(title),
                        bodyTextWidth, tipDescLineSpacing)
                        - FontHelper.getSmartHeight(FontHelper.tipBodyFont, body, bodyTextWidth,
                                tipDescLineSpacing)
                        - 7.0f * Settings.scale;
                heights[i] = h;
                totalHeight += h + boxEdgeH * 3.15f;
            }

            // anchor the panel to the left of the card, falling back to the right side
            // when there is not enough room on the left
            float x = card.current_x - AbstractCard.IMG_WIDTH / 2.0f - cardTipPad - boxW;
            if (x < 16.0f * Settings.scale) {
                x = card.current_x + AbstractCard.IMG_WIDTH / 2.0f + cardTipPad;
            }
            float y = card.current_y + AbstractCard.IMG_HEIGHT / 2.0f - boxEdgeH;

            float minY = 40.0f * Settings.scale;
            if (y - totalHeight < minY) {
                y = minY + totalHeight;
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
            for (int i = 0; i < count; i++) {
                ReflectionHacks.setPrivateStatic(TipHelper.class, "textHeight", Float.valueOf(heights[i]));
                renderTipBox.invoke(new Object[] { Float.valueOf(x), Float.valueOf(y), sb, titles[i], bodies[i] });
                y -= heights[i] + boxEdgeH * 3.15f;
            }
            sb.setColor(Color.WHITE);
        } catch (Throwable t) {
            logger.error("[OrisonHint] failed to render the orison hint panel", t);
        }
    }
}
