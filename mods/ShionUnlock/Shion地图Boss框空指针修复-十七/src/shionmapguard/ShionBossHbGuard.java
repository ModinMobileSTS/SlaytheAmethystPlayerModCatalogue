package shionmapguard;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.Hitbox;
import com.megacrit.cardcrawl.map.DungeonMap;
import java.lang.reflect.Field;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 兼容性保护补丁（针对 ModTheSpire 生态中的 VUPShionMod / ShionMod(Anastasia Project)）。
 *
 * VUPShionMod 用 @SpireInsertPatch 在游戏本体 DungeonMap.update() 里插入了
 * VUPShionMod.ui.Map.ShionDungeonMap$BossHBPatch.Insert，用来把 Boss 房间的点击框
 * (bossHb) 挪到它自定义地图皮肤对应的位置。该段代码只有在
 *   ShionMainMenuSpecialUIPatches.isSpecialUI() && ShionDungeonMap.cachedSb != null
 * 时才执行，并会：
 *   1) 通过 basemod.ReflectionHacks.getPrivate(_instance, DungeonMap.class, "mapOffsetY")
 *      读取私有静态字段 mapOffsetY 后自动拆箱；ReflectionHacks 在反射失败时不会抛异常，
 *      而是返回 null，于是这一行直接抛 NullPointerException；
 *   2) 直接解引用 _instance.bossHb。
 *
 * 本补丁不改动 VUPShionMod 的类，只包装游戏本体的 DungeonMap.update():
 *   - 若 bossHb 意外为空，补一个与原版构造器相同尺寸的 Hitbox；
 *   - 若 mapOffsetY 反射不可读（会触发上述空指针），则在 update() 期间临时把
 *     ShionDungeonMap.cachedSb 置空，使 Shion 的那段插入代码自然跳过，
 *     update() 结束后立刻恢复原值，其它 Shion 地图绘制逻辑完全不受影响。
 * 正常情况下（反射可读）本补丁什么都不做。
 */
@SpirePatch2(clz = DungeonMap.class, method = "update", paramtypez = {})
public class ShionBossHbGuard {

    private static final Logger LOGGER = LogManager.getLogger("ShionBossHbGuard");
    private static final String SHION_MAP_CLASS = "VUPShionMod.ui.Map.ShionDungeonMap";
    private static final String SHION_MOD_ID = "VUPShionMod";

    /** 是否已经解析过 ShionDungeonMap.cachedSb 字段（null = 未解析/不可用）。 */
    private static boolean fieldResolved = false;
    private static Field cachedSbField = null;

    /** mapOffsetY 是否可被反射读取（null = 尚未探测）。 */
    private static Boolean mapOffsetReadable = null;

    /** 进入 update() 前保存的 cachedSb 原值。 */
    private static Object savedCachedSb = null;
    private static boolean bypassing = false;
    private static boolean warned = false;

    @SpirePrefixPatch
    public static void prefix(DungeonMap __instance) {
        try {
            // 1) bossHb 意外为空时补一个与原版一致的判定框，避免任何后续代码解引用空 Hitbox。
            if (__instance != null && __instance.bossHb == null) {
                __instance.bossHb = new Hitbox(400.0f * Settings.scale, 360.0f * Settings.scale);
                if (!warned) {
                    warned = true;
                    LOGGER.warn("[ShionBossHbGuard] DungeonMap.bossHb was null, restored a default Hitbox.");
                }
            }

            // 2) 仅当 Shion 自定义地图真的会跑那段插入代码、且 mapOffsetY 反射不可读时才介入。
            if (!resolveCachedSbField()) {
                return; // 没有安装 VUPShionMod，或字段结构不同，直接放开，不做任何改动
            }
            if (isMapOffsetReadable()) {
                return; // 正常情况：Shion 的自定义地图逻辑保持不变
            }
            Object sb = cachedSbField.get(null);
            if (sb == null) {
                return; // 条件本来就不成立，Shion 的插入代码不会执行
            }
            savedCachedSb = sb;
            cachedSbField.set(null, null);
            bypassing = true;
            if (!warned) {
                warned = true;
                LOGGER.warn("[ShionBossHbGuard] DungeonMap.mapOffsetY is not readable via reflection; "
                        + "temporarily disabled the Shion boss-hitbox adjustment to avoid a NullPointerException.");
            }
        } catch (Throwable t) {
            // 保护性补丁自身绝不能引发新的崩溃
            bypassing = false;
            restoreQuietly();
        }
    }

    @SpirePostfixPatch
    public static void postfix(DungeonMap __instance) {
        if (!bypassing) {
            return;
        }
        bypassing = false;
        restoreQuietly();
    }

    private static void restoreQuietly() {
        Object saved = savedCachedSb;
        savedCachedSb = null;
        if (saved == null || cachedSbField == null) {
            return;
        }
        try {
            cachedSbField.set(null, saved);
        } catch (Throwable ignored) {
        }
    }

    private static boolean isMapOffsetReadable() {
        if (mapOffsetReadable != null) {
            return mapOffsetReadable.booleanValue();
        }
        boolean readable = false;
        try {
            Field f = DungeonMap.class.getDeclaredField("mapOffsetY");
            f.setAccessible(true);
            readable = f.get(null) != null;
        } catch (Throwable t) {
            readable = false;
            LOGGER.warn("[ShionBossHbGuard] Unable to read DungeonMap.mapOffsetY: " + t);
        }
        mapOffsetReadable = Boolean.valueOf(readable);
        return readable;
    }

    private static boolean resolveCachedSbField() {
        if (fieldResolved) {
            return cachedSbField != null;
        }
        fieldResolved = true;
        try {
            if (!Loader_isModLoaded(SHION_MOD_ID)) {
                return false;
            }
            Class<?> cls = null;
            ClassLoader cl = ShionBossHbGuard.class.getClassLoader();
            try {
                cls = Class.forName(SHION_MAP_CLASS, false, cl);
            } catch (Throwable t) {
                cls = Class.forName(SHION_MAP_CLASS);
            }
            Field f = cls.getDeclaredField("cachedSb");
            f.setAccessible(true);
            cachedSbField = f;
            LOGGER.info("[ShionBossHbGuard] hooked ShionDungeonMap.cachedSb (mapOffsetY readable="
                    + mapOffsetReadable + ")");
        } catch (Throwable t) {
            cachedSbField = null;
        }
        return cachedSbField != null;
    }

    /** 用反射调用 ModTheSpire 的 Loader.isModLoaded，避免在未加载时产生硬依赖。 */
    private static boolean Loader_isModLoaded(String modId) {
        try {
            Class<?> loader = Class.forName("com.evacipated.cardcrawl.modthespire.Loader");
            Object result = loader.getMethod("isModLoaded", String.class).invoke(null, modId);
            return Boolean.TRUE.equals(result);
        } catch (Throwable t) {
            return true; // 探不到 Loader 时按“已加载”处理，由后面的 Class.forName 兜底
        }
    }
}
