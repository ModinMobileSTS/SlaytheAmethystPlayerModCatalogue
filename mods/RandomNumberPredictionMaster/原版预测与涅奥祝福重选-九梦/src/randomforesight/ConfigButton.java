package randomforesight;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.Hitbox;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.helpers.input.InputHelper;

/**
 * 设置面板里的按钮（目前只给「重置为默认」用）。
 *
 * <p>和 {@link ConfigToggle} 一样由 {@link SettingsList} 统一安排 Y，所以它永远排在选项之后。</p>
 */
public class ConfigButton implements ScrollItem {

    private static final float WIDTH = 300.0f;
    private static final float HEIGHT = 46.0f;
    /** 行高：比开关高一点，和上面的选项拉开距离。 */
    private static final float PITCH = 96.0f;

    private final String label;
    private final float x;
    private final Runnable action;
    private final Hitbox hb;
    private float y;

    public ConfigButton(String label, float posX, Runnable action) {
        this.label = label;
        this.x = posX * Settings.scale;
        this.action = action;
        this.hb = new Hitbox(WIDTH * Settings.scale, HEIGHT * Settings.scale);
        setY(0.0f);
    }

    @Override
    public float pitch() {
        return PITCH * Settings.scale;
    }

    @Override
    public void setY(float worldY) {
        this.y = worldY;
        this.hb.move(this.x + WIDTH * 0.5f * Settings.scale, worldY);
    }

    @Override
    public void render(SpriteBatch sb) {
        boolean hovered = this.hb.hovered;
        sb.setColor(hovered ? new Color(0.32f, 0.42f, 0.34f, 1.0f) : new Color(0.16f, 0.16f, 0.18f, 1.0f));
        sb.draw(ImageMaster.WHITE_SQUARE_IMG, this.x, this.y - HEIGHT * 0.5f * Settings.scale,
                WIDTH * Settings.scale, HEIGHT * Settings.scale);
        sb.setColor(hovered ? Settings.GREEN_TEXT_COLOR : Color.WHITE);
        sb.draw(ImageMaster.WHITE_SQUARE_IMG, this.x, this.y - HEIGHT * 0.5f * Settings.scale,
                WIDTH * Settings.scale, 2.0f * Settings.scale);
        sb.setColor(Color.WHITE);
        FontHelper.renderFontCentered(sb, FontHelper.buttonLabelFont, this.label,
                this.x + WIDTH * 0.5f * Settings.scale, this.y,
                hovered ? Settings.GREEN_TEXT_COLOR : Color.WHITE);
    }

    @Override
    public void update() {
        this.hb.update();
        if (this.hb.hovered && InputHelper.justReleasedClickLeft && !SettingsList.isDragging()) {
            if (this.action != null) {
                this.action.run();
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
}
