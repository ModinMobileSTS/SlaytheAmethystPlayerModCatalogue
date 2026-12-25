package energyorbit;

import java.lang.reflect.Field;

/**
 * 同模组内部数据的<b>只读</b>桥接。
 *
 * <p>粒子池、以及“能量减少时按游标轮转回收”的游标都封装在 {@link EnergyOrbitSystem} 里。
 * 负责拖牌爆闪 / 轨道拖尾的两个独立特效类需要读这两份数据才能和系统保持完全一致
 * （点亮的就是接下来真正会消失的粒子；拖尾用的是粒子本帧的位移），
 * 又不希望为了几个只读字段去改动那个很大的状态机文件，因此集中在这里做一次字段解析。</p>
 *
 * <p>解析失败时全部安静降级（返回 null / 0），绝不影响主体特效。</p>
 */
final class SystemAccess {

    private static Field poolField;
    private static boolean poolReady;
    private static EnergyParticle[] poolCache;

    private static Field cursorField;
    private static boolean cursorReady;

    private SystemAccess() {
    }

    /** 当前生效的粒子上限（与系统的 {@code effectiveMax()} 同公式）。 */
    static int cap() {
        int cap = EnergyOrbitConfig.maxParticles;
        if (cap < 0) {
            cap = 0;
        }
        return Math.min(cap, EnergyOrbitSystem.POOL_SIZE);
    }

    /** 粒子池（系统构造时一次性分配，永不更换）。 */
    static EnergyParticle[] pool() {
        if (poolCache != null) {
            return poolCache;
        }
        if (!poolReady) {
            poolReady = true;
            try {
                poolField = EnergyOrbitSystem.class.getDeclaredField("particles");
                poolField.setAccessible(true);
            } catch (Throwable t) {
                poolField = null;
            }
        }
        if (poolField == null) {
            return null;
        }
        try {
            poolCache = (EnergyParticle[]) poolField.get(EnergyOrbitSystem.get());
        } catch (Throwable t) {
            poolCache = null;
        }
        return poolCache;
    }

    /** 能量减少时的回收游标：{@code retireExcess} 从它往后轮转挑粒子。 */
    static int collapseCursor() {
        if (!cursorReady) {
            cursorReady = true;
            try {
                cursorField = EnergyOrbitSystem.class.getDeclaredField("collapseCursor");
                cursorField.setAccessible(true);
            } catch (Throwable t) {
                cursorField = null;
            }
        }
        if (cursorField == null) {
            return 0;
        }
        try {
            return cursorField.getInt(EnergyOrbitSystem.get());
        } catch (Throwable t) {
            return 0;
        }
    }
}
