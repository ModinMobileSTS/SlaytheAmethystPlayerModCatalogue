package neowpreview;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.events.AbstractEvent;
import com.megacrit.cardcrawl.events.beyond.MindBloom;
import com.megacrit.cardcrawl.events.beyond.MysteriousSphere;
import com.megacrit.cardcrawl.events.beyond.SensoryStone;
import com.megacrit.cardcrawl.events.city.KnowingSkull;
import com.megacrit.cardcrawl.events.city.TheLibrary;
import com.megacrit.cardcrawl.events.city.TheMausoleum;
import com.megacrit.cardcrawl.events.exordium.BigFish;
import com.megacrit.cardcrawl.events.shrines.Bonfire;
import com.megacrit.cardcrawl.events.shrines.Designer;
import com.megacrit.cardcrawl.events.shrines.WeMeetAgain;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.helpers.PowerTip;
import com.megacrit.cardcrawl.helpers.TipHelper;
import com.megacrit.cardcrawl.helpers.input.InputHelper;
import com.megacrit.cardcrawl.potions.AbstractPotion;
import com.megacrit.cardcrawl.random.Random;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.screens.select.GridCardSelectScreen;
import com.megacrit.cardcrawl.ui.buttons.LargeDialogOptionButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 第二批事件随机预测：大鱼、篝火精灵、尖端设计师、全知头骨、心灵绽放、神秘圆球、感知石、
 * 大图书馆、陵墓、我们又见面了。
 *
 * <p>做法统一：找出原版真正调用的随机函数，用「随机数副本 + 同样的取用顺序」算出结果，
 * 或者把 {@code cardRng}/{@code cardRandomRng} 换成副本后直接调原版方法，算完立刻还原 ——
 * 不消耗游戏随机数、不改原版逻辑。</p>
 *
 * <p>提示框统一成「问答」：标题是问题（选项文本 / 卡名），正文只给结论。</p>
 */
public final class EventPreviewMore {

    /** 网格界面的一次会话，以及最近一次悬停的卡（松手后仍然保留）。 */
    private static boolean gridOpen = false;
    private static AbstractCard gridCard = null;
    /** 一次最多预测这么多个结果（全知头骨连着买的情况）。 */
    private static final int MAX_PREDICT = 10;

    private EventPreviewMore() {
    }

    /** 图像/文本事件对话框画完后调用。 */
    public static void render(SpriteBatch sb, AbstractEvent event, List<LargeDialogOptionButton> options) {
        try {
            if (event instanceof BigFish) {
                relicBox(event, options, 2, "bigfish");
            } else if (event instanceof Designer) {
                designer(sb, event, options);
            } else if (event instanceof KnowingSkull) {
                knowingSkull(sb, event, options);
            } else if (event instanceof MindBloom) {
                rareRelicOption(event, options, "mindbloom", 3);
            } else if (event instanceof MysteriousSphere) {
                rareRelicOption(event, options, "sphere", 2);
            } else if (event instanceof SensoryStone) {
                sensoryStone(sb, event, options);
            } else if (event instanceof TheLibrary) {
                library(sb, event, options);
            } else if (event instanceof TheMausoleum) {
                mausoleum(event, options);
            } else if (event instanceof WeMeetAgain) {
                weMeetAgain(event, options);
            }
        } catch (Throwable ignored) {
        }
    }

    // ------------------------------------------------------------- 大鱼

    /** 原版「打开箱子」：{@code returnRandomScreenlessRelic(returnRandomRelicTier())} + 一张 Regret。 */
    private static void relicBox(AbstractEvent event, List<LargeDialogOptionButton> options, int index, String tag) {
        if (options.size() <= index) {
            return;
        }
        if (!isHovered(options.get(index))) {
            return;
        }
        ArrayList<PowerTip> tips = PreviewCache.TIPS.get(event, tag + "|" + stateKey(), () -> {
            ArrayList<PowerTip> t = new ArrayList<>();
            t.addAll(relicTips(NeowPredictor.screenlessRelic()));
            return t;
        });
        showTips(tips);
    }

    // ------------------------------------------------------- 尖端设计师

    /**
     * 原版构造时先 {@code miscRng.randomBoolean()} 决定「调整」是升级一张还是随机升级两张；
     * 随机升级两张时走 {@code upgradeTwoRandomCards()}：
     * {@code Collections.shuffle(可升级牌, new Random(miscRng.randomLong()))} 后取前两张。
     */
    private static void designer(SpriteBatch sb, AbstractEvent event, List<LargeDialogOptionButton> options) {
        if (options.size() < 4) {
            return;
        }
        int hovered = hoveredIndex(options, 4);
        if (hovered < 0) {
            return;
        }
        LargeDialogOptionButton button = options.get(hovered);
        if (hovered == 3) {
            Object hpLoss = Reflect.get(event, "hpLoss");
            if (hpLoss instanceof Integer) {
                String hp = hpAfter(((Integer) hpLoss).intValue());
                if (hp != null) {
                    ArrayList<PowerTip> tips = new ArrayList<>();
                    tips.add(new PowerTip(Designer.NAME, hp));
                    showTips(tips);
                }
            }
            return;
        }
        if (hovered != 0 || !Boolean.FALSE.equals(Reflect.get(event, "adjustmentUpgradesOne"))) {
            return;
        }
        List<List<AbstractCard>> rows = PreviewCache.CARDS.get(event, "designer|" + stateKey(),
                () -> rows(designerUpgrades()));
        drawCardRows(sb, rows);
    }

