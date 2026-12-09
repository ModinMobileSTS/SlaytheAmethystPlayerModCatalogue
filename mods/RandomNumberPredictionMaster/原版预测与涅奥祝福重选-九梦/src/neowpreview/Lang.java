package neowpreview;

import com.megacrit.cardcrawl.core.Settings;

/** 极少量界面文本，按当前语言给出中文或英文。 */
public final class Lang {

    private Lang() {
    }

    public static boolean zh() {
        String l = String.valueOf(Settings.language);
        return "ZHS".equals(l) || "ZHT".equals(l);
    }

    public static String undoOption() {
        // 原版事件选项文本自带方括号，这样才和原版格式一致
        return zh() ? "[更改祝福]" : "[Change Blessing]";
    }

    public static String alwaysFour() {
        return zh() ? "涅奥始终有四个选项" : "Neow always offers 4 options";
    }

    /** 涅奥选项预测开关（关掉只是不显示预测，撤回重选照旧）。 */
    public static String predictNeow() {
        return zh() ? "开启涅奥选项预测" : "Neow option preview";
    }

    public static String on() {
        return zh() ? "开" : "ON";
    }

    public static String off() {
        return zh() ? "关" : "OFF";
    }

    public static String resetDefault() {
        return zh() ? "重置为默认" : "Reset to default";
    }

    public static String sliderImage() {
        return zh() ? "图片大小" : "Image size";
    }

    /** 原版卡牌关键词提示（开／关）：关掉后不再显示「格换」「易伤」这类卡牌效果提示。 */
    public static String keywordTips() {
        return zh() ? "原版关键词提示" : "Vanilla keyword tips";
    }

    /** 叠放方向：下盖上（上下排重叠时）。 */
    public static String stackBelow() {
        return zh() ? "卡牌下盖上" : "Below covers above";
    }

    /** 叠放方向：右盖左（同行内重叠时）。 */
    public static String stackRight() {
        return zh() ? "卡牌右盖左" : "Right covers left";
    }

    /** 获得金币：{@code 金币 +N}。 */
    public static String goldGain(int gold) {
        return zh() ? "金币 +" + gold : "Gold +" + gold;
    }

    /** 获得遗物：{@code 获得遗物：X}。 */
    public static String relicGain(String name) {
        return zh() ? "获得遗物：" + name : "Relic: " + name;
    }

    /** 已拥有时改成另一件：{@code 已有 A，改为 B}。 */
    public static String relicInstead(String owned, String instead) {
        return zh() ? "已有" + owned + "，改为" + instead : "Already have " + owned + ", instead " + instead;
    }

    public static String curseYes() {
        return zh() ? "会被诅咒" : "Cursed";
    }

    public static String curseNo() {
        return zh() ? "不会被诅咒" : "Not cursed";
    }

    public static String hpLeft(int hp) {
        return zh() ? "剩 " + hp + " 血" : hp + " HP left";
    }

    public static String win() {
        return zh() ? "赢" : "Win";
    }

    public static String lose() {
        return zh() ? "输" : "Lose";
    }

    public static String ambushed() {
        return zh() ? "伏击" : "Ambush";
    }

    public static String adventurerGold() {
        return zh() ? "30 金币" : "30 gold";
    }

    public static String adventurerNothing() {
        return zh() ? "空手" : "Nothing";
    }

    public static String adventurerRelic() {
        return zh() ? "遗物" : "Relic";
    }

    public static String oozeBody(int hp, int attempt) {
        return zh() ? "剩 " + hp + " 血，需再伸手 " + attempt + " 次"
                : hp + " HP left, reach in " + attempt + " more";
    }

    public static String tomeBody(int hp, int reads) {
        return zh() ? "剩 " + hp + " 血，需再读 " + reads + " 次"
                : hp + " HP left, " + reads + " more reads";
    }

    public static String upgradeLine(String cardName) {
        return zh() ? cardName + " 被升级" : cardName + " will be upgraded";
    }

    public static String noUpgradable() {
        return zh() ? "没有可升级的牌" : "No upgradable card";
    }

    public static String skullRemaining(int runs) {
        return zh() ? "还能拿 " + runs + " 次" : runs + " more";
    }

    public static String modName() {
        return zh() ? "原版预测与涅奥祝福重选" : "Outcome Preview & Blessing Reroll";
    }

    public static String modDesc() {
        return zh()
                ? "悬停显示随机结果（涅奥祝福、变牌、随机遗物、篝火、事件），并支持涅奥祝福撤回重选。"
                : "Hover to see random outcomes (Neow, transforms, relics, campfire, events); Neow blessings can be undone and re-picked.";
    }
}
