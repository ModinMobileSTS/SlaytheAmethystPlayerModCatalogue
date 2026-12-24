package evolutionmodzhs;

import basemod.BaseMod;
import com.megacrit.cardcrawl.core.Settings;

/**
 * 中文本地化所需的文本替换与关键字注册。
 * 只有在游戏语言为简/繁体中文时才会被使用。
 */
public final class ZhsText {

    private ZhsText() {
    }

    public static boolean isChinese() {
        return Settings.language == Settings.GameLanguage.ZHS || Settings.language == Settings.GameLanguage.ZHT;
    }

    /* ------------------------------------------------------------------
     * BaseMod TooltipInfo（卡牌/基因的自定义悬浮提示）
     * ------------------------------------------------------------------ */

    public static String tooltipTitle(String title) {
        if (title == null) {
            return null;
        }
        if ("Imprinted Form".equals(title)) {
            return "铭印形态";
        }
        if ("Randomized form".equals(title) || "Randomized forms".equals(title)) {
            return "随机形态";
        }
        if ("Adaptations".equals(title)) {
            return "适应";
        }
        return title;
    }

    public static String tooltipDesc(String desc) {
        if (desc == null) {
            return null;
        }
        String d = desc;
        if ("The #yForm on this card is selected the first time it is played, using the oldest channeled Gene.".equals(d)) {
            return "这张牌上的 #y形态 会在它第一次被打出时选定，此时使用你最先生成的 基因 。";
        }
        if ("The form on this card is selected when the run starts and varies from one run to another.".equals(d)) {
            return "这张牌上的形态会在本局游戏开始时选定，每局各不相同。";
        }
        if ("The forms on the cards are selected when they are created and vary from a card to another.".equals(d)) {
            return "这些牌上的形态会在它们被创建时选定，不同卡牌之间各不相同。";
        }
        if ("Channel the second Gene only if the first is present. NL Apply the effect only if both Genes are present.".equals(d)) {
            return "只有在拥有第一个 基因 时才会 生成 第二个 基因 。 NL 只有两个 基因 都存在时才会生效。";
        }
        if ("None".equals(d)) {
            return "无";
        }
        // 基因（充能球）悬浮提示：前缀与“回合开始时/结束时”提示语
        if (d.startsWith("Orb: ")) {
            d = "充能球：" + d.substring(5);
        }
        d = d.replace("At the #bstart #bof #byour #bturn and when #yEvoked: NL ",
                "在你的回合开始时以及被 #y激发 时： NL ");
        d = d.replace("At the #rend #rof #ryour #rturn and when #yEvoked: NL ",
                "在你的回合结束时以及被 #y激发 时： NL ");
        return d;
    }

    /* ------------------------------------------------------------------
     * 适应牌层数后缀（AdaptableEvoCard.updateDescription）
     * ------------------------------------------------------------------ */

    public static String adaptSuffix(String text) {
        if (text == null) {
            return null;
        }
        if (" Adaptation.".equals(text) || " Adaptations.".equals(text)) {
            return " 项适应。";
        }
        return text;
    }

    /* ------------------------------------------------------------------
     * 网格选牌提示（ChooseAdaptationAction / MutagenAction）
     * ------------------------------------------------------------------ */

    public static String gridMessage(String msg) {
        if (msg == null) {
            return null;
        }
        if (!msg.startsWith("Choose up to ") || !msg.endsWith(":")) {
            return msg;
        }
        String middle = msg.substring("Choose up to ".length(), msg.length() - 1);
        if (middle.endsWith(" genes to Channel")) {
            return "最多选择 " + middle.substring(0, middle.length() - " genes to Channel".length())
                    + " 个基因进行生成。";
        }
        if (middle.endsWith(" genes to Adapt")) {
            return "最多选择 " + middle.substring(0, middle.length() - " genes to Adapt".length())
                    + " 个基因进行适应。";
        }
        return msg;
    }

    /* ------------------------------------------------------------------
     * 模组信息面板（ModBadge）
     * ------------------------------------------------------------------ */

    public static String badgeName(String name) {
        if ("The Evolution Mod".equals(name)) {
            return "进化模组（The Evolution）";
        }
        return name;
    }

