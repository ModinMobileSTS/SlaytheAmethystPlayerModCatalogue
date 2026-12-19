package terrabundlezhs;

import basemod.BaseMod;

public final class ZhsKeywords {
    private ZhsKeywords() {
    }

    public static void registerKeywords() {
        add("怒火",
                new String[]{"criticalrage", "critical rage", "critical_rage", "怒火"},
                "可被某些卡牌消耗以发动 #y暴击 。");
        add("暴击",
                new String[]{"Crit", "crit", "暴击"},
                "如果你拥有至少等同于所列数值的 #y怒火 ，则会触发所列的额外效果，并消耗相应层数。");
        add("法力上限",
                new String[]{"Mana Capacity", "mana_capacity", "法力上限"},
                "提高你的最大 #y法力 和 #y法力回复 。");
        add("法力",
                new String[]{"Mana", "mana", "法力"},
                "由 #y魔法 牌使用的资源。");
        add("法力回复",
                new String[]{"Mana Regeneration", "mana_regeneration", "法力回复"},
                "在你的回合开始时，获得等同于你 #y法力上限 #b10% 的 #y法力 。");
        add("远程",
                new String[]{"Magic", "magic", "远程"},
                "一种使用 #y敏捷 而非 #y力量 计算伤害，并无视敌人能力的攻击类型。");
        add("魔法",
                new String[]{"Magic", "magic", "魔法"},
                "一种无视所有能力的攻击类型，包括你自己的。");
        add("扭曲现实",
                new String[]{"Antifact", "antifact", "扭曲现实"},
                "当拥有扭曲现实的生物下次尝试获得增益时，该增益会被抵消。");
        add("铭记",
                new String[]{"Retentive", "retentive", "铭记"},
                " 铭记使卡牌更难被 #y消耗 。 NL 以如下方式生效： NL #y消耗 -> #y虚无 。 NL #y虚无 -> 普通 。 NL 普通 -> #y保留 。");
        add("嘘！什么声音",
                new String[]{"Plantera_Escape", "plantera_escape", "Plantera Escape", "plantera escape", "嘘！什么声音"},
                "拾起这件遗物时，#p世纪之花 将会从塔底开始地毯式搜索，在游戏进程中每分钟完成一层。 NL 在进阶20中，她寻找的速度将会加倍。 NL 一旦 #p世纪之花 和你相距 #b3 层以内，你将会无所遁形。");
        add("植物杀手",
                new String[]{"Plantkill", "plantkill", "植物杀手"},
                "击败世纪之花的证明。");
        add("世纪花瓣",
                new String[]{"Plantera's_Blossom", "plantera's_blossom", "Plantera's Blossom", "plantera's blossom", "世纪花瓣"},
                "在进阶20中击败世纪之花。");
        add("垂钓",
                new String[]{"Fishing", "fishing", "垂钓"},
                "你遇到的下一个事件会被“制饵”替代。在第四幕中，你会钓上一些 #r奇怪的东西 。");
        add("渔翁",
                new String[]{"Fish_Revenge", "fish_revenge", "Fish Revenge", "fish revenge", "渔翁"},
                "击败猪鲨公爵的证明。");
        add("离水之鱼",
                new String[]{"Fish_Skip", "fish_skip", "Fish Skip", "fish skip", "离水之鱼"},
                "在进阶20中击败猪鲨公爵。");
        add("老人",
                new String[]{"Old Man", "Old_Man", "old man", "old_man", "老人"},
                "击败老猪鲨公爵的证明。");
        add("老年时分",
                new String[]{"Senior Moment", "Senior_Moment", "senior moment", "senior_moment", "老年时分"},
                "在进阶20中击败老猪鲨公爵。");
        add("幼苗",
                new String[]{"Seedling", "seedling", "幼苗"},
                "#y充能球 。 NL #y被动 ：获得 #b1 层 #y多层护甲 。 NL #y激发 ：获得 #b2 层 #y金属化 ，每拥有一点 #y集中 ，再获得 #b2 层。");
    }

    private static void add(String properName, String[] names, String description) {
        BaseMod.addKeyword("bingus", properName, names, description);
    }
}
