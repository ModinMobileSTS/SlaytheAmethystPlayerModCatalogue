package longmapcompat;

import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.map.MapEdge;
import com.megacrit.cardcrawl.map.MapRoomNode;
import longmap.LongMap;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Map;

/**
 * 反射辅助：不硬依赖 ActLikeIt / 崩坠，缺失时行为与未装补丁一致。
 * 注意：所有类加载都用 Class.forName(name, false, loader)，绝不能触发目标类的静态初始化
 * （ActLikeIt 的 CustomDungeon 继承 AbstractDungeon，在 MOD 初始化阶段初始化会直接让游戏崩掉）。
 */
public final class Compat {

    public static final Logger logger = LogManager.getLogger("LongMapCompat");

    private static Field aliDungeonsField;
    private static boolean aliFieldResolved;

    private static Method actGetter;
    private static boolean actGetterResolved;

    private static Field evilModeField;
    private static boolean evilFieldResolved;

    private static Method flipMethod;
    private static boolean flipResolved;

    private static String cachedId;
    private static int cachedIndex;

    private Compat() {
    }

    public static boolean isVanillaAct(String id) {
        return "Exordium".equals(id) || "TheCity".equals(id) || "TheBeyond".equals(id);
    }

    private static Class<?> find(String name) {
        try {
            ClassLoader loader = Compat.class.getClassLoader();
            if (loader != null) {
                try {
                    return Class.forName(name, false, loader);
                } catch (Throwable ignored) {
                    // 回落到上下文 ClassLoader
                }
            }
            ClassLoader ctx = Thread.currentThread().getContextClassLoader();
            if (ctx != null && ctx != loader) {
                return Class.forName(name, false, ctx);
            }
        } catch (Throwable ignored) {
            // 目标 mod 未安装
        }
        return null;
    }

    private static Field aliDungeons() {
        if (!aliFieldResolved) {
            aliFieldResolved = true;
            Class<?> c = find("actlikeit.dungeons.CustomDungeon");
            if (c != null) {
                try {
                    aliDungeonsField = c.getField("dungeons");
                } catch (Throwable t) {
                    aliDungeonsField = null;
                }
            }
        }
        return aliDungeonsField;
    }

    private static Method actGetter() {
        if (!actGetterResolved) {
            actGetterResolved = true;
            Class<?> c = find("actlikeit.savefields.BehindTheScenesActNum");
            if (c != null) {
                try {
                    actGetter = c.getMethod("getActNum");
                } catch (Throwable t) {
                    actGetter = null;
                }
            }
        }
        return actGetter;
    }

    private static Field evilModeField() {
        if (!evilFieldResolved) {
            evilFieldResolved = true;
            Class<?> c = find("downfall.patches.EvilModeCharacterSelect");
            if (c != null) {
                try {
                    evilModeField = c.getField("evilMode");
                } catch (Throwable t) {
                    evilModeField = null;
                }
            }
        }
        return evilModeField;
    }

    /** ActLikeIt 是否可用（幻想乡 / 圣巢 等替代幕的宿主），只做安全探测 */
    public static boolean aliAvailable() {
        return aliDungeons() != null;
    }

    /** 崩坠是否可用（恶人模式检测），只做安全探测 */
    public static boolean downfallAvailable() {
        return evilModeField() != null;
    }

    private static Map<?, ?> aliDungeonMap() {
        Field f = aliDungeons();
        if (f == null) {
            return null;
        }
        try {
            Object o = f.get(null);
            return o instanceof Map ? (Map<?, ?>) o : null;
        } catch (Throwable t) {
            return null;
        }
    }

    /** ActLikeIt 的幕序号存档字段（0 起） */
    private static int behindTheScenesActNum() {
        Method m = actGetter();
        if (m == null) {
            return -1;
        }
        try {
            Object v = m.invoke(null);
            return v instanceof Integer ? ((Integer) v).intValue() : -1;
        } catch (Throwable t) {
            return -1;
        }
    }

