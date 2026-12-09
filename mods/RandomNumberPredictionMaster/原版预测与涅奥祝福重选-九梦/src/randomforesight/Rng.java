package randomforesight;

import com.megacrit.cardcrawl.random.Random;

/**
 * 随机数副本工具。
 *
 * <p>整个 mod 的铁律是「只看不取」：任何推算都拿 {@link Random#copy()} 出来的副本去推进，
 * 真随机数一个都不能少。原版 {@code Random} 的 {@code copy()} 在极端情况下（内部为 null、
 * 版本差异）可能抛异常，这里统一兜住，返回 {@code null} 让调用方放弃这次预测。</p>
 */
public final class Rng {

    private Rng() {
    }

    /**
     * 取一份随机数副本。
     *
     * @param rng 原版随机数，可为 null
     * @return 副本；参数为 null 或复制失败时返回 null
     */
    public static Random copy(Random rng) {
        if (rng == null) {
            return null;
        }
        try {
            return rng.copy();
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * 取「下一次会得到的 long」用于洗牌种子（等价于 {@code rng.copy().randomLong()}）。
     *
     * @return 下一个 long；无法推算时返回 {@code null}，调用方应放弃这次预测而不是退化成 0 号种子
     */
    public static Long nextLong(Random rng) {
        Random copy = copy(rng);
        if (copy == null) {
            return null;
        }
        try {
            return copy.randomLong();
        } catch (Throwable t) {
            return null;
        }
    }
}
