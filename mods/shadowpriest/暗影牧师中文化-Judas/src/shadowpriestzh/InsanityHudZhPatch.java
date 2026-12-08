package shadowpriestzh;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;
import shadowpriest.ShadowPriestMod;
import shadowpriest.mechanics.InsanityState;
import shadowpriest.relics.VoidformRelic;

/**
 * The Insanity bar under the energy orb builds its label inline inside
 * renderInsanityBar, so the whole bar is redrawn with a Chinese label and the
 * original method is skipped. The drawing values mirror the parent mod.
 */
public final class InsanityHudZhPatch {

    private InsanityHudZhPatch() {
    }

    @SpirePatch2(clz = ShadowPriestMod.class, method = "renderInsanityBar", paramtypez = {SpriteBatch.class})
    public static class ZhInsanityBar {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(Object[] __args) {
            if (!StringsZhPatch.chinese() || __args == null || __args.length < 1
                    || !(__args[0] instanceof SpriteBatch)) {
                return SpireReturn.Continue();
            }
            SpriteBatch sb = (SpriteBatch) __args[0];
            VoidformRelic relic = VoidformRelic.current();
            if (relic == null || AbstractDungeon.currMapNode == null || AbstractDungeon.getCurrRoom() == null
                    || AbstractDungeon.getCurrRoom().phase != AbstractRoom.RoomPhase.COMBAT) {
                return SpireReturn.Continue();
            }
            EnergyPanel orb = AbstractDungeon.overlayMenu.energyPanel;
            if (orb == null || orb.isHidden || AbstractDungeon.isScreenUp) {
                return SpireReturn.Continue();
            }
            float s = Settings.scale;
            float w = 172.0f * s;
            float h = 14.0f * s;
            float x = orb.current_x - w / 2.0f;
            float y = orb.current_y - 112.0f * s;
            float oldColor = sb.getPackedColor();
            sb.setColor(new Color(0.31f, 0.21f, 0.43f, 1.0f));
            sb.draw(ImageMaster.WHITE_SQUARE_IMG, x - 2.0f * s, y - 2.0f * s, w + 4.0f * s, h + 4.0f * s);
            sb.setColor(new Color(0.09f, 0.06f, 0.14f, 0.95f));
            sb.draw(ImageMaster.WHITE_SQUARE_IMG, x, y, w, h);
            boolean active = relic.state.active();
            sb.setColor(active ? Color.MAGENTA : new Color(0.52f, 0.25f, 0.85f, 1.0f));
            sb.draw(ImageMaster.WHITE_SQUARE_IMG, x, y,
                    w * (active ? 1.0f : (float) relic.state.amount() / 100.0f), h);
            FontHelper.renderFontCentered(sb, FontHelper.tipBodyFont, label(relic.state),
                    orb.current_x, y + 30.0f * s, Color.WHITE, 0.8f);
            sb.setColor(oldColor);
            return SpireReturn.Return(null);
        }
    }

    private static String label(InsanityState state) {
        if (state.surrendered()) {
            return "\u5df2\u6295\u964d";
        }
        if (state.recovering()) {
            return "\u51b7\u5374\u4e2d";
        }
        if (state.active()) {
            return "\u865a\u7a7a\u5f62\u6001";
        }
        if (state.ready()) {
            return "\u865a\u7a7a\u5f62\u6001\u5c31\u7eea";
        }
        return "\u75af\u72c2 " + state.amount() + " / 100";
    }
}
