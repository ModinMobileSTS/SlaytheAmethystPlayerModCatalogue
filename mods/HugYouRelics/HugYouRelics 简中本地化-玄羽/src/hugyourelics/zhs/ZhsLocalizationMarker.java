package hugyourelics.zhs;

/**
 * Marker class for the Simplified Chinese (zhs) localization patch of HugYouRelics.
 *
 * <p>The patch itself ships no code changes: it only adds
 * {@code hugyourelics/localization/zhs/*.json} resources, which the parent mod
 * (hugyourelics.BasicMod#receiveEditStrings) loads automatically when the game
 * language is set to zhs. This class exists so the patch mod has a compiled class.</p>
 */
public class ZhsLocalizationMarker {
    /** Language folder provided by this patch. */
    public static final String LANGUAGE = "zhs";

    private ZhsLocalizationMarker() {
    }
}