    /** 复刻 Designer.upgradeTwoRandomCards()：只会升级，不消耗别的随机数。 */
    private static List<AbstractCard> designerUpgrades() {
        List<AbstractCard> out = new ArrayList<>();
        AbstractPlayer player = AbstractDungeon.player;
        Random rng = AbstractDungeon.miscRng;
        if (player == null || player.masterDeck == null || rng == null) {
            return out;
        }
        List<AbstractCard> upgradable = new ArrayList<>();
        for (AbstractCard card : player.masterDeck.group) {
            if (card != null && card.canUpgrade()) {
                upgradable.add(card);
            }
        }
        if (upgradable.isEmpty()) {
            return out;
        }
        long seed;
        try {
            seed = rng.copy().randomLong();
        } catch (Throwable t) {
            return out;
        }
        Collections.shuffle(upgradable, new java.util.Random(seed));
        int take = Math.min(upgradable.size(), 2);
        for (int i = 0; i < take; ++i) {
            AbstractCard copy = upgradable.get(i).makeStatEquivalentCopy();
            if (copy.canUpgrade()) {
                copy.upgrade();
            }
            out.add(copy);
        }
        return out;
    }

    // --------------------------------------------------------- 全知头骨

    /**
     * 原版「问一句」的奖励：药水走 {@code PotionHelper.getRandomPotion()}（potionRng），
     * 卡牌走 {@code AbstractDungeon.returnColorlessCard(UNCOMMON)}（卡池随机）。
     * 多次购买时两串随机数互不干扰，所以能按顺序预测接下来若干次。
     */
    private static void knowingSkull(SpriteBatch sb, AbstractEvent event, List<LargeDialogOptionButton> options) {
        if (options.size() < 4) {
            return;
        }
        int hovered = hoveredIndex(options, 4);
        if (hovered < 0) {
            return;
        }
        AbstractPlayer player = AbstractDungeon.player;
        int reserve = intField(event, "leaveCost", 6);
        int hp = player == null ? 0 : player.currentHealth;
        if (hovered == 0) {
            if (player != null && player.hasRelic("Sozu")) {
                return;
            }
            int runs = affordableRuns(intField(event, "potionCost", 6), hp, reserve);
            int count = Math.min(MAX_PREDICT, Math.max(1, runs));
            ArrayList<PowerTip> tips = PreviewCache.TIPS.get(event,
                    "skullpotion|" + count + "|" + runs + "|" + stateKey(), () -> {
                        ArrayList<PowerTip> t = new ArrayList<>();
                        t.add(new PowerTip(KnowingSkull.NAME, Lang.skullRemaining(runs)));
                        if (runs > 0) {
                            for (AbstractPotion potion : NeowPredictor.randomPotions(count)) {
                                if (potion != null) {
                                    t.add(new PowerTip(potion.name, potion.description));
                                }
                            }
                        }
                        return t;
                    });
            showTips(tips);
        } else if (hovered == 1) {
            int runs = affordableRuns(intField(event, "goldCost", 6), hp, reserve);
            ArrayList<PowerTip> tips = new ArrayList<>();
            tips.add(new PowerTip(KnowingSkull.NAME, Lang.skullRemaining(runs)));
            showTips(tips);
        } else if (hovered == 2) {
            int runs = affordableRuns(intField(event, "cardCost", 6), hp, reserve);
            int count = Math.min(MAX_PREDICT, Math.max(1, runs));
            List<List<AbstractCard>> rows = PreviewCache.CARDS.get(event,
                    "skullcard|" + count + "|" + runs + "|" + stateKey(),
                    () -> rowsSplit(runs > 0 ? colorlessUncommons(count) : new ArrayList<>(), 5));
            drawCardRows(sb, rows);
            ArrayList<PowerTip> tips = new ArrayList<>();
            tips.add(new PowerTip(KnowingSkull.NAME, Lang.skullRemaining(runs)));
            showTips(tips);
        } else if (hovered == 3) {
            String hpText = hpAfter(reserve);
            if (hpText != null) {
                ArrayList<PowerTip> tips = new ArrayList<>();
                tips.add(new PowerTip(KnowingSkull.NAME, hpText));
                showTips(tips);
            }
        }
    }

    /** 还能买几次：每次买完这种奖励，这种奖励的代价 +1；离去固定要留 reserve 点血，且不能把自己买死。 */
    private static int affordableRuns(int cost, int hp, int reserve) {
        int pool = hp - Math.max(0, reserve);
        int runs = 0;
        int next = Math.max(1, cost);
        while (pool - next >= 1) {
            pool -= next;
            next += 1;
            ++runs;
        }
        return runs;
    }

    private static int intField(Object target, String name, int fallback) {
        Object value = Reflect.get(target, name);
        return value instanceof Integer ? ((Integer) value).intValue() : fallback;
    }

