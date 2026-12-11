package com.navsysfix;

import basemod.EasyConfigPanel;
import com.megacrit.cardcrawl.localization.UIStrings;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The config page for this patch.
 *
 * Built with BaseMod's EasyConfigPanel - the same widget kit the game's mod list
 * config page uses (ModPanel background + ModLabeledToggleButton for booleans +
 * ModMinMaxSlider for numbers) - so every switch and every weight lives in the
 * mod's config page instead of on the map. There are more rows than fit on one
 * screen, so the panel pages horizontally.
 *
 * EasyConfigPanel reads the public static, non-final fields declared here,
 * creates a SpireConfig named "config" for MOD_ID, and writes every change back
 * immediately. ConfigRuntime.load() reads that same file at boot so the runtime
 * sees the saved values before the panel is ever opened; the slider ranges are
 * declared once in ranges() and used by both, so the two can never disagree.
 */
public class NavSysConfigPanel extends EasyConfigPanel {

    /** This patch mod's own modid; the config file is stored under it. */
    public static final String MOD_ID =
            "amethyst.ai.patch.com.dsaita.navsys.patch-1794815217126-ed53f487";

    // ---------------------------------------------------------------- display

    /** Left-side NavSys route list; off by default so the map stays clean. */
    public static boolean showPanel = false;
    /** Gold line: the route chosen with a low risk setting. */
    public static boolean showSafeRoute = true;
    /** Red line: the route chosen with a high risk setting. */
    public static boolean showAggroRoute = true;

    /** How strongly the route colour stains the icon (0 = invisible, 100 = solid). */
    public static int tintPercent = 70;

    public static int safeR = 255;
    public static int safeG = 215;
    public static int safeB = 0;
    public static int aggroR = 255;
    public static int aggroG = 0;
    public static int aggroB = 0;

    // ------------------------------------------------------- layer 1: base weight

    /** Value of each node kind in a neutral state. */
    public static int baseElite = 100;
    public static int baseRest = 85;
    public static int baseShop = 80;
    public static int baseQuestion = 70;
    public static int baseMonster = 55;
    public static int baseChest = 60;

    // ------------------------------------------------------ layer 3: preferences

    /** Per-kind multipliers, 50-200 percent: the "playstyle" layer. */
    public static int prefElite = 100;
    public static int prefQuestion = 100;
    public static int prefShop = 100;
    public static int prefRest = 100;
    public static int prefMonster = 100;

    /** 0 = very careful, 100 = very greedy. Shifts both painted routes. */
    public static int riskTolerance = 50;
    /** Your own read on the deck, 0 = weak, 100 = strong (elites follow it). */
    public static int deckStrength = 50;

    // -------------------------------------------------------- path rule layer

    /** Weight of floors further ahead (percent per floor, 80-100). */
    public static int decayPercent = 92;
    /** Factor applied to a route with three or more questions in a row. */
    public static int questionStreakPenalty = 87;
    /** Factor applied when an elite is followed by 3+ fights before a campfire. */
    public static int eliteNoRestPenalty = 88;
    /** Factor applied to a route with 5+ non-campfire floors in a row. */
    public static int noRestStreakPenalty = 80;
    /** Elite bonus when a shop sits within two floors before it (100-160). */
    public static int shopBeforeEliteBonus = 120;

    // ------------------------------------------------------------ safety thresholds

    /** HP percent at or below which elites/questions/rests switch behaviour. */
    public static int hpLowPercent = 30;
    /** HP percent above which greed is allowed again. */
    public static int hpHighPercent = 70;
    /** Gold at which a shop is worth its full value. */
    public static int shopGoldTarget = 250;

    // ------------------------------------------------- relics and special nodes

    /** Bonus for the flaming elite that carries the emerald key (100-200 %). */
    public static int emeraldKeyBonus = 130;
    /** How strongly relic synergies move the weights (0 = ignore every relic). */
    public static int relicSynergy = 100;

    public NavSysConfigPanel() {
        this(MOD_ID, "config");
    }

    public NavSysConfigPanel(String modID, String configName) {
        super(modID, labels(), configName);
        // ~31 rows of 50px: with the default 8px padding they would spill onto
        // several pages, so tighten the gap instead.
        setPadding(2.0f);
        for (Map.Entry<String, float[]> range : ranges().entrySet()) {
            float[] bounds = range.getValue();
            setNumberRange(range.getKey(), bounds[0], bounds[1]);
        }
    }

