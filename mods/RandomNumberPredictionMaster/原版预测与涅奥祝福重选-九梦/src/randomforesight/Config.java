package randomforesight;

import com.evacipated.cardcrawl.modthespire.lib.SpireConfig;

/**
 * 本模组的全部设置项，写在自己的 SpireConfig 文件里（不碰游戏存档）。
 *
 * <ul>
 *   <li>{@code imagePercent}：预览图片大小，100% 即原版大小，可调 50%-150%（默认 75）。</li>
 *   <li>{@code alwaysFourOptions}：涅奥始终给出四个选项（默认关，关时完全交回原版判断）。</li>
 *   <li>{@code neowOptionPreview}：悬停涅奥选项时是否显示预测（默认开；
 *       关掉只影响预测，撤回重选照旧可用）。</li>
 * </ul>
 *
 * <p>读取只做一次：{@link #load()} 用一个 {@code loaded} 标记短路，所以绘制路径里
 * 每帧调用 {@link #imageScale()} 这类访问器也不会有文件 IO。</p>
 *
 * <p>配置版本号 {@code VERSION} 用于迁移：版本 2 起「100% = 原版大小」且默认值变了，
 * 旧版本存的百分比语义不同，读到时直接回到新默认值，避免把玩家的 150% 读成三倍大小。</p>
 */
public final class Config {

    private static final String MOD_ID = "RandomForesight";
    private static final String FILE = "RandomForesight_config";
    private static final String KEY_IMAGE = "imagePercent";
    private static final String KEY_VERSION = "configVersion";
    private static final String KEY_ALWAYS_FOUR = "alwaysFourOptions";
    private static final String KEY_PREDICT_NEOW = "neowOptionPreview";
    private static final String KEY_KEYWORD_TIPS = "keywordTips";
    private static final String KEY_STACK_BELOW = "stackBelow";
    private static final String KEY_STACK_RIGHT = "stackRight";
    /** 配置版本：2 起改用「100% = 原版大小」与新的默认值。 */
    private static final int VERSION = 2;

    public static final int MIN_PERCENT = 50;
    public static final int MAX_PERCENT = 150;
    public static final int DEFAULT_IMAGE = 75;
    public static final boolean DEFAULT_ALWAYS_FOUR = false;
    public static final boolean DEFAULT_PREDICT_NEOW = true;
    /** 原版卡牌关键词提示：「开」「关」两种（上方／下方待定）。 */
    public static final int TIPS_ON = 0;
    public static final int TIPS_OFF = 1;
    public static final int DEFAULT_KEYWORD_TIPS = TIPS_ON;
    public static final int KEYWORD_TIPS_STATES = 2;
    /** 重叠时的叠放方向：下盖上、右盖左，两项默认都打钩。 */
    public static final boolean DEFAULT_STACK_BELOW = true;
    public static final boolean DEFAULT_STACK_RIGHT = true;

    public static int imagePercent = DEFAULT_IMAGE;
    /** 涅奥始终给出四个选项（原版首次通关前只有两个）。 */
    public static boolean alwaysFourOptions = DEFAULT_ALWAYS_FOUR;
    /** 悬停涅奥选项时是否显示预测（关掉只影响预测，不影响撤回重选）。 */
    public static boolean neowOptionPreview = DEFAULT_PREDICT_NEOW;
    /** 原版卡牌关键词提示的模式，见 {@link #TIPS_ON} / {@link #TIPS_OFF}。 */
    public static int keywordTips = DEFAULT_KEYWORD_TIPS;
    /** 上下排重叠时：{@code true} = 下排盖上排。 */
    public static boolean stackBelow = DEFAULT_STACK_BELOW;
    /** 同一行内卡面重叠时：{@code true} = 右卡盖左卡。 */
    public static boolean stackRight = DEFAULT_STACK_RIGHT;

    private static SpireConfig config;
    private static boolean loaded = false;

    private Config() {
    }

