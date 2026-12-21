package spicyshopsgen;

/**
 * 商店里带词缀 / 打折遗物的出现概率与数量上限。
 * 括号里是 Spicy Shops 1.2.4 原版的数值。
 */
final class GenConfig {

    /** 词缀卡牌：每店最少张数（原版 1） */
    static final int MIN_CARD_MODS = 2;

    /** 词缀卡牌：每店最多张数（原版 4） */
    static final int MAX_CARD_MODS = 5;

    /** 词缀卡牌：在保底之上多出 1 张的三个概率阈值 */
    static final float CARD_CHANCE_1 = 0.30f;
    static final float CARD_CHANCE_2 = 0.60f;
    static final float CARD_CHANCE_3 = 0.85f;

    /** 药水：原版没带词缀的药水再掷一次，每瓶带词缀的概率（原版整体 25%） */
    static final float POTION_EXTRA_CHANCE = 0.5f;

    /** 药水：追加改词缀时选“浓缩”的概率（原版约为 60%） */
    static final float POTION_CONCENTRATED_CHANCE = 0.6f;

    /** 附带诅咒的遗物：每店数量上限（原版 1） */
    static final int MAX_CURSED_RELICS = 2;

    /** 不可辨识的遗物：每店数量上限（原版 1） */
    static final int MAX_UNIDENTIFIABLE_RELICS = 2;

    /** 遗物：每次追加尝试的成功率（原版 33%，且每类只掷一次） */
    static final float RELIC_EXTRA_CHANCE = 0.5f;

    private GenConfig() {
    }
}