    /** 原版 {@code returnColorlessCard(UNCOMMON)}：把两个卡牌随机数换成副本再照原样连着调。 */
    private static List<AbstractCard> colorlessUncommons(int count) {
        List<AbstractCard> out = new ArrayList<>();
        Random cardRng = AbstractDungeon.cardRng;
        Random cardRandomRng = AbstractDungeon.cardRandomRng;
        try {
            if (cardRng != null) {
                AbstractDungeon.cardRng = cardRng.copy();
            }
            if (cardRandomRng != null) {
                AbstractDungeon.cardRandomRng = cardRandomRng.copy();
            }
            for (int i = 0; i < count; ++i) {
                AbstractCard card = AbstractDungeon.returnColorlessCard(AbstractCard.CardRarity.UNCOMMON);
                if (card == null) {
                    break;
                }
                out.add(card.makeCopy());
            }
        } catch (Throwable ignored) {
        } finally {
            AbstractDungeon.cardRng = cardRng;
            AbstractDungeon.cardRandomRng = cardRandomRng;
        }
        return out;
    }

    // --------------------------------------------------------- 心灵绽放

    /** 原版「战斗」分支：奖励里放了一件 {@code returnRandomRelic(RARE)}。 */
    private static void rareRelicOption(AbstractEvent event, List<LargeDialogOptionButton> options, String tag,
                                        int minOptions) {
        if (options.size() < minOptions) {
            return;
        }
        if (!isHovered(options.get(0))) {
            return;
        }
        boolean screenless = "sphere".equals(tag);
        ArrayList<PowerTip> tips = PreviewCache.TIPS.get(event, tag + "|" + stateKey(), () -> {
            ArrayList<PowerTip> t = new ArrayList<>();
            AbstractRelic relic = screenless
                    ? NeowPredictor.screenlessRelic(AbstractRelic.RelicTier.RARE)
                    : NeowPredictor.relic(AbstractRelic.RelicTier.RARE);
            t.addAll(relicTips(relic));
            return t;
        });
        showTips(tips);
    }

    // --------------------------------------------------------- 感知石

    /**
     * 原版三个回忆分别给 1、2、3 份无色卡牌奖励（{@code new RewardItem(CardColor.COLORLESS)}），
     * 每份奖励 = 一组卡里选一张；一次拿三份就是三行。
     */
    private static void sensoryStone(SpriteBatch sb, AbstractEvent event, List<LargeDialogOptionButton> options) {
        if (options.size() < 3) {
            return;
        }
        int hovered = hoveredIndex(options, 3);
        if (hovered < 0) {
            return;
        }
        int groups = hovered + 1;
        List<List<AbstractCard>> rows = PreviewCache.CARDS.get(event, "sensory|" + groups + "|" + stateKey(),
                () -> colorlessRewardGroups(groups));
        // 每行放两组：选 1/2/3 组时就排成 1/1/2 行
        drawGroupRows(sb, rows, 2);
    }

    /**
     * 复刻 {@code AbstractDungeon.getColorlessRewardCards()}（原版给无色卡奖励用的就是它），
     * 逐组连着算，随机数用副本，顺带把会写进静态状态的卡牌稀有度计数还原。
     */
    private static List<List<AbstractCard>> colorlessRewardGroups(int groups) {
        List<List<AbstractCard>> rows = new ArrayList<>();
        Random cardRng = AbstractDungeon.cardRng;
        Random cardRandomRng = AbstractDungeon.cardRandomRng;
        int blizz = AbstractDungeon.cardBlizzRandomizer;
        try {
            if (cardRng != null) {
                AbstractDungeon.cardRng = cardRng.copy();
            }
            if (cardRandomRng != null) {
                AbstractDungeon.cardRandomRng = cardRandomRng.copy();
            }
            for (int i = 0; i < groups; ++i) {
                ArrayList<?> reward = AbstractDungeon.getColorlessRewardCards();
                if (reward == null) {
                    break;
                }
                List<AbstractCard> row = new ArrayList<>();
                for (Object o : reward) {
                    if (o instanceof AbstractCard) {
                        row.add((AbstractCard) o);
                    }
                }
                rows.add(row);
            }
        } catch (Throwable ignored) {
        } finally {
            AbstractDungeon.cardRng = cardRng;
            AbstractDungeon.cardRandomRng = cardRandomRng;
            AbstractDungeon.cardBlizzRandomizer = blizz;
        }
        return rows;
    }

    // --------------------------------------------------------- 大图书馆

    /** 原版「阅读」：连续 {@code getCard(rollRarity())} 抽 20 张（同 ID 重抽），进网格让你选一张。 */
    private static void library(SpriteBatch sb, AbstractEvent event, List<LargeDialogOptionButton> options) {
        Object screenNum = Reflect.get(event, "screenNum");
        if (!(screenNum instanceof Integer) || ((Integer) screenNum).intValue() != 0 || options.size() < 2) {
            return;
        }
        if (!isHovered(options.get(0))) {
            return;
        }
        List<List<AbstractCard>> rows = PreviewCache.CARDS.get(event, "library|" + stateKey(),
                () -> rowsFit(libraryCards(), 1));
        drawCardRows(sb, rows);
    }

    private static List<AbstractCard> libraryCards() {
        List<AbstractCard> out = new ArrayList<>();
        Random cardRng = AbstractDungeon.cardRng;
        Random cardRandomRng = AbstractDungeon.cardRandomRng;
        try {
            if (cardRng != null) {
                AbstractDungeon.cardRng = cardRng.copy();
            }
            if (cardRandomRng != null) {
                AbstractDungeon.cardRandomRng = cardRandomRng.copy();
            }
            for (int i = 0; i < 20; ++i) {
                AbstractCard card = AbstractDungeon.getCard(AbstractDungeon.rollRarity());
                if (card == null) {
                    break;
                }
                card = card.makeCopy();
                int guard = 0;
                while (containsId(out, card.cardID) && guard++ < 200) {
                    card = AbstractDungeon.getCard(AbstractDungeon.rollRarity());
                    if (card == null) {
                        break;
                    }
                    card = card.makeCopy();
                }
                if (card != null) {
                    out.add(card);
                }
            }
        } catch (Throwable ignored) {
        } finally {
            AbstractDungeon.cardRng = cardRng;
            AbstractDungeon.cardRandomRng = cardRandomRng;
        }
        return out;
    }