    public static void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        try {
            config = new SpireConfig(MOD_ID, FILE);
        } catch (Throwable t) {
            return;
        }
        // 开关是后加的，旧配置里没有这一项，读不到就用默认值
        alwaysFourOptions = readBool(KEY_ALWAYS_FOUR, DEFAULT_ALWAYS_FOUR);
        neowOptionPreview = readBool(KEY_PREDICT_NEOW, DEFAULT_PREDICT_NEOW);
        keywordTips = readInt(KEY_KEYWORD_TIPS, DEFAULT_KEYWORD_TIPS);
        stackBelow = readBool(KEY_STACK_BELOW, DEFAULT_STACK_BELOW);
        stackRight = readBool(KEY_STACK_RIGHT, DEFAULT_STACK_RIGHT);
        int version = 0;
        try {
            version = config.getInt(KEY_VERSION);
        } catch (Throwable ignored) {
        }
        if (version < VERSION) {
            // 旧版本存的是 20-150 的旧语义，直接回到新的默认值
            imagePercent = DEFAULT_IMAGE;
            return;
        }
        try {
            imagePercent = clamp(config.getInt(KEY_IMAGE), DEFAULT_IMAGE);
        } catch (Throwable ignored) {
        }
    }

    public static void save() {
        try {
            SpireConfig cfg = ensure();
            if (cfg == null) {
                return;
            }
            cfg.setInt(KEY_VERSION, VERSION);
            cfg.setInt(KEY_IMAGE, imagePercent);
            cfg.setBool(KEY_ALWAYS_FOUR, alwaysFourOptions);
            cfg.setBool(KEY_PREDICT_NEOW, neowOptionPreview);
            cfg.setInt(KEY_KEYWORD_TIPS, keywordTips);
            cfg.setBool(KEY_STACK_BELOW, stackBelow);
            cfg.setBool(KEY_STACK_RIGHT, stackRight);
            cfg.save();
        } catch (Throwable ignored) {
        }
    }

    public static void setImagePercent(int value) {
        imagePercent = clamp(value, DEFAULT_IMAGE);
        save();
    }

    /** 切换「涅奥始终有四个选项」，立刻生效（下一次涅奥界面就按新设置走）。 */
    public static void setAlwaysFour(boolean value) {
        alwaysFourOptions = value;
        save();
    }

    public static boolean alwaysFour() {
        load();
        return alwaysFourOptions;
    }

    /** 切换「开启涅奥选项预测」，立刻生效；关掉后撤回重选仍然可用。 */
    public static void setNeowOptionPreview(boolean value) {
        neowOptionPreview = value;
        save();
    }

    public static boolean neowPreview() {
        load();
        return neowOptionPreview;
    }

    /** 切换原版卡牌关键词提示（开／关），立刻生效。 */
    public static void setKeywordTips(int value) {
        keywordTips = ((value % KEYWORD_TIPS_STATES) + KEYWORD_TIPS_STATES) % KEYWORD_TIPS_STATES;
        save();
    }

    public static int keywordTipsMode() {
        load();
        return keywordTips;
    }

    /** 切换「下盖上」（上下排重叠时下排盖住上排），立刻生效。 */
    public static void setStackBelow(boolean value) {
        stackBelow = value;
        save();
    }

    /** 切换「右盖左」（同一行内卡面重叠时右卡盖住左卡），立刻生效。 */
    public static void setStackRight(boolean value) {
        stackRight = value;
        save();
    }

    public static boolean stackBelow() {
        load();
        return stackBelow;
    }

    public static boolean stackRight() {
        load();
        return stackRight;
    }

    /**
     * 原版关键词提示是否已经不占牌的左右两侧。
     *
     * <p>卡面预览摆在哪里由它决定：提示还在两侧时预测只能往上／下摆，
     * 否则会被 {@code TipHelper.render}（该帧最后一个绘制的）盖住。</p>
     */
    public static boolean keywordTipsHidden() {
        return keywordTipsMode() != TIPS_ON;
    }

    /** 预览图片（卡面、遗物、药水）缩放系数，1.0 = 原版大小。 */
    public static float imageScale() {
        load();
        return imagePercent / 100.0f;
    }

    private static SpireConfig ensure() {
        if (config == null) {
            try {
                config = new SpireConfig(MOD_ID, FILE);
            } catch (Throwable t) {
                return null;
            }
        }
        return config;
    }

    private static boolean readBool(String key, boolean fallback) {
        try {
            return ensure() == null ? fallback : config.getBool(key);
        } catch (Throwable t) {
            return fallback;
        }
    }

    private static int readInt(String key, int fallback) {
        try {
            return ensure() == null ? fallback : config.getInt(key);
        } catch (Throwable t) {
            return fallback;
        }
    }

    private static int clamp(int value, int fallback) {
        if (value <= 0) {
            return fallback;
        }
        return Math.max(MIN_PERCENT, Math.min(MAX_PERCENT, value));
    }
}