    /** Slider bounds for every numeric field; shared with ConfigRuntime. */
    public static Map<String, float[]> ranges() {
        Map<String, float[]> ranges = new LinkedHashMap<>();
        ranges.put("tintPercent", new float[]{0.0f, 100.0f});
        ranges.put("safeR", new float[]{0.0f, 255.0f});
        ranges.put("safeG", new float[]{0.0f, 255.0f});
        ranges.put("safeB", new float[]{0.0f, 255.0f});
        ranges.put("aggroR", new float[]{0.0f, 255.0f});
        ranges.put("aggroG", new float[]{0.0f, 255.0f});
        ranges.put("aggroB", new float[]{0.0f, 255.0f});

        ranges.put("baseElite", new float[]{0.0f, 200.0f});
        ranges.put("baseRest", new float[]{0.0f, 200.0f});
        ranges.put("baseShop", new float[]{0.0f, 200.0f});
        ranges.put("baseQuestion", new float[]{0.0f, 200.0f});
        ranges.put("baseMonster", new float[]{0.0f, 200.0f});
        ranges.put("baseChest", new float[]{0.0f, 200.0f});

        ranges.put("prefElite", new float[]{50.0f, 200.0f});
        ranges.put("prefQuestion", new float[]{50.0f, 200.0f});
        ranges.put("prefShop", new float[]{50.0f, 200.0f});
        ranges.put("prefRest", new float[]{50.0f, 200.0f});
        ranges.put("prefMonster", new float[]{50.0f, 200.0f});
        ranges.put("riskTolerance", new float[]{0.0f, 100.0f});
        ranges.put("deckStrength", new float[]{0.0f, 100.0f});

        ranges.put("decayPercent", new float[]{80.0f, 100.0f});
        ranges.put("questionStreakPenalty", new float[]{60.0f, 100.0f});
        ranges.put("eliteNoRestPenalty", new float[]{60.0f, 100.0f});
        ranges.put("noRestStreakPenalty", new float[]{60.0f, 100.0f});
        ranges.put("shopBeforeEliteBonus", new float[]{100.0f, 160.0f});

        ranges.put("hpLowPercent", new float[]{10.0f, 60.0f});
        ranges.put("hpHighPercent", new float[]{40.0f, 100.0f});
        ranges.put("shopGoldTarget", new float[]{100.0f, 500.0f});
        ranges.put("emeraldKeyBonus", new float[]{100.0f, 200.0f});
        ranges.put("relicSynergy", new float[]{0.0f, 200.0f});
        return ranges;
    }

    /** Row labels; EasyConfigPanel falls back to the field name when a key is missing. */
    private static UIStrings labels() {
        Map<String, String> dict = new LinkedHashMap<>();
        dict.put("showPanel", "显示左侧路线列表面板（默认关）");
        dict.put("showSafeRoute", "显示安全路线（金线，低风险偏好）");
        dict.put("showAggroRoute", "显示激进路线（红线，高风险偏好）");
        dict.put("tintPercent", "染色浓度 0-100（越高越明显，100=整个图标变色）");
        dict.put("safeR", "安全线 红色 0-255");
        dict.put("safeG", "安全线 绿色 0-255");
        dict.put("safeB", "安全线 蓝色 0-255");
        dict.put("aggroR", "激进线 红色 0-255");
        dict.put("aggroG", "激进线 绿色 0-255");
        dict.put("aggroB", "激进线 蓝色 0-255");

        dict.put("baseElite", "基础权重 精英（默认100，精英流可调到130+）");
        dict.put("baseRest", "基础权重 火堆（默认85）");
        dict.put("baseShop", "基础权重 商店（默认80）");
        dict.put("baseQuestion", "基础权重 问号（默认70）");
        dict.put("baseMonster", "基础权重 小怪（默认55）");
        dict.put("baseChest", "基础权重 宝箱（默认60）");

        dict.put("prefElite", "偏好 精英 50-200%（200=精英猎手）");
        dict.put("prefQuestion", "偏好 问号 50-200%（180=问号赌徒）");
        dict.put("prefShop", "偏好 商店 50-200%");
        dict.put("prefRest", "偏好 火堆 50-200%");
        dict.put("prefMonster", "偏好 小怪 50-200%");
        dict.put("riskTolerance", "风险容忍 0-100（低=保命，高=以血换资源）");
        dict.put("deckStrength", "卡组强度自评 0-100（低=躲精英多打小怪）");

        dict.put("decayPercent", "远处衰减 80-100（每层权重乘以此值）");
        dict.put("questionStreakPenalty", "惩罚 连续3个问号 60-100%");
        dict.put("eliteNoRestPenalty", "惩罚 精英后3战无火堆 60-100%");
        dict.put("noRestStreakPenalty", "惩罚 连续5层无火堆 60-100%");
        dict.put("shopBeforeEliteBonus", "加成 商店后接精英 100-160%");

        dict.put("hpLowPercent", "低血量线 %（默认30，低于此值保守处理）");
        dict.put("hpHighPercent", "高血量线 %（默认70，高于此值允许贪）");
        dict.put("shopGoldTarget", "商店满价值金币数（默认250）");
        dict.put("emeraldKeyBonus", "带火精英（翡翠钥匙）加成 100-200%");
        dict.put("relicSynergy", "遗物联动强度 0-200%（0=遗物完全不影响权重）");

        UIStrings strings = new UIStrings();
        strings.TEXT = new String[0];
        strings.EXTRA_TEXT = new String[0];
        strings.TEXT_DICT = dict;
        return strings;
    }
}
