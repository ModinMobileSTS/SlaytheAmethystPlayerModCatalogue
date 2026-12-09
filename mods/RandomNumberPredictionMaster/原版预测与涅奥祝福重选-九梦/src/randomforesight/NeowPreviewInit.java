package randomforesight;

import basemod.BaseMod;
import basemod.ModPanel;
import basemod.interfaces.PostInitializeSubscriber;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;

/**
 * 在 BaseMod 的模组设置面板里搭一列设置控件：图片大小、「涅奥始终有四个选项」、
 * 「开启涅奥选项预测」、「卡牌下盖上」、「卡牌右盖左」、「原版关键词提示」，
 * 最后是「重置为默认」。
 *
 * <p>整列交给 {@link SettingsList} 管理，选项超出可见高度时可以上下滑动查看；
 * 以后再添选项只要多一行 {@code list.add(...)}，不用改坐标，重置按钮也始终排在最后。</p>
 *
 * <p>100% 即原版大小，可调 50%-150%。</p>
 */
@SpireInitializer
public class NeowPreviewInit implements PostInitializeSubscriber {

    /**
     * BaseMod 设置面板的背景是固定尺寸（x 278..1642、y 约 264..1016），
     * 选项列的边界都取在它里面，免得画到面板外面看不见。
     */
    private static final float PANEL_RIGHT = 1642.0f;
    /** 选项列的左右边界（也是上下拖动翻页的有效区域）。 */
    private static final float LIST_LEFT = 380.0f;
    private static final float LIST_RIGHT = PANEL_RIGHT - 24.0f;
    /** 第一行的 Y 与可见下边界：现在的 7 个选项（512 高）正好全放得下。 */
    private static final float LIST_TOP = 766.0f;
    private static final float LIST_BOTTOM = 250.0f;
    /** 开关与按钮左边的对齐位置。 */
    private static final float ITEM_X = 400.0f;
    /**
     * 滑条轨道的左端：与下面各选项的方框左边（{@link #ITEM_X}）对齐；
     * 右端 = 左端 + {@code PercentSlider.SLIDE_W}，与选项行右侧的「开／关」文字对齐。
     */
    private static final float SLIDER_X = ITEM_X;

    public NeowPreviewInit() {
        BaseMod.subscribe(this);
    }

    public static void initialize() {
        new NeowPreviewInit();
    }

    @Override
    public void receivePostInitialize() {
        Config.load();
        try {
            ModPanel panel = new ModPanel();
            SettingsList list = new SettingsList(LIST_LEFT, LIST_RIGHT, LIST_TOP, LIST_BOTTOM);

            PercentSlider image = new PercentSlider(Lang.sliderImage(), SLIDER_X,
                    Config.MIN_PERCENT, Config.MAX_PERCENT, 100, Config.imagePercent,
                    Config::setImagePercent);
            list.add(image);

            ConfigToggle four = new ConfigToggle(Lang.alwaysFour(), ITEM_X,
                    Config.alwaysFour(), Config::setAlwaysFour);
            list.add(four);

            ConfigToggle predict = new ConfigToggle(Lang.predictNeow(), ITEM_X,
                    Config.neowPreview(), Config::setNeowOptionPreview);
            list.add(predict);

            SettingCycle tips = new SettingCycle(Lang.keywordTips(), ITEM_X,
                    new String[] {Lang.on(), Lang.off()}, Config.keywordTipsMode(),
                    Config::setKeywordTips);

            ConfigToggle stackBelow = new ConfigToggle(Lang.stackBelow(), ITEM_X,
                    Config.stackBelow(), Config::setStackBelow);
            list.add(stackBelow);

            ConfigToggle stackRight = new ConfigToggle(Lang.stackRight(), ITEM_X,
                    Config.stackRight(), Config::setStackRight);
            list.add(stackRight);

            // 关键词提示开关排在叠放后面，跟游戏内的说明顺序一致
            list.add(tips);

            // 永远最后一个：位置由列表自动安排，不需要写死 Y
            ConfigButton reset = new ConfigButton(Lang.resetDefault(), ITEM_X, () -> {
                image.setPercent(Config.DEFAULT_IMAGE);
                Config.setImagePercent(Config.DEFAULT_IMAGE);
                four.setValue(Config.DEFAULT_ALWAYS_FOUR);
                Config.setAlwaysFour(Config.DEFAULT_ALWAYS_FOUR);
                predict.setValue(Config.DEFAULT_PREDICT_NEOW);
                Config.setNeowOptionPreview(Config.DEFAULT_PREDICT_NEOW);
                tips.setIndex(Config.DEFAULT_KEYWORD_TIPS);
                Config.setKeywordTips(Config.DEFAULT_KEYWORD_TIPS);
                stackBelow.setValue(Config.DEFAULT_STACK_BELOW);
                Config.setStackBelow(Config.DEFAULT_STACK_BELOW);
                stackRight.setValue(Config.DEFAULT_STACK_RIGHT);
                Config.setStackRight(Config.DEFAULT_STACK_RIGHT);
            });
            list.add(reset);

            panel.addUIElement(list);
            BaseMod.registerModBadge(makeBadge(), Lang.modName(), "AI patch", Lang.modDesc(), panel);
        } catch (Throwable ignored) {
        }
    }

    /**
     * 徽章不显示图标，只保留原版徽章位大小（40x40）的透明贴图，
     * 这样既不会和其它模组图标重叠，又还能点开设置面板（鼠标悬停有说明）。
     */
    private static Texture makeBadge() {
        Pixmap pixmap = new Pixmap(40, 40, Pixmap.Format.RGBA8888);
        pixmap.setColor(new Color(0.0f, 0.0f, 0.0f, 0.0f));
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pixmap.dispose();
        return texture;
    }
}
