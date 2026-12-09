package randomforesight;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.Hitbox;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.helpers.input.InputHelper;

import java.util.function.Consumer;

/**
 * 设置面板里的开关：点一下立刻生效，不需要重开游戏。
 *
 * <p>Y 由 {@link SettingsList} 统一安排，所以选项可以随便增删；而且「松手」才算点击，
 * 上下滑动看选项时不会误开关。</p>
 */
public class ConfigToggle implements ScrollItem {

    private final String label;
    private final float x;
    private final Consumer<Boolean> change;
    private final Hitbox hb;
    private float y;
    private boolean value;

    public ConfigToggle(String label, float posX, boolean initial, Consumer<Boolean> change) {
        this.label = label;
        this.x = posX * Settings.scale;
        this.change = change;
        this.value = initial;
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
        sb.setColor(this.value ? Settings.GREEN_TEXT_COLOR : Color.DARK_GRAY);
        sb.draw(ImageMaster.WHITE_SQUARE_IMG, this.x, this.y - box * 0.5f, box, box);
        sb.setColor(Color.WHITE);
        FontHelper.renderFontLeft(sb, FontHelper.tipBodyFont, this.label,
                this.x + (SettingsList.ROW_BOX + 14.0f) * Settings.scale, this.y, Color.WHITE);
        FontHelper.renderFontCentered(sb, FontHelper.tipBodyFont, this.value ? Lang.on() : Lang.off(),
                this.x + 470.0f * Settings.scale, this.y,
                this.value ? Settings.GREEN_TEXT_COLOR : Settings.RED_TEXT_COLOR);
        if (this.hb.hovered) {
            this.hb.render(sb);
        }
    }

    @Override
    public void update() {
        this.hb.update();
        if (this.hb.hovered && InputHelper.justReleasedClickLeft && !SettingsList.isDragging()) {
            this.value = !this.value;
            if (this.change != null) {
                this.change.accept(this.value);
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
    public void setValue(boolean newValue) {
        this.value = newValue;
    }
}
