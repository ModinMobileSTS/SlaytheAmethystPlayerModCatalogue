package ironcladboosterpackmod.zhs;

/**
 * Marker class for the Simplified Chinese localization patch of
 * The Ironclad Booster Pack.
 *
 * <p>The parent mod ({@code IroncladBoosterPackMod}) already resolves its strings dynamically:
 * it loads {@code ironcladboosterpackmod/localization/eng/*.json} first and then, whenever the
 * game language is not English, loads the same file names from
 * {@code ironcladboosterpackmod/localization/<lang>/}. Only the English files ship with the
 * parent JAR, so this patch provides the missing {@code zhs} resource files at the exact same
 * virtual paths (they are visible to {@code Gdx.files.internal} because ModTheSpire puts every
 * mod JAR on the classpath).</p>
 *
 * <p>No bytecode patch is required for that, so this class only documents the constant that
 * ModTheSpire resolves from {@code Settings.language} for Simplified Chinese.</p>
 */
public final class ZhsLocalization {

    /** Value of {@code Settings.language.name().toLowerCase()} for Simplified Chinese. */
    public static final String LANGUAGE = "zhs";

    private ZhsLocalization() {
    }
}