    public static String badgeDesc(String desc) {
        if ("Adds a new character to the game: The Evolution.".equals(desc)) {
            return "为游戏添加一位新角色：进化（The Evolution）。";
        }
        return desc;
    }

    /* ------------------------------------------------------------------
     * 角色文本（EvolutionCharacter）
     * ------------------------------------------------------------------ */

    public static String spireHeartText() {
        return " NL 你摆好了自己的附肢……";
    }

    public static String vampireText() {
        return "在一条昏暗的街上，你遇见几个戴着兜帽的人在进行某种黑暗的仪式。当你靠近时，他们全都同时转身面对你，让你觉得十分诡异。"
                + " 其中个子最高的一个微微一笑，露出了长长的尖牙，向你伸出了一只苍白而瘦长的手： NL "
                + "~“加入我们，姐妹。一起来感受高塔的温暖吧。”~";
    }

    /* ------------------------------------------------------------------
     * 关键字（覆盖模组原版英文注册，保持键名不变以便卡牌文本可高亮）
     * ------------------------------------------------------------------ */

    public static void registerKeywords() {
        // 带模组前缀的两个关键字：卡牌文本使用 evolutionmod:形态 / evolutionmod:适应 记号，
        // CN 渲染时会自动去掉小写前缀，显示为“形态”/“适应”。
        BaseMod.addKeyword("evolutionmod", "形态", new String[]{"形态", "form"},
                "若你已拥有该类型的 基因 ，则触发后面的效果；否则 生成 一个该类型的 基因 。");

        BaseMod.addKeyword("evolutionmod", "适应", new String[]{"适应", "adapt"},
                "消耗一个已 生成 的 基因 ，在战斗结束前把它的效果附加到这张牌上，然后将这张牌洗入你的抽牌堆。 NL 适应后的效果会尽可能以这张牌的目标为目标。");

        // 无前缀关键字：同时注册英文名与中文名，键名与模组原版一致（仅新增中文词条）
        BaseMod.addKeyword("轮换", new String[]{"shift", "轮换"},
                "将该 基因 重新放到充能球队列的末尾。");

        BaseMod.addKeyword("随机", new String[]{"randomized", "随机"},
                "随机 形态 会在卡牌被创建时选定，不同卡牌之间各不相同。");

        BaseMod.addKeyword("命运 X", new String[]{"fate", "命运"},
                "从你的抽牌堆中随机选出 X 张符合条件的牌放到抽牌堆顶，然后 预见 它们。");

        BaseMod.addKeyword("生长", new String[]{"growth", "plant", "生长"},
                "当 生长 达到 2 层时，获得 1 点能量并减少 2 层 生长 。");

        BaseMod.addKeyword("雄蜂", new String[]{"drone", "drones", "雄蜂"},
                "雄蜂 是 0 耗能的攻击牌，受 效力 加成，并具有 虚无 ，打出时 消耗 。");

        BaseMod.addKeyword("狂怒", new String[]{"rage", "狂怒"},
                "本回合中你每打出一张攻击牌，就获得相应点数的 格挡 。");

        BaseMod.addKeyword("欲望", new String[]{"lust", "欲望"},
                "使下一次攻击的基础伤害降低相应点数。");

        BaseMod.addKeyword("精力", new String[]{"vigor", "centaur", "精力"},
                "增加你下一次攻击的伤害。");

        BaseMod.addKeyword("暗影", new String[]{"shadows", "暗影"},
                "当 #y暗影 达到阈值时，每层对全体敌人造成 2 点伤害并施加 1 层 #y虚弱 。 NL 首次阈值为 1 。");

        // 让不带模组前缀的中文写法（例如卡牌文本里的“形态”“适应”）也能被识别并弹出提示
        BaseMod.addKeyword("形态", new String[]{"形态"},
                "若你已拥有该类型的 基因 ，则触发后面的效果；否则 生成 一个该类型的 基因 。");
        BaseMod.addKeyword("适应", new String[]{"适应"},
                "消耗一个已 生成 的 基因 ，在战斗结束前把它的效果附加到这张牌上，然后将这张牌洗入你的抽牌堆。 NL 适应后的效果会尽可能以这张牌的目标为目标。");
    }
}
