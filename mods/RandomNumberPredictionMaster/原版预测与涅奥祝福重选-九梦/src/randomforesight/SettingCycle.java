package randomforesight;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.Hitbox;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.helpers.input.InputHelper;

import java.util.function.IntConsumer;

/**
 * 设置面板里的「多选一」控件：点一下在几个取值之间循环，立刻生效。
 *
 * <p>外观与 {@link ConfigToggle} 一致（左边一个方框、右边写当前取值），区别是它循环的是
 * 一组由外部给定的字符串下标，回调里拿到的是下标而不是布尔值。</p>
 */
public class SettingCycle implements ScrollItem {

    private final String label;
    private final String[] values;
    private final float x;
    private final IntConsumer change;
    private final Hitbox hb;
    private float y;
    private int index;

    /**
     * @param label   左侧标题
     * @param posX    标题左边界（1080 高度空间，内部乘 {@code Settings.scale}）
     * @param values  循环显示的取值文本，长度必须大于 0
     * @param initial 初始下标
     * @param change  点击后的回调，参数是新下标
     */
    public SettingCycle(String label, float posX, String[] values, int initial, IntConsumer change) {
        this.label = label;
        this.values = values != null && values.length > 0 ? values : new String[] {""};
        this.change = change;
        this.x = posX * Settings.scale;
        this.index = normalize(initial);
        this.hb = new Hitbox(SettingsList.ROW_HB_WIDTH * Settings.scale,
                SettingsList.ROW_HB_HEIGHT * Settings.scale);
        setY(0.0f);
    }

    @Override
    public float pitch() {
        return SettingsList.ROW_PITCH * Settings.scale;
    }

    @Override
    public void setY(float worldY) {
        this.y = worldY;
        this.hb.move(this.x + 240.0f * Settings.scale, worldY);
    }

    @Override
    public void render(SpriteBatch sb) {
        float box = SettingsList.ROW_BOX * Settings.scale;
        boolean first = this.index == 0;
        sb.setColor(first ? Settings.GREEN_TEXT_COLOR : Color.DARK_GRAY);
        sb.draw(ImageMaster.WHITE_SQUARE_IMG, this.x, this.y - box * 0.5f, box, box);
        sb.setColor(Color.WHITE);
        FontHelper.renderFontLeft(sb, FontHelper.tipBodyFont, this.label,
                this.x + (SettingsList.ROW_BOX + 14.0f) * Settings.scale, this.y, Color.WHITE);
        FontHelper.renderFontCentered(sb, FontHelper.tipBodyFont, this.values[this.index],
                this.x + 470.0f * Settings.scale, this.y,
                first ? Settings.GREEN_TEXT_COLOR : Settings.RED_TEXT_COLOR);
        if (this.hb.hovered) {
            this.hb.render(sb);
        }
    }

    @Override
    public void update() {
        this.hb.update();
        if (this.hb.hovered && InputHelper.justReleasedClickLeft && !SettingsList.isDragging()) {
            setIndex(this.index + 1);
            if (this.change != null) {
                this.change.accept(this.index);
            }
        }
    }

    @Override
    public int renderLayer() {
        return 1;
    }

    @Override
    public int updateOrder() {
        return 1;
    }

    /** 只改显示，不触发回调（「重置为默认」用它，避免重复写配置）。 */
    public void setIndex(int newIndex) {
        this.index = normalize(newIndex);
    }

    private int normalize(int value) {
        int size = this.values.length;
        return ((value % size) + size) % size;
    }
}