    /**
     * 当前幕若是 ActLikeIt 注册的替代幕（幻想乡、圣巢等），返回它替换的原版幕序号 0..2；否则 -1。
     * 结果按幕 id 缓存（index() 可能每帧被调用）。
     */
    public static int altActIndex(String id) {
        if (id == null || isVanillaAct(id)) {
            return -1;
        }
        if (id.equals(cachedId)) {
            return cachedIndex;
        }
        int result = -1;
        Map<?, ?> dungeons = aliDungeonMap();
        if (dungeons != null) {
            if (dungeons.containsKey(id)) {
                int act = AbstractDungeon.actNum;
                if (act < 1 || act > 3) {
                    int backstage = behindTheScenesActNum();
                    act = backstage >= 0 ? backstage + 1 : -1;
                }
                result = act >= 1 && act <= 3 ? act - 1 : -1;
            }
            cachedId = id;
            cachedIndex = result;
        }
        return result;
    }

    /** 崩坠恶人模式（反派角色）开关 */
    public static boolean evilModeActive() {
        Field f = evilModeField();
        if (f == null) {
            return false;
        }
        try {
            return f.getBoolean(null);
        } catch (Throwable t) {
            return false;
        }
    }

    /** 长路规则是否正作用在一个 ActLikeIt 替代幕上 */
    public static boolean altActActive() {
        return LongMap.active() && altActIndex(AbstractDungeon.id) >= 0;
    }

    /**
     * 长路规则正作用在崩坠恶人模式的原版幕上（此时地图整体上下颠倒）。
     * 注意不能用 LongMap.active()：它依赖 assign() 自己写进去的 owned 字段，
     * 在房间分配的那一刻还不成立。current 非空即表示本幕启用了长路规则。
     */
    public static boolean evilMapActive() {
        return LongMap.current != null && evilModeActive();
    }

    /**
     * 恶人模式下「幕末行」的判定值。
     * 装了 ActLikeIt 时：崩坠的 BOSS 判定走 atMapEnd 链路，长路的后置补丁会返回真实 y，幕末行真实 y 就是 0。
     * 没装 ActLikeIt 时：走崩坠自己的映射（y==0 时返回 14），所以要对齐成 14。
     */
    public static int evilRowEnd() {
        return aliAvailable() ? 0 : 14;
    }

    private static Method flipMethod() {
        if (!flipResolved) {
            flipResolved = true;
            Class<?> c = find("downfall.patches.ui.map.FlipMap$MapFlipper");
            if (c != null) {
                try {
                    flipMethod = c.getMethod("flipflipflipflipflip");
                } catch (Throwable t) {
                    flipMethod = null;
                }
            }
        }
        return flipMethod;
    }

    /** 地图是否已经被崩坠翻转（边的方向整体朝下） */
    public static boolean isFlipped(ArrayList<ArrayList<MapRoomNode>> map) {
        int down = 0;
        int up = 0;
        if (map == null) {
            return false;
        }
        for (ArrayList<MapRoomNode> row : map) {
            if (row == null) {
                continue;
            }
            for (MapRoomNode n : row) {
                if (n == null || n.getEdges() == null) {
                    continue;
                }
                for (MapEdge e : n.getEdges()) {
                    if (e == null) {
                        continue;
                    }
                    if (e.dstY < n.y) {
                        ++down;
                    } else if (e.dstY > n.y) {
                        ++up;
                    }
                }
            }
        }
        return down > up;
    }

    /**
     * 确保地图已被崩坠翻转。崩坠的翻转补丁是插在 generateMap 里
     * distributeRoomsAcrossMap 调用之前的，而长路把这个调用整体替换掉了，
     * 加载顺序可能让翻转被跳过，所以这里按边的方向判断并按需补一次。
     */
    public static void ensureEvilFlip(ArrayList<ArrayList<MapRoomNode>> map) {
        if (map == null || isFlipped(map)) {
            return;
        }
        Method m = flipMethod();
        if (m == null) {
            logger.warn("[LongMapCompat] 未找到崩坠 FlipMap，恶人模式地图保持原方向");
            return;
        }
        try {
            m.invoke(null);
            logger.info("[LongMapCompat] 恶人模式地图翻转由兼容补丁补齐");
        } catch (Throwable t) {
            logger.error("[LongMapCompat] 调用崩坠 FlipMap 失败", t);
        }
    }
}
