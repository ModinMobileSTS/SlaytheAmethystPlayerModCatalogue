package mintmodelfix;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.MathUtils;
import com.esotericsoftware.spine.AnimationState;
import com.esotericsoftware.spine.Skeleton;
import com.esotericsoftware.spine.SkeletonData;
import com.evacipated.cardcrawl.modthespire.lib.SpireField;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.characters.Defect;
import com.megacrit.cardcrawl.characters.Ironclad;
import com.megacrit.cardcrawl.characters.TheSilent;
import com.megacrit.cardcrawl.characters.Watcher;
import com.megacrit.cardcrawl.core.AbstractCreature;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 保证对局里用的是 mint 皮肤模型。
 *
 * Together in Spire（内置的 Skindex 皮肤系统）会在进入对局后自动套用每个角色的默认
 * “Base”皮肤，而其骨架路径正是原版角色的 images/characters/&lt;角色&gt;/idle/skeleton.*，
 * 于是 mint 皮肤 mod 在角色构造函数里加载好的皮肤骨架会被换回原版骨架，
 * 对局中就只看到原版模型。
 *
 * 这里在每一帧检查玩家骨架：一旦发现被换成了原版骨架（Spine 3.4.02），就把 mint 皮肤
 * 的骨架重新加载回来；如果玩家主动选择了别的 Skindex 皮肤，则不干扰。
 */
public final class MintModelEnforcer {

    private static final Logger LOGGER = LogManager.getLogger("MintModelFix");

    /** 原版四个角色的 idle 骨架版本。 */
    private static final String VANILLA_SPINE_VERSION = "3.4.02";
    private static final float ANIMATION_SCALE = 2.0f;

    private static final Map<AbstractPlayer, TextureAtlas> APPLIED =
            Collections.synchronizedMap(new WeakHashMap<AbstractPlayer, TextureAtlas>());

    private static Method loadAnimationMethod;
    private static boolean loadAnimationResolved = false;

    private static Field skindexSkinField;
    private static Method skindexGetIdMethod;
    private static Method skindexGetDefaultSkinMethod;
    private static boolean skindexResolved = false;

    private MintModelEnforcer() {
    }

    /** 每帧在 AbstractPlayer.update 之后调用；没有需要处理时开销极小。 */
    public static void ensure(AbstractPlayer player) {
        if (player == null || !MintModelConfig.isModelEnabled()) {
            return;
        }

        String atlasPath;
        String jsonPath;
        if (player instanceof Ironclad) {
            atlasPath = "imagesIronclad/ironcladmod/skeleton.atlas";
            jsonPath = "imagesIronclad/ironcladmod/skeleton.json";
        } else if (player instanceof TheSilent) {
            atlasPath = "imagesSilent/silentmod/skelenton.atlas";
            jsonPath = "imagesSilent/silentmod/skelenton.json";
        } else if (player instanceof Defect) {
            atlasPath = "imagesDefect/defectmod/skeleton.atlas";
            jsonPath = "imagesDefect/defectmod/skeleton.json";
        } else if (player instanceof Watcher) {
            atlasPath = "imagesWatcher/watchermod/skeleton.atlas";
            jsonPath = "imagesWatcher/watchermod/skeleton.json";
        } else {
            return;
        }

        TextureAtlas current = SkinModelHelper.getAtlas(player);
        if (current != null && current == APPLIED.get(player)) {
            // 还是上次确认过的 mint 皮肤，什么都不用做
            return;
        }

        if (isCustomSkindexSkinActive(player)) {
            // 玩家在 Skindex（Neow 衣柜等）里主动选了别的皮肤，保留玩家的选择
            APPLIED.put(player, current);
            return;
        }

        if (!isVanillaSkeleton(player)) {
            // 骨架已经不是原版（通常就是 mint 皮肤自己加载的）
            if (current != null) {
                APPLIED.put(player, current);
            }
            return;
        }

        applyMintModel(player, atlasPath, jsonPath);
    }

