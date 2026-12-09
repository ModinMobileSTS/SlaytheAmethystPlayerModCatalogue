package randomforesight;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.Hitbox;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.helpers.MathHelper;
import com.megacrit.cardcrawl.helpers.input.InputHelper;

import java.util.function.IntConsumer;

/**
 * 百分比滑条。BaseMod 自带的 ModSlider 只能从 0 起步，
 * 这里自己画一个：让 {@code center}（100%）正好落在滑条正中间，左右两段各自线性。
 *
 * <p>Y 由 {@link SettingsList} 统一安排；正在拖动滑块时通过 {@link #blocksScroll()}
 * 通知面板别跟着上下滚。</p>
 */
public class PercentSlider implements ScrollItem {

    private static final float SLIDE_W = 490.0f;
    private static final float PITCH = 76.0f;

    private final String label;
    private final String suffix;
    private final int min;
    private final int max;
    private final int center;
    private final IntConsumer change;

    private final float x;
    private final float sliderX;
    private final Hitbox hb;
    private final Hitbox bgHb;

    private float y;
    private float handleX;
    private boolean grabbed = false;
    private int value;

    public PercentSlider(String label, float posX, int min, int max, int center,
                         int initial, IntConsumer change) {
        this(label, posX, min, max, center, initial, change, "%");
    }

    /** suffix 是数值后面显示的单位，比如 "%" 或空串。 */
    public PercentSlider(String label, float posX, int min, int max, int center,
                         int initial, IntConsumer change, String suffix) {
        this.label = label;
        this.suffix = suffix == null ? "" : suffix;
        this.min = min;
        this.max = max;
        this.center = center;
        this.change = change;
        this.x = posX * Settings.scale;
        this.sliderX = this.x - 11.0f * Settings.scale;
        this.value = clamp(initial);
        this.handleX = handleFor(this.value);
        this.hb = new Hitbox(42.0f * Settings.scale, 38.0f * Settings.scale);
        // 整条轨道都要能点/拖，宽度跟着 SLIDE_W 走，不能写死
        this.bgHb = new Hitbox((SLIDE_W + 22.0f) * Settings.scale, 38.0f * Settings.scale);
        setY(0.0f);
    }

    @Override
    public float pitch() {
        return PITCH * Settings.scale;
    }

    @Override
    public void setY(float worldY) {
        this.y = worldY;
        this.hb.move(this.handleX, worldY);
        this.bgHb.move(this.sliderX + SLIDE_W * 0.5f * Settings.scale, worldY);
    }

    @Override
    public boolean blocksScroll() {
        return this.grabbed;
    }

    @Override
    public void render(SpriteBatch sb) {
        sb.setColor(Color.WHITE);
        sb.draw(ImageMaster.OPTION_SLIDER_BG, this.sliderX, this.y - 12.0f * Settings.scale,
                0.0f, 12.0f * Settings.scale, SLIDE_W, 24.0f,
                Settings.scale, Settings.scale, 0.0f, 0, 0, 250, 24, false, false);
        sb.draw(ImageMaster.OPTION_SLIDER, this.handleX - 22.0f * Settings.scale,
                this.y - 22.0f * Settings.scale, 22.0f * Settings.scale, 22.0f * Settings.scale,
                44.0f, 44.0f, Settings.scale, Settings.scale, 0.0f, 0, 0, 44, 44, false, false);
        // 标签和数值写在一起放在轨道右侧，例如「图片大小 75%」
        FontHelper.renderFontLeft(sb, FontHelper.tipBodyFont,
                this.label + " " + this.value + this.suffix,
                this.sliderX + SLIDE_W * Settings.scale + 34.0f * Settings.scale, this.y,
                this.grabbed ? Settings.GREEN_TEXT_COLOR : Settings.BLUE_TEXT_COLOR);
    }

    @Override
    public void update() {
        this.hb.move(this.handleX, this.y);
        this.hb.update();
        this.bgHb.update();
        if (this.grabbed) {
            if (InputHelper.isMouseDown) {
                this.handleX = Math.min(this.sliderX + SLIDE_W * Settings.scale + 11.0f * Settings.scale,
                        Math.max(MathHelper.fadeLerpSnap(this.handleX, InputHelper.mX),
                                this.sliderX + 11.0f * Settings.scale));
            } else {
                this.grabbed = false;
            }
        } else if (InputHelper.justClickedLeft && !SettingsList.isDragging()
                && (this.hb.hovered || this.bgHb.hovered)) {
            this.grabbed = true;
        }
        int current = valueFor(this.handleX);
        if (current != this.value) {
            this.value = current;
            if (this.change != null) {
                this.change.accept(current);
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
    public void setPercent(int percent) {
        this.value = clamp(percent);
        this.handleX = handleFor(this.value);
    }

    /** 100% 固定映射到滑条正中间，左半段是 min..center，右半段是 center..max。 */
    private float ratioFor(int percent) {
        if (percent <= this.center) {
            return 0.5f * (percent - (float) this.min) / (float) (this.center - this.min);
        }
        return 0.5f + 0.5f * (percent - (float) this.center) / (float) (this.max - this.center);
    }

    private float handleFor(int percent) {
        return this.sliderX + SLIDE_W * Settings.scale * ratioFor(percent) + 11.0f * Settings.scale;
    }

    private int valueFor(float handle) {
        float t = (handle - 11.0f * Settings.scale - this.sliderX) / (SLIDE_W * Settings.scale);
        t = Math.max(0.0f, Math.min(1.0f, t));
        int percent;
        if (t <= 0.5f) {
            percent = Math.round(this.min + (t / 0.5f) * (this.center - this.min));
        } else {
            percent = Math.round(this.center + ((t - 0.5f) / 0.5f) * (this.max - this.center));
        }
        return clamp(percent);
    }

    private int clamp(int percent) {
        return Math.max(this.min, Math.min(this.max, percent));
    }
}