    private static boolean containsId(List<AbstractCard> cards, String id) {
        for (AbstractCard card : cards) {
            if (card != null && card.cardID != null && card.cardID.equals(id)) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------- 陵墓

    /**
     * 原版「打开」：先 {@code miscRng.randomBoolean()} 决定会不会多拿一张 Writhe（飞升 15 起必中），
     * 再 {@code returnRandomScreenlessRelic(returnRandomRelicTier())} 给一件遗物。
     */
    private static void mausoleum(AbstractEvent event, List<LargeDialogOptionButton> options) {
        if (options.size() < 2) {
            return;
        }
        LargeDialogOptionButton button = options.get(0);
        if (!isHovered(button)) {
            return;
        }
        ArrayList<PowerTip> tips = PreviewCache.TIPS.get(event, "mausoleum|" + stateKey(), () -> {
            ArrayList<PowerTip> t = new ArrayList<>();
            boolean cursed;
            Random rng = AbstractDungeon.miscRng;
            if (AbstractDungeon.ascensionLevel >= 15) {
                cursed = true;
            } else {
                cursed = rng != null && rng.copy().randomBoolean();
            }
            t.add(new PowerTip(TheMausoleum.NAME, cursed ? Lang.curseYes() : Lang.curseNo()));
            t.addAll(relicTips(NeowPredictor.screenlessRelic()));
            return t;
        });
        showTips(tips);
    }

    // ----------------------------------------------------- 我们又见面了

    /** 原版三个交易选项都走 {@code relicReward()} → {@code returnRandomScreenlessRelic(returnRandomRelicTier())}。 */
    private static void weMeetAgain(AbstractEvent event, List<LargeDialogOptionButton> options) {
        if (options.size() < 3) {
            return;
        }
        int hovered = hoveredIndex(options, 3);
        if (hovered < 0) {
            return;
        }
        ArrayList<PowerTip> tips = PreviewCache.TIPS.get(event, "wemeet|" + hovered + "|" + stateKey(), () -> {
            ArrayList<PowerTip> t = new ArrayList<>();
            t.addAll(relicTips(NeowPredictor.screenlessRelic()));
            return t;
        });
        showTips(tips);
    }

    // ------------------------------------------------- 网格里的预览

    /**
     * 网格选牌界面的预测：篝火精灵献祭、尖端设计师的全套服务。
     *
     * <p>在 {@code GridCardSelectScreen.render} 之前调用，这样提示框先排进队列，
     * 不会被原版的卡牌提示顶掉；并且记住最近悬停过的牌，松手后文字仍然留着。</p>
     */
    public static void renderGrid(SpriteBatch sb) {
        try {
            if (AbstractDungeon.screen != AbstractDungeon.CurrentScreen.GRID) {
                gridOpen = false;
                gridCard = null;
                return;
            }
            GridCardSelectScreen grid = AbstractDungeon.gridSelectScreen;
            if (grid == null) {
                return;
            }
            if (!gridOpen) {
                gridOpen = true;
                gridCard = null;
            }
            AbstractRoom room = AbstractDungeon.getCurrRoom();
            if (room == null) {
                return;
            }
            AbstractCard hovered = (AbstractCard) Reflect.get(grid, "hoveredCard");
            boolean hovering = hovered != null && hovered.hb != null && hovered.hb.hovered;
            if (hovering) {
                gridCard = hovered;
            }
            if (gridCard == null) {
                return;
            }
            if (room.event instanceof Bonfire) {
                bonfireTip(room.event, gridCard);
            }
        } catch (Throwable ignored) {
        }
    }

    /** 网格界面上的卡面预览（画在网格之上，所以在 render 后缀里调用）。 */
    public static void renderGridCard(SpriteBatch sb) {
        try {
            if (AbstractDungeon.screen != AbstractDungeon.CurrentScreen.GRID || gridCard == null) {
                return;
            }
            AbstractRoom room = AbstractDungeon.getCurrRoom();
            if (room == null || !(room.event instanceof Designer)) {
                return;
            }
            designerGridTip(sb, room.event, gridCard);
        } catch (Throwable ignored) {
        }
    }

    /**
     * 篝火精灵的奖励只取决于「献上的牌的稀有度」（原版 setReward）：
     * 诅咒→Spirit Poop、基础→没有、普通/特殊→回 5 血、罕见→回满、稀有→回满 + 最大生命 +10。
     * 文字直接用原版 DESCRIPTIONS。
     */
    private static void bonfireTip(AbstractEvent event, AbstractCard card) {
        String key = "bonfire|" + card.cardID + "|" + card.rarity + "|" + hpKey();
        ArrayList<PowerTip> tips = PreviewCache.TIPS.get(event, key, () -> {
            ArrayList<PowerTip> t = new ArrayList<>();
            String body = bonfireBody(card.rarity);
            if (body == null) {
                return t;
            }
            t.add(new PowerTip(card.name, body));
            return t;
        });
        showTips(tips);
    }

    private static String bonfireBody(AbstractCard.CardRarity rarity) {
        switch (rarity) {
            case CURSE:
                return Bonfire.DESCRIPTIONS[3];
            case BASIC:
                return Bonfire.DESCRIPTIONS[4];
            case COMMON:
            case SPECIAL:
                return Bonfire.DESCRIPTIONS[5];
            case UNCOMMON:
                return Bonfire.DESCRIPTIONS[6];
            case RARE:
                return Bonfire.DESCRIPTIONS[7];
            default:
                return null;
        }
    }

    /**
     * 尖端设计师「全套服务」：先移除你选的那张，再
     * {@code Collections.shuffle(剩余可升级牌, new Random(miscRng.randomLong()))} 升级第一张。
     * 这里把「悬停的这张被移除」之后的结果算出来，只用文字说清会被升级的是哪张。
     */
    private static void designerGridTip(SpriteBatch sb, AbstractEvent event, AbstractCard card) {
        Object option = Reflect.get(event, "option");
        if (option == null || !String.valueOf(option).contains("REMOVE_AND_UPGRADE")) {
            return;
        }
        List<AbstractCard> predicted = PreviewCache.CARDS.get(event,
                "designergrid|" + card.cardID + "|" + stateKey(),
                () -> designerFullServiceUpgrade(card));
        if (predicted.isEmpty() || predicted.get(0) == null) {
            return;
        }
        drawBeside(sb, card, predicted.get(0));
    }

    private static List<AbstractCard> designerFullServiceUpgrade(AbstractCard removed) {
        List<AbstractCard> out = new ArrayList<>();
        AbstractPlayer player = AbstractDungeon.player;
        Random rng = AbstractDungeon.miscRng;
        if (player == null || player.masterDeck == null || rng == null || removed == null) {
            return out;
        }
        List<AbstractCard> upgradable = new ArrayList<>();
        for (AbstractCard card : player.masterDeck.group) {
            if (card != null && card != removed && card.canUpgrade()) {
                upgradable.add(card);
            }
        }
        if (upgradable.isEmpty()) {
            return out;
        }
        long seed;
        try {
            seed = rng.copy().randomLong();
        } catch (Throwable t) {
            return out;
        }
        Collections.shuffle(upgradable, new java.util.Random(seed));
        AbstractCard copy = upgradable.get(0).makeStatEquivalentCopy();
        if (copy.canUpgrade()) {
            copy.upgrade();
        }
        out.add(copy);
        return out;
    }

    // ---------------------------------------------------------------- 工具

    private static String stateKey() {
        AbstractPlayer player = AbstractDungeon.player;
        String hp = player == null ? "?" : String.valueOf(player.currentHealth);
        String gold = player == null ? "?" : String.valueOf(player.gold);
        return AbstractDungeon.floorNum + "/" + hp + "/" + gold;
    }

    private static String hpKey() {
        AbstractPlayer player = AbstractDungeon.player;
        return player == null ? "?" : String.valueOf(player.currentHealth);
    }

    private static boolean isHovered(LargeDialogOptionButton button) {
        return button != null && button.hb != null && !button.isDisabled && button.hb.hovered;
    }

    private static int hoveredIndex(List<LargeDialogOptionButton> options, int count) {
        for (int i = 0; i < count && i < options.size(); ++i) {
            if (isHovered(options.get(i))) {
                return i;
            }
        }
        return -1;
    }

    private static String hpAfter(int damage) {
        AbstractPlayer player = AbstractDungeon.player;
        if (player == null) {
            return null;
        }
        int left = player.currentHealth - Math.max(0, damage);
        if (left < 0) {
            left = 0;
        }
        return Lang.hpLeft(left);
    }

    private static ArrayList<PowerTip> relicTips(AbstractRelic relic) {
        ArrayList<PowerTip> tips = new ArrayList<>();
        if (relic == null) {
            return tips;
        }
        String desc = relic.description;
        if (desc == null || desc.trim().isEmpty()) {
            if (relic.tips != null) {
                for (PowerTip tip : relic.tips) {
                    if (tip != null) {
                        tips.add(tip);
                    }
                }
            }
            return tips;
        }
        if (relic.img != null) {
            tips.add(new PowerTip(relic.name, desc, relic.img));
        } else {
            tips.add(new PowerTip(relic.name, desc));
        }
        return tips;
    }

    private static void showTips(ArrayList<PowerTip> tips) {
        if (tips == null || tips.isEmpty()) {
            return;
        }
        float y = (float) InputHelper.mY + TipHelper.calculateToAvoidOffscreen(tips, InputHelper.mY);
        TipHelper.queuePowerTips(470.0f * Settings.scale, y, tips);
    }

    private static List<List<AbstractCard>> rows(List<AbstractCard> cards) {
        List<List<AbstractCard>> rows = new ArrayList<>();
        if (cards != null && !cards.isEmpty()) {
            rows.add(cards);
        }
        return rows;
    }

    /**
     * 按「图片大小」设置能放下几张来分行：卡面保持设置里的尺寸，只折成多行，
     * 不再为了塞进一行而整体缩小（大图书馆一次 20 张）。
     */
    private static List<List<AbstractCard>> rowsFit(List<AbstractCard> cards) {
        return rowsFit(cards, 0);
    }

    /**
     * 同上，但每行多塞 {@code extraPerRow} 张。
     *
     * <p>大图书馆要「每行再多一张」：多出来的那张靠 {@code drawCardRows} 压缩行内间距
     * （必要时轻微重叠）来放下，卡面尺寸不变。</p>
     */
    private static List<List<AbstractCard>> rowsFit(List<AbstractCard> cards, int extraPerRow) {
        if (cards == null || cards.isEmpty()) {
            return new ArrayList<>();
        }
        float imageScale = Config.imageScale();
        float gap = 8.0f * Settings.scale;
        float maxW = Layout.bodyWidth();
        float cardW = AbstractCard.IMG_WIDTH * imageScale;
        int perRow = Math.max(1, (int) Math.floor((maxW + gap) / (cardW + gap)))
                + Math.max(0, extraPerRow);
        return rowsSplit(cards, perRow);
    }

    /** 每行最多 perRow 张，拆成多行（全知头骨一次预测 10 张时就是两行）。 */
    private static List<List<AbstractCard>> rowsSplit(List<AbstractCard> cards, int perRow) {
        List<List<AbstractCard>> rows = new ArrayList<>();
        if (cards == null || cards.isEmpty()) {
            return rows;
        }
        int per = Math.max(1, perRow);
        List<AbstractCard> current = new ArrayList<>();
        for (AbstractCard card : cards) {
            current.add(card);
            if (current.size() >= per) {
                rows.add(current);
                current = new ArrayList<>();
            }
        }
        if (!current.isEmpty()) {
            rows.add(current);
        }
        return rows;
    }

    /**
     * 把结果卡面悬浮在悬停牌的正上方（放不下翻到正下方）。
     *
     * <p>摆法统一交给 {@link TransformPredictor#drawBesideCard}，避免两处各写一套算法后叉开；
     * 左右两侧不能画，那里是原版关键词提示的地盘。</p>
     */
    private static void drawBeside(SpriteBatch sb, AbstractCard origin, AbstractCard predicted) {
        TransformPredictor.drawBesideCard(sb, origin, predicted);
    }

    /**
     * 把多组卡面按「每行放几组」摆开：组内紧凑、组与组之间留大一点的缝。
     * 感知石选 1/2/3 组时就排成 1/1/2 行。
     */
    private static void drawGroupRows(SpriteBatch sb, List<List<AbstractCard>> groups, int groupsPerRow) {
        if (sb == null || groups == null || groups.isEmpty() || groupsPerRow <= 0) {
            return;
        }
        List<List<List<AbstractCard>>> rows = new ArrayList<>();
        List<List<AbstractCard>> current = new ArrayList<>();
        for (List<AbstractCard> group : groups) {
            if (group == null || group.isEmpty()) {
                continue;
            }
            current.add(group);
            if (current.size() >= groupsPerRow) {
                rows.add(current);
                current = new ArrayList<>();
            }
        }
        if (!current.isEmpty()) {
            rows.add(current);
        }
        if (rows.isEmpty()) {
            return;
        }
        // 组内：卡牌边缘互相重叠（像摊开的一叠牌，省宽度）；组与组之间依旧留缝
        float gap = -GROUP_OVERLAP * AbstractCard.IMG_WIDTH * Config.imageScale();
        float groupGap = 34.0f * Settings.scale;
        float rowGap = 12.0f * Settings.scale;
        // 安全区：卡牌本体落在 X 0.08–0.92、Y 0.08–0.92 内（见 Layout）
        float maxW = Layout.bodyWidth();
        float maxH = Layout.bodyHeight();
        float scale = Config.imageScale();
        for (List<List<AbstractCard>> row : rows) {
            int count = 0;
            float fixed = 0.0f;
            for (int i = 0; i < row.size(); ++i) {
                List<AbstractCard> group = row.get(i);
                count += group.size();
                fixed += Math.max(0, group.size() - 1) * gap;
                if (i > 0) {
                    fixed += groupGap;
                }
            }
            if (count > 0) {
                scale = Math.min(scale, Math.max(0.05f, (maxW - fixed) / (count * AbstractCard.IMG_WIDTH)));
            }
        }
        scale = Math.min(scale, Math.max(0.05f,
                (maxH - (rows.size() - 1) * rowGap) / (rows.size() * AbstractCard.IMG_HEIGHT)));
        float w = AbstractCard.IMG_WIDTH * scale;
        float h = AbstractCard.IMG_HEIGHT * scale;
        float totalH = rows.size() * h + (rows.size() - 1) * rowGap;
        float top = (Layout.cardBottom() + Layout.cardTopLimit()) * 0.5f + totalH * 0.5f;
        sb.setColor(Color.WHITE);
        // 逻辑顺序：左上为第 1 组，本行从左到右，然后下一行。
        // 绘制顺序：组内按「右盖左」（默认从左往右画），行与行按「下盖上」（默认从上往下画）。
        boolean belowCovers = Config.stackBelow();
        boolean rightCovers = Config.stackRight();
        for (int ri = 0; ri < rows.size(); ++ri) {
            int r = belowCovers ? ri : rows.size() - 1 - ri;
            List<List<AbstractCard>> row = rows.get(r);
            float rowW = 0.0f;
            for (int i = 0; i < row.size(); ++i) {
                List<AbstractCard> group = row.get(i);
                rowW += group.size() * w + Math.max(0, group.size() - 1) * gap;
                if (i > 0) {
                    rowW += groupGap;
                }
            }
            float groupLeft = (Layout.cardLeft() + Layout.cardRight()) * 0.5f - rowW * 0.5f;
            float cy = top - r * (h + rowGap) - h * 0.5f;
            for (int i = 0; i < row.size(); ++i) {
                List<AbstractCard> group = row.get(i);
                if (i > 0) {
                    groupLeft += groupGap;
                }
                for (int k = 0; k < group.size(); ++k) {
                    int j = rightCovers ? k : group.size() - 1 - k;
                    AbstractCard card = group.get(j);
                    if (card != null) {
                        card.current_x = groupLeft + w * 0.5f + j * (w + gap);
                        card.current_y = cy;
                        card.drawScale = scale;
                        card.targetDrawScale = scale;
                        card.angle = 0.0f;
                        card.render(sb);
                    }
                }
                groupLeft += group.size() * w + Math.max(0, group.size() - 1) * gap;
            }
        }
    }

    /** 行内卡面之间最少要留的缝隙：卡面不重叠，且至少有这么宽的空隙。 */
    private static final float MIN_ROW_GAP = 6.0f;

    /** 同一组内相邻卡面互相压掉自身宽度的比例（像摊开的一登牌），组与组之间不重叠。 */
    private static final float GROUP_OVERLAP = 0.10f;

    /** 溢出「还有更多」的半卡面：横向重叠量的下限 / 上限（占卡宽）。 */
    private static final float MIN_PEEK_OVERLAP = 0.10f;
    private static final float MAX_PEEK_OVERLAP = 0.40f;

    /** 半卡面相对最后一张整卡往上抬的高度（占卡高），抬起来才看得出「后面还有牌」。 */
    private static final float PEEK_RISE = 0.08f;

    /** 上下排允许的最大重叠（占卡高）：正常缝隙放不下时才允许压，最多 40%。 */
    private static final float MAX_ROW_OVERLAP = 0.40f;

    /** 半卡面的虚化色：压一层半透明暗色，弱化这张「预告牌」不抢主体。 */
    private static final Color PEEK_DIM = new Color(0.05f, 0.05f, 0.07f, 0.42f);

    private static void drawCardRows(SpriteBatch sb, List<List<AbstractCard>> rows) {
        drawCardRows(sb, rows, 1.0f);
    }

    /**
     * 把一串卡面排进安全区（见 {@link Layout}）：安全区只决定「摆在哪」，
     * 卡面尺寸仍然只由「图片大小」决定，不为了一行塞完而整体缩小。
     *
     * <ol>
     *   <li>先算一行最多能放几张：卡面之间<b>不重叠</b>，且至少留 {@link #MIN_ROW_GAP} 的缝；
     *       行内多余宽度均分成间距（最多 8px，不会为了撑满而拉得很散）。</li>
     *   <li>一行放不下就往上/下<b>加行</b>，整块在安全区里居中。</li>
     *   <li>行间距优先留 12px 的缝；放不下时允许上下排重叠，最多压掉 40% 卡高。</li>
     *   <li>连重叠也塞不下时，在最后一排右侧叠一张<b>半卡面</b>表示「还有更多」：往左上抬 16% 卡高、
     *       横向只重叠 10%～40%（按剩余空间自动取），并压一层半透明暗色虚化；
     *       连 40% 重叠都放不下就少画一张整卡（往前进一张），绝不让卡面出安全区。</li>
     * </ol>
     *
     * @param maxScale 额外压小的上限（个别事件想画小一点时用，仍不会超过「图片大小」）
     */
    private static void drawCardRows(SpriteBatch sb, List<List<AbstractCard>> rows, float maxScale) {
        if (sb == null || rows == null || rows.isEmpty()) {
            return;
        }
        List<AbstractCard> cards = new ArrayList<>();
        for (List<AbstractCard> row : rows) {
            if (row == null) {
                continue;
            }
            for (AbstractCard card : row) {
                if (card != null) {
                    cards.add(card);
                }
            }
        }
        if (cards.isEmpty()) {
            return;
        }
        float scale = Math.min(Config.imageScale(), maxScale);
        float w = AbstractCard.IMG_WIDTH * scale;
        float h = AbstractCard.IMG_HEIGHT * scale;
        float minGap = MIN_ROW_GAP * Settings.scale;
        float rowGap = 12.0f * Settings.scale;
        float left = Layout.cardLeft();
        float right = Layout.cardRight();
        float availW = right - left;
        float availH = Layout.bodyHeight();

        // 一行最多几张：卡面不重叠，且至少留 minGap
        int perRow = Math.max(1, (int) Math.floor((availW + minGap) / (w + minGap)));
        // 能排几行：先按正常缝隙算，不够再允许上下排重叠（最多压 40% 卡高）
        int maxRowsGap = Math.max(1, (int) Math.floor((availH + rowGap) / (h + rowGap)));
        int maxRowsOverlap = Math.max(1, (int) Math.floor(
                (availH / h - MAX_ROW_OVERLAP) / (1.0f - MAX_ROW_OVERLAP)));
        int maxRows = Math.max(maxRowsGap, maxRowsOverlap);
        int visible = Math.min(cards.size(), perRow * maxRows);
        boolean overflow = visible < cards.size();
        float gap = perRow > 1
                ? Math.max(minGap, Math.min(8.0f * Settings.scale, (availW - perRow * w) / (perRow - 1)))
                : 0.0f;

        // 溢出时最后一排右侧还要再站一张「半卡面」；连 40% 重叠都放不下就少画一张整卡（往前进一张）
        int rowCount = (visible + perRow - 1) / perRow;
        while (overflow && visible > 1) {
            int lastRowCount = visible - (rowCount - 1) * perRow;
            float lastRowW = lastRowCount * w + Math.max(0, lastRowCount - 1) * gap;
            float slack = (availW - lastRowW) * 0.5f;
            if (lastRowCount <= 1 || slack >= (1.0f - MAX_PEEK_OVERLAP) * w) {
                break;
            }
            --visible;
            rowCount = (visible + perRow - 1) / perRow;
        }

        // 行间距：正常缝隙放不下时允许向上重叠（负间距），最多压 40% 卡高
        float spacing = rowCount > 1
                ? Math.max(-MAX_ROW_OVERLAP * h,
                        Math.min(rowGap, (availH - rowCount * h) / (rowCount - 1)))
                : 0.0f;
        float totalH = rowCount * h + (rowCount - 1) * spacing;
        float top = Layout.clampCenterY((Layout.cardBottom() + Layout.cardTopLimit()) * 0.5f, totalH)
                + totalH * 0.5f;

        // 位置先算好：逻辑顺序永远是「左上第 1 张 → 本行从左到右 → 下一行」，
        // 半卡面代表紧接着的下一张。至于「谁盖谁」，先把每一行当作一个整体比上下，
        // 再在行内比左右（两个方向各由设置里的一项单独控制）。
        float[] rowLeft = new float[rowCount];
        float[] rowWidth = new float[rowCount];
        float[] rowCenterY = new float[rowCount];
        int[] rowCards = new int[rowCount];
        for (int r = 0; r < rowCount; ++r) {
            int from = r * perRow;
            int count = Math.max(0, Math.min(visible, from + perRow) - from);
            rowCards[r] = count;
            rowWidth[r] = count * w + Math.max(0, count - 1) * gap;
            rowLeft[r] = (left + right) * 0.5f - rowWidth[r] * 0.5f;
            rowCenterY[r] = top - r * (h + spacing) - h * 0.5f;
        }
        // 外层「行」、内层「列」：一行的所有卡画完再画下一行。
        // 「下盖上」= 从上往下画（后画的下排压上排）；「右盖左」= 行内从左往右画（后画的右卡压左卡）。
        boolean belowCovers = Config.stackBelow();
        boolean rightCovers = Config.stackRight();
        sb.setColor(Color.WHITE);
        for (int ri = 0; ri < rowCount; ++ri) {
            int r = belowCovers ? ri : rowCount - 1 - ri;
            for (int ci = 0; ci < perRow; ++ci) {
                int col = rightCovers ? ci : perRow - 1 - ci;
                if (col >= rowCards[r]) {
                    continue;
                }
                int index = r * perRow + col;
                if (index >= visible) {
                    continue;
                }
                // 半卡面就在它前面那张整卡之前画，随后被整卡盖住重叠部分
                if (overflow && index == visible - 1) {
                    drawPeek(sb, cards.get(visible), rowLeft[r] + rowWidth[r], rowCenterY[r], w, h,
                            (availW - rowWidth[r]) * 0.5f, scale);
                }
                paintCard(sb, cards.get(index), rowLeft[r] + w * 0.5f + col * (w + gap),
                        rowCenterY[r], scale);
            }
        }
    }

    /**
     * 画「还有更多」的半卡面：贴最后一排右侧、往上抬 {@link #PEEK_RISE} 卡高，
     * 与最后一张卡横向重叠 {@link #MIN_PEEK_OVERLAP}～{@link #MAX_PEEK_OVERLAP}（按剩余空间自动取），
     * 再压一层半透明暗色做虚化。必须先画它，随后整卡盖住重叠部分，于是只露出右上角那一块。
     *
     * @param lastCardRight 最后一张整卡的右边缘
     * @param slack         最后一排右侧剩下的宽度
     */
    private static void drawPeek(SpriteBatch sb, AbstractCard card, float lastCardRight, float centerY,
            float w, float h, float slack, float scale) {
        // 剩余空间越少，压得越多；夹在 10%～40% 之间
        float overlap = Math.max(MIN_PEEK_OVERLAP, Math.min(MAX_PEEK_OVERLAP, 1.0f - slack / w));
        float cx = lastCardRight + (0.5f - overlap) * w;
        float cy = Math.min(centerY + PEEK_RISE * h, Layout.cardTopLimit() - h * 0.5f);
        paintCard(sb, card, cx, cy, scale);
        sb.setColor(PEEK_DIM);
        sb.draw(ImageMaster.WHITE_SQUARE_IMG, cx - w * 0.5f, cy - h * 0.5f, w, h);
        sb.setColor(Color.WHITE);
    }

    /** 以 (cx, cy) 为中心画一张卡面；只借用渲染，不改卡牌本身的逻辑状态。 */
    private static void paintCard(SpriteBatch sb, AbstractCard card, float cx, float cy, float scale) {
        if (card == null) {
            return;
        }
        card.current_x = cx;
        card.current_y = cy;
        card.drawScale = scale;
        card.targetDrawScale = scale;
        card.angle = 0.0f;
        card.render(sb);
    }
}
