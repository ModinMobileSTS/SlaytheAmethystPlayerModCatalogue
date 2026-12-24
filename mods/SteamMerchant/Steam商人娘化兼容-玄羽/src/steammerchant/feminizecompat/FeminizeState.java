package steammerchant.feminizecompat;

import com.evacipated.cardcrawl.modthespire.Loader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Field;

/**
 * 娘化模组（Feminize the Spire / NpcFeminization）状态读取工具。
 * 全部通过反射与 Loader.isModLoaded 访问，避免对娘化模组产生硬依赖。
 */
public final class FeminizeState {
    private static final Logger logger = LogManager.getLogger(FeminizeState.class.getName());

    /** 娘化整合模组的 manifest modid。 */
    private static final String FEMINIZE_MOD_ID = "FeminizeTheSpire";
    /** 单独的商人娘化模组；它存在时娘化整合模组不会接管商人。 */
    private static final String MERCHANT_FEMINIZATION_MOD_ID = "MerchantFeminization";
    /** 娘化模组中 NPC 娘化开关所在的类。 */
    private static final String NPC_MOD_CLASS_NAME = "npcFeminization.NpcFeminizationMod";

    /** 娘化模组 NPC 立绘覆盖资源目录。 */
    private static final String OVERRIDE_ROOT = "feminizethespire/npc_overrides/";
    public static final String MERCHANT_ATLAS = OVERRIDE_ROOT + "images/npcs/merchant/skeleton.atlas";
    public static final String MERCHANT_JSON = OVERRIDE_ROOT + "images/npcs/merchant/skeleton.json";
    public static final String MERCHANT_HAND = OVERRIDE_ROOT + "images/npcs/merchantHand.png";

    private static boolean classResolved = false;
    private static Class<?> npcModClass = null;

    private FeminizeState() {
    }

    /** 娘化整合模组是否已加载。 */
    public static boolean isFeminizeLoaded() {
        return isModLoaded(FEMINIZE_MOD_ID);
    }

    /**
     * 娘化模组的 NPC 商人娘化是否生效。
     * 与娘化模组自身判断（NpcFeminizationMod.activeFeminization 且未加载 MerchantFeminization）保持一致。
     */
    public static boolean isMerchantFeminizationActive() {
        if (!isFeminizeLoaded()) {
            return false;
        }
        if (isModLoaded(MERCHANT_FEMINIZATION_MOD_ID)) {
            return false;
        }
        return readNpcModBoolean("activeFeminization");
    }

    /** 娘化模组的 R18 差分开关（activeH），仅在商人娘化生效时有意义。 */
    public static boolean isNsfwEnabled() {
        return isMerchantFeminizationActive() && readNpcModBoolean("activeH");
    }

    private static boolean isModLoaded(String modId) {
        try {
            return Loader.isModLoaded(modId);
        } catch (Throwable t) {
            logger.warn("检查模组 " + modId + " 加载状态失败", t);
            return false;
        }
    }

    private static boolean readNpcModBoolean(String fieldName) {
        try {
            Class<?> cls = resolveNpcModClass();
            if (cls == null) {
                return false;
            }
            Field field = cls.getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.getBoolean(null);
        } catch (Throwable t) {
            return false;
        }
    }

    private static Class<?> resolveNpcModClass() {
        if (classResolved) {
            return npcModClass;
        }
        classResolved = true;
        npcModClass = loadClass(FeminizeState.class.getClassLoader());
        if (npcModClass == null) {
            npcModClass = loadClass(Thread.currentThread().getContextClassLoader());
        }
        if (npcModClass == null) {
            logger.info("未找到娘化模组的 NPC 娘化开关类：" + NPC_MOD_CLASS_NAME);
        }
        return npcModClass;
    }

    private static Class<?> loadClass(ClassLoader loader) {
        if (loader == null) {
            return null;
        }
        try {
            return Class.forName(NPC_MOD_CLASS_NAME, false, loader);
        } catch (Throwable t) {
            return null;
        }
    }
}
