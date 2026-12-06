package amethyst.pvp.remote;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import pvp_in_the_spire.ui.DelayBox;

/**
 * Keeps the latency indicator of the parent mod recovering instead of escalating.
 *
 * <p>{@code DelayBox} pings the opponent every 500 ms. When a reply is missing it displays "time
 * since the last unanswered request" and, on every retry, increases {@code reSendGap} by 1500 ms
 * while also changing the request tag. A single lost reply therefore slows the ping down more and
 * more (2.5 s, 4 s, 5.5 s, ...), and because a late reply for an old tag is ignored the displayed
 * number climbs towards its red 10000 ms cap and stays there for the rest of the match.
 *
 * <p>Clamping the retry gap back to the original 2.5 s keeps the measurement meaningful: a single
 * lost packet costs one extra retry instead of permanently degrading the indicator.
 */
public final class DelayRetryPatch {

    private static final long NORMAL_GAP_MS = 2500L;
    private static final long MAX_GAP_MS = 3000L;

    private DelayRetryPatch() {
    }

    @SpirePatch2(clz = DelayBox.class, method = "render", paramtypez = {SpriteBatch.class})
    public static class RetryClamp {
        @SpirePostfixPatch
        public static void postfix(DelayBox __instance) {
            try {
                if (__instance != null && __instance.reSendGap > MAX_GAP_MS) {
                    __instance.reSendGap = NORMAL_GAP_MS;
                }
            } catch (Throwable ignored) {
                // never break the HUD because of the latency indicator
            }
        }
    }
}
