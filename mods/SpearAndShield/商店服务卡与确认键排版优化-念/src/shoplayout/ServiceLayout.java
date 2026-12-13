package shoplayout;

import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.Hitbox;
import com.megacrit.cardcrawl.helpers.MathHelper;
import com.megacrit.cardcrawl.shop.ShopScreen;
import spearAndShield.patches.FuseCardPatch.ShopScreenPatch;
import spearAndShield.patches.FuseCardPatch.ShopScreenPurgeFieldsPatch;

/**
 * Shared layout for the two shop "service cards": the vanilla card-removal service
 * and the mod's card-fusion service.
 *
 * Both cards are kept at the same size on one row in the right column of the shop,
 * with equal spacing, and are lifted above the touch confirm button in the
 * bottom-right corner so that none of the three overlap.
 *
 * All tunables are expressed in the game's 1920x1080 design space and are
 * intentionally non-final so they can be adjusted from the dev console.
 */
public final class ServiceLayout {
    /** Left edge of the service row (design units): right of the relic/potion column. */
    public static float leftEdge = 1380.0f;
    /** Distance between the right edge of the row and the screen edge. */
    public static float rightMargin = 30.0f;
    /** Space between the two service cards. */
    public static float gap = 56.0f;
    /** Vertical center of the service row (design units, relative to the settled rug). */
    public static float centerY = 403.0f;
    /** How much a card grows while hovered/touched. */
    public static float hoverGrow = 1.08f;
    /** Touch hitbox size relative to the drawn card size. */
    public static float hitboxGrow = 1.06f;

    private ServiceLayout() {
    }

    /** Drawn width and height of one service card, in screen pixels. */
    public static float cardSize() {
        float left = leftEdge * Settings.xScale;
        float right = (float) Settings.WIDTH - rightMargin * Settings.xScale;
        float middle = gap * Settings.scale;
        return 0.5f * (right - left - middle);
    }

    public static float hoverCardSize() {
        return cardSize() * hoverGrow;
    }

    /** Vertical offset of the shop rug once it finished sliding in. */
    public static float rugBase() {
        return (float) Settings.HEIGHT * 0.5f - 540.0f * Settings.yScale;
    }

    /** Vertical center of both service cards while the rug is still sliding. */
    public static float centerYPx(float rugY) {
        return rugY + centerY * Settings.yScale - rugBase();
    }

    /** Center of the left service card (card-removal service). */
    public static float purgeX() {
        return leftEdge * Settings.xScale + cardSize() * 0.5f;
    }

    /** Center of the right service card (card-fusion service). */
    public static float fuseX() {
        return (float) Settings.WIDTH - rightMargin * Settings.xScale - cardSize() * 0.5f;
    }

    /** Value for ShopScreen#purgeCardScale (absolute scale of the 512px texture). */
    public static float purgeScale(boolean hovered) {
        return (hovered ? hoverCardSize() : cardSize()) / 512.0f;
    }

    /** Value for the fusion service scale (multiplier applied on top of Settings.scale). */
    public static float fuseScale(boolean hovered) {
        return (hovered ? hoverCardSize() : cardSize()) / (512.0f * Settings.scale);
    }

    /** Keeps the fusion service card in the right slot with the same size as the removal service. */
    public static void applyFusionLayout(ShopScreen screen, float rugY) {
        float x = fuseX();
        float y = centerYPx(rugY);
        ShopScreenPatch.fuseCardX.set(screen, Float.valueOf(x));
        ShopScreenPurgeFieldsPatch.purgeCardX.set(screen, Float.valueOf(purgeX()));
        ShopScreenPurgeFieldsPatch.purgeCardY.set(screen, Float.valueOf(y));
        ShopScreenPurgeFieldsPatch.purgeCardScale.set(screen, Float.valueOf(purgeScale(false)));
        boolean hovered = ShopScreenPatch.fuseHovered.get(screen).booleanValue();
        float target = fuseScale(hovered);
        float current = ShopLayoutFields.fuseScale.get(screen).floatValue();
        current = current <= 0.0f ? target : MathHelper.cardScaleLerpSnap(current, target);
        ShopLayoutFields.fuseScale.set(screen, Float.valueOf(current));
        ShopScreenPatch.fuseCardScale.set(screen, Float.valueOf(current));
        Hitbox hb = ShopScreenPatch.fuseHb.get(screen);
        float size = cardSize() * hitboxGrow;
        hb.resize(size, size);
        hb.move(x, y);
    }
}
