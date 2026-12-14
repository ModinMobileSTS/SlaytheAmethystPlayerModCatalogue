package mintmodelfix;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.esotericsoftware.spine.Skeleton;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.AbstractCreature;
import java.lang.reflect.Field;

/**
 * 读取 AbstractCreature 身上的骨架/贴图字段（每帧都会调用，缓存 Field 避免反复查找）。
 */
public final class SkinModelHelper {

    private static Field atlasField;
    private static Field skeletonField;
    private static boolean fieldsResolved = false;

    private SkinModelHelper() {
    }

    private static void resolveFields() {
        if (fieldsResolved) {
            return;
        }
        fieldsResolved = true;
        try {
            atlasField = AbstractCreature.class.getDeclaredField("atlas");
            atlasField.setAccessible(true);
        } catch (Throwable t) {
            atlasField = null;
        }
        try {
            skeletonField = AbstractCreature.class.getDeclaredField("skeleton");
            skeletonField.setAccessible(true);
        } catch (Throwable t) {
            skeletonField = null;
        }
    }

    public static TextureAtlas getAtlas(AbstractPlayer player) {
        resolveFields();
        if (atlasField == null || player == null) {
            return null;
        }
        try {
            return (TextureAtlas) atlasField.get(player);
        } catch (Throwable t) {
            return null;
        }
    }

    public static Skeleton getSkeleton(AbstractPlayer player) {
        resolveFields();
        if (skeletonField == null || player == null) {
            return null;
        }
        try {
            return (Skeleton) skeletonField.get(player);
        } catch (Throwable t) {
            return null;
        }
    }
}