    private static boolean isVanillaSkeleton(AbstractPlayer player) {
        Skeleton skeleton = SkinModelHelper.getSkeleton(player);
        if (skeleton == null) {
            return true;
        }
        SkeletonData data = skeleton.getData();
        if (data == null) {
            return true;
        }
        String version = data.getVersion();
        return version == null || VANILLA_SPINE_VERSION.equals(version);
    }

    private static void applyMintModel(AbstractPlayer player, String atlasPath, String jsonPath) {
        try {
            Method method = loadAnimationMethod();
            if (method == null) {
                return;
            }
            method.invoke(player, atlasPath, jsonPath, Float.valueOf(ANIMATION_SCALE));
            if (player.state != null) {
                AnimationState.TrackEntry entry = player.state.setAnimation(0, "Idle", true);
                if (entry != null) {
                    entry.setTime(entry.getEndTime() * MathUtils.random());
                    entry.setTimeScale(1.2f);
                }
            }
            TextureAtlas now = SkinModelHelper.getAtlas(player);
            if (now != null) {
                APPLIED.put(player, now);
            }
            LOGGER.info("[MintModelFix] 皮肤模型被替换回原版，已重新加载 mint 皮肤骨架: "
                    + player.getClass().getSimpleName());
        } catch (Throwable t) {
            Throwable cause = t.getCause() != null ? t.getCause() : t;
            LOGGER.warn("[MintModelFix] 重新加载 mint 皮肤骨架失败: " + cause);
            // 失败时先记下当前贴图，避免每帧重试刷屏
            TextureAtlas now = SkinModelHelper.getAtlas(player);
            if (now != null) {
                APPLIED.put(player, now);
            }
        }
    }

    private static Method loadAnimationMethod() {
        if (!loadAnimationResolved) {
            loadAnimationResolved = true;
            try {
                loadAnimationMethod = AbstractCreature.class.getDeclaredMethod(
                        "loadAnimation", String.class, String.class, float.class);
                loadAnimationMethod.setAccessible(true);
            } catch (Throwable t) {
                loadAnimationMethod = null;
            }
        }
        return loadAnimationMethod;
    }

    /**
     * 当前玩家身上是不是 Skindex 里“非默认”的皮肤。默认的 Base 皮肤用的就是原版骨架，
     * 所以必须把 mint 皮肤换回来；非默认皮肤是玩家自己挑的，就不动它。
     * Skindex 没有安装时相关类找不到，直接返回 false。
     */
    private static boolean isCustomSkindexSkinActive(AbstractPlayer player) {
        try {
            resolveSkindex();
            if (skindexSkinField == null) {
                return false;
            }
            Object fieldValue = skindexSkinField.get(null);
            if (!(fieldValue instanceof SpireField)) {
                return false;
            }
            Object skin = ((SpireField<?>) fieldValue).get(player);
            if (skin == null) {
                return false;
            }
            if (skindexGetIdMethod == null) {
                skindexGetIdMethod = skin.getClass().getMethod("getId");
            }
            Object id = skindexGetIdMethod.invoke(skin);
            if (id == null) {
                return false;
            }
            Object defaultSkin = defaultSkindexSkin(player);
            if (defaultSkin == null) {
                return true;
            }
            Object defaultId = skindexGetIdMethod.invoke(defaultSkin);
            return defaultId != null && !defaultId.equals(id);
        } catch (Throwable t) {
            return false;
        }
    }

    private static Object defaultSkindexSkin(AbstractPlayer player) throws Exception {
        if (skindexGetDefaultSkinMethod == null) {
            Class<?> registry = Class.forName("skindex.registering.SkindexRegistry");
            skindexGetDefaultSkinMethod = registry.getMethod("getDefaultPlayerSkinByClass",
                    AbstractPlayer.PlayerClass.class, boolean.class);
        }
        return skindexGetDefaultSkinMethod.invoke(null, player.chosenClass, Boolean.FALSE);
    }

    private static void resolveSkindex() {
        if (skindexResolved) {
            return;
        }
        skindexResolved = true;
        try {
            Class<?> fieldPatches = Class.forName("skindex.SkindexGame$FieldPatches$Player");
            skindexSkinField = fieldPatches.getField("skin");
        } catch (Throwable t) {
            skindexSkinField = null;
        }
    }
}
