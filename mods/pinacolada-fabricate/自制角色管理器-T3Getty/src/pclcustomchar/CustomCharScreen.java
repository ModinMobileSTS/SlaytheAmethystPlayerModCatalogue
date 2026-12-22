package pclcustomchar;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import extendedui.EUIRM;
import extendedui.ui.AbstractMenuScreen;
import extendedui.ui.EUIBase;
import extendedui.ui.controls.EUIButton;
import extendedui.ui.controls.EUIImage;
import extendedui.ui.controls.EUILabel;
import extendedui.ui.controls.EUIMainMenuPanelButton;
import extendedui.ui.controls.EUITextBox;
import extendedui.ui.controls.EUITextBoxInput;
import extendedui.ui.hitboxes.EUIHitbox;
import pinacolada.resources.pcl.PCLCoreImages;

/*
 * In-game manager for the player-made characters. Lets the player create, rename and delete up to
 * CCEnums.MAX_CHARACTERS characters; everything else (stats, starting deck / relics, card pool,
 * glyphs and appearance) is edited with Fabricate's own editors on the character select screen.
 */
public class CustomCharScreen extends AbstractMenuScreen {
    private static final float ROW_HEIGHT = EUIBase.scale(46.0f);
    private static final float DELETE_SIZE = EUIBase.scale(40.0f);

    private static CustomCharScreen instance;

    protected final EUIImage background;
    protected final EUILabel header;
    protected final EUITextBox info;
    protected final EUITextBoxInput[] nameInputs = new EUITextBoxInput[CCEnums.MAX_CHARACTERS];
    protected final EUITextBoxInput[] descInputs = new EUITextBoxInput[CCEnums.MAX_CHARACTERS];
    protected final EUIButton[] deleteButtons = new EUIButton[CCEnums.MAX_CHARACTERS];
    protected final EUIButton closeButton;

    public CustomCharScreen() {
        float rowY = Settings.HEIGHT * 0.655f;
        float rowGap = Settings.HEIGHT * 0.115f;

        this.background = new EUIImage(ImageMaster.WHITE_SQUARE_IMG,
                new EUIHitbox(0.0f, 0.0f, Settings.WIDTH, Settings.HEIGHT)).setColor(0.0f, 0.0f, 0.0f, 0.85f);

        this.header = new EUILabel(FontHelper.cardTitleFont,
                new EUIHitbox(Settings.WIDTH * 0.5f - EUIBase.scale(420.0f), Settings.HEIGHT * 0.895f, EUIBase.scale(840.0f), EUIBase.scale(48.0f)))
                .setAlignment(0.5f, 0.5f, false)
                .setFontScale(0.85f)
                .setColor(Color.LIGHT_GRAY)
                .setLabel(CCText.pick("自制角色管理", "Custom Character Manager"));

        EUITextBox infoBox = new EUITextBox(EUIRM.images.greySquare.texture(),
                new EUIHitbox(Settings.WIDTH * 0.13f, Settings.HEIGHT * 0.765f, Settings.WIDTH * 0.74f, Settings.HEIGHT * 0.115f));
        infoBox.setColors(new Color(0.0f, 0.0f, 0.0f, 0.55f), Settings.CREAM_COLOR);
        infoBox.setAlignment(0.78f, 0.05f, true);
        infoBox.setFont(FontHelper.cardDescFont_N, 0.8f);
        infoBox.setLabel(CCText.pick(
                "在这里新建、改名或删除自制角色：点击输入框输入名称与描述后按回车（清空名称等于删除）。新建、改名、删除后需要重新启动游戏才会出现在选人界面。属性、初始卡组与遗物、卡池、升阶能力和外观，请在选人界面使用模组自带的编辑器调整；该卡色的专属卡牌可在“自定义卡牌编辑器”中制作。",
                "Create, rename or delete custom characters here: click a field, type a name / description and press Enter (clearing the name deletes the character). Restart the game after creating, renaming or deleting. Stats, starting deck / relics, card pool, glyphs and appearance are edited with Fabricate's editors on the character select screen; cards of this color can be created in Fabricate's custom card editor."));
        this.info = infoBox;

        for (int i = 0; i < CCEnums.MAX_CHARACTERS; i++) {
            final int slot = i;
            float y = rowY - rowGap * i;

            EUITextBoxInput nameInput = new EUITextBoxInput(EUIRM.images.longInput.texture(),
                    new EUIHitbox(Settings.WIDTH * 0.13f, y, Settings.WIDTH * 0.27f, ROW_HEIGHT));
            nameInput.setOnComplete(text -> this.onNameEdited(slot, text == null ? "" : text.toString()));
            nameInput.setHeader(FontHelper.topPanelAmountFont, 0.8f, Settings.GOLD_COLOR,
                    CCText.pick("角色 " + (i + 1) + " 名称", "Character " + (i + 1) + " name"));
            nameInput.setHeaderSpacing(1.2f);
            nameInput.setColors(new Color(0.0f, 0.0f, 0.0f, 0.85f), Settings.CREAM_COLOR);
            nameInput.setAlignment(0.5f, 0.1f);
            nameInput.setFont(FontHelper.cardTitleFont, 0.7f);
            this.nameInputs[i] = nameInput;

            EUITextBoxInput descInput = new EUITextBoxInput(EUIRM.images.longInput.texture(),
                    new EUIHitbox(Settings.WIDTH * 0.44f, y, Settings.WIDTH * 0.32f, ROW_HEIGHT));
            descInput.setOnComplete(text -> this.onDescriptionEdited(slot, text == null ? "" : text.toString()));
            descInput.setHeader(FontHelper.topPanelAmountFont, 0.8f, Settings.GOLD_COLOR,
                    CCText.pick("角色 " + (i + 1) + " 描述", "Character " + (i + 1) + " description"));
            descInput.setHeaderSpacing(1.2f);
            descInput.setColors(new Color(0.0f, 0.0f, 0.0f, 0.85f), Settings.CREAM_COLOR);
            descInput.setAlignment(0.5f, 0.1f);
            descInput.setFont(FontHelper.cardTitleFont, 0.7f);
            this.descInputs[i] = descInput;

            EUIButton deleteButton = new EUIButton(EUIRM.images.xButton.texture(),
                    new EUIHitbox(Settings.WIDTH * 0.835f, y + ROW_HEIGHT * 0.5f - DELETE_SIZE * 0.5f, DELETE_SIZE, DELETE_SIZE));
            deleteButton.setOnClick(() -> this.deleteSlot(slot));
            deleteButton.setTooltip(CCText.pick("删除角色", "Delete character"),
                    CCText.pick("删除该位置的自制角色（需重启生效）", "Deletes the custom character in this slot (applies after a restart)"));
            this.deleteButtons[i] = deleteButton;
        }

        EUIButton backButton = new EUIButton(EUIRM.images.rectangularButton.texture(),
                new EUIHitbox(Settings.WIDTH * 0.5f - EUIBase.scale(140.0f), Settings.HEIGHT * 0.13f, EUIBase.scale(280.0f), EUIBase.scale(52.0f)));
        backButton.setLabel(FontHelper.buttonLabelFont, 0.85f, CCText.pick("返回", "Back"));
        backButton.setOnClick(this::close);
        this.closeButton = backButton;

        this.refresh();
    }

