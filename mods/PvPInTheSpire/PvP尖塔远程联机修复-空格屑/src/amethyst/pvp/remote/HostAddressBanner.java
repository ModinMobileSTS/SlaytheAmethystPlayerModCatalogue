package amethyst.pvp.remote;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import pvp_in_the_spire.helpers.FontLibrary;
import pvp_in_the_spire.screens.Buttons.MultiServerButton;
import pvp_in_the_spire.ui.LocalConnectPage;

/**
 * Shows the host's own "ip:port" while the direct-IP room is open.
 *
 * <p>The mod fills the address into the IP field and then switches to the lobby configuration page
 * in the same frame ({@code MultiServerButton.prepareConnectTool} calls {@code connectOk(true)}
 * immediately), so the host ends up on the character/configuration page without ever seeing which
 * address the friends have to type. This banner keeps the address on screen until the match starts.
 */
public class HostAddressBanner {

    private static final Color BACKDROP_COLOR = new Color(0.05f, 0.06f, 0.09f, 0.82f);
    private static final Color ADDRESS_COLOR = new Color(1.0f, 0.86f, 0.35f, 1.0f);
    private static final Color HINT_COLOR = new Color(0.9f, 0.94f, 1.0f, 1.0f);
    private static final Color TIP_COLOR = new Color(0.72f, 0.79f, 0.9f, 1.0f);

    @SpirePatch2(clz = MultiServerButton.class, method = "prepareConnectTool", paramtypez = {int.class})
    public static class RememberHostAddress {

        @SpirePostfixPatch
        public static void postfix(MultiServerButton __instance, int idPort) {
            try {
                RemoteSupport.setHostAddress(RemoteSupport.buildHostAddress(idPort));
            } catch (Throwable t) {
                RemoteSupport.log("remembering the host address failed: " + t);
            }
        }
    }

    @SpirePatch2(clz = LocalConnectPage.class, method = "render",
            paramtypez = {SpriteBatch.class})
    public static class DrawHostAddress {

        @SpirePostfixPatch
        public static void postfix(LocalConnectPage __instance, SpriteBatch sb) {
            try {
                if (__instance == null || __instance.configPage == null || sb == null) {
                    return;
                }
                String address = RemoteSupport.getHostAddress();
                if (address == null || address.isEmpty()) {
                    return;
                }
                drawBanner(sb, address);
            } catch (Throwable t) {
                RemoteSupport.log("drawing the host address failed: " + t);
            }
        }
    }

    private static void drawBanner(SpriteBatch sb, String address) {
        BitmapFont titleFont = FontLibrary.getFontWithSize(26);
        BitmapFont hintFont = FontLibrary.getFontWithSize(18);
        if (titleFont == null || hintFont == null) {
            return;
        }
        String line1 = "房间地址：" + address;
        String line2 = "让好友在『远程联机』页输入此地址后点 connect";
        String line3 = "不在同一局域网时需端口映射或虚拟局域网";

        float width1 = FontHelper.getWidth(titleFont, line1, 1.0f);
        float width2 = FontHelper.getWidth(hintFont, line2, 1.0f);
        float width3 = FontHelper.getWidth(hintFont, line3, 1.0f);
        float widest = Math.max(width1, Math.max(width2, width3));
        if (widest <= 0.0f) {
            return;
        }
        float limit = (float) Settings.WIDTH * 0.88f;
        float scale = widest > limit ? limit / widest : 1.0f;

        float centerX = (float) Settings.WIDTH / 2.0f;
        float backdropWidth = Math.min((float) Settings.WIDTH * 0.92f,
                widest * scale + 0.04f * (float) Settings.WIDTH);
        float backdropBottom = (float) Settings.HEIGHT * 0.892f;
        float backdropTop = (float) Settings.HEIGHT * 0.988f;

        sb.setColor(BACKDROP_COLOR);
        sb.draw(ImageMaster.WHITE_SQUARE_IMG, centerX - backdropWidth / 2.0f, backdropBottom,
                backdropWidth, backdropTop - backdropBottom);
        sb.setColor(Color.WHITE);

        FontHelper.renderFontCentered(sb, titleFont, line1, centerX,
                (float) Settings.HEIGHT * 0.962f, ADDRESS_COLOR, scale);
        FontHelper.renderFontCentered(sb, hintFont, line2, centerX,
                (float) Settings.HEIGHT * 0.930f, HINT_COLOR, scale);
        FontHelper.renderFontCentered(sb, hintFont, line3, centerX,
                (float) Settings.HEIGHT * 0.906f, TIP_COLOR, scale);
    }
}