    public static void openScreen() {
        if (instance == null) {
            instance = new CustomCharScreen();
        }
        instance.refresh();
        instance.open();
    }

    public static void closeScreen() {
        if (instance != null) {
            instance.close();
        }
    }

    public static EUIMainMenuPanelButton createPanelButton() {
        return new EUIMainMenuPanelButton(new Color(0.55f, 0.45f, 0.85f, 1.0f), ImageMaster.MENU_PANEL_BG_BEIGE,
                PCLCoreImages.Menu.edit.texture(),
                CCText.pick("自制角色", "Custom Characters"),
                CCText.pick("新建、改名或删除由你亲手打造的角色", "Create, rename or delete your own playable characters"),
                CustomCharScreen::openScreen);
    }

    protected void onNameEdited(int slot, String text) {
        String name = text == null ? "" : text.trim();
        if (name.isEmpty()) {
            CustomCharacters.remove(slot);
        } else {
            CustomCharacterDefinition def = CustomCharacters.get(slot);
            String description = def == null || def.description == null ? "" : def.description;
            CustomCharacters.set(slot, name, description);
        }
        this.refresh();
    }

    protected void onDescriptionEdited(int slot, String text) {
        CustomCharacterDefinition def = CustomCharacters.get(slot);
        if (def == null) {
            this.refresh();
            return;
        }
        CustomCharacters.set(slot, def.name, text == null ? "" : text.trim());
        this.refresh();
    }

    protected void deleteSlot(int slot) {
        CustomCharacters.remove(slot);
        this.refresh();
    }

    protected void refresh() {
        CustomCharacters.loadDefinitions();
        for (int i = 0; i < CCEnums.MAX_CHARACTERS; i++) {
            CustomCharacterDefinition def = CustomCharacters.get(i);
            this.nameInputs[i].setLabel(def == null ? "" : def.name);
            this.descInputs[i].setLabel(def == null ? "" : def.description);
            this.deleteButtons[i].setActive(def != null);
        }
    }

    @Override
    public void renderImpl(SpriteBatch sb) {
        this.background.tryRender(sb);
        this.header.tryRender(sb);
        this.info.tryRender(sb);
        for (int i = 0; i < CCEnums.MAX_CHARACTERS; i++) {
            this.nameInputs[i].tryRender(sb);
            this.descInputs[i].tryRender(sb);
            this.deleteButtons[i].tryRender(sb);
        }
        this.closeButton.tryRender(sb);
    }

    @Override
    public void updateImpl() {
        this.header.tryUpdate();
        this.info.tryUpdate();
        for (int i = 0; i < CCEnums.MAX_CHARACTERS; i++) {
            this.nameInputs[i].tryUpdate();
            this.descInputs[i].tryUpdate();
            this.deleteButtons[i].tryUpdate();
        }
        this.closeButton.tryUpdate();
    }
}
