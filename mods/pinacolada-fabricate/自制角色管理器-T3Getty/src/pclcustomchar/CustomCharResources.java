package pclcustomchar;

import basemod.BaseMod;
import com.badlogic.gdx.graphics.Color;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.localization.CharacterStrings;
import extendedui.EUIUtils;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import pinacolada.resources.PCLResources;
import pinacolada.resources.PGR;

/*
 * Fabricate resource bundle of one player-made character: its card color, player class, images,
 * strings and the Fabricate player data that drives the in-game character editors.
 */
public class CustomCharResources extends PCLResources<CustomCharPlayerData, CustomCharImages, CustomCharTooltips, CustomCharStrings> {

    public CustomCharResources(int slot) {
        super(CustomCharacters.getResourceID(slot), CCEnums.color(slot), CCEnums.playerClass(slot), new CustomCharImages(), true);
    }

    public int getSlot() {
        for (int i = 0; i < CCEnums.MAX_CHARACTERS; i++) {
            if (CCEnums.color(i) == this.cardColor) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public CustomCharPlayerData getData() {
        return new CustomCharPlayerData(this);
    }

    @Override
    public CustomCharStrings getStrings() {
        return new CustomCharStrings(this);
    }

    @Override
    public CustomCharTooltips getTooltips() {
        return new CustomCharTooltips();
    }

    @Override
    protected void initializeColor() {
        BaseMod.addColor(this.cardColor, Color.WHITE,
                this.images.attack, this.images.skill, this.images.power, this.images.orbA,
                this.images.attackL, this.images.skillL, this.images.powerL, this.images.orbB, this.images.orbC);
    }

    @Override
    public void receiveEditStrings() {
        CustomCharacters.loadDefinitions();
        int slot = this.getSlot();
        if (CustomCharacters.get(slot) == null) {
            return;
        }
        CustomCharacterDefinition def = CustomCharacters.get(slot);
        BaseMod.loadCustomStrings(CharacterStrings.class, buildCharacterStringsJson(def));
        BaseMod.loadCustomStrings(com.megacrit.cardcrawl.localization.CardStrings.class, CustomBasicCards.buildCardStringsJson());
        PGR.addLoadoutStrings(buildLoadoutStringsJson(def));
    }

    @Override
    public void receiveEditCharacters() {
        CustomCharacters.loadDefinitions();
        if (CustomCharacters.get(this.getSlot()) != null) {
            super.receiveEditCharacters();
        }
    }

    @Override
    public void receiveEditKeywords() {
        // Only the tooltips objects are needed; no keyword files are shipped with this patch
        this.setupTooltips();
    }

    private String buildCharacterStringsJson(CustomCharacterDefinition def) {
        String name = def != null && def.name != null && !def.name.isEmpty()
                ? def.name
                : CCText.pick("自制角色", "Custom Character");
        String description = def != null && def.description != null && !def.description.isEmpty()
                ? def.description
                : CCText.pick("由玩家亲手打造的角色。", "A character crafted by the player.");

        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("NAMES", new String[]{name});
        entry.put("TEXT", new String[]{description});

        Map<String, Object> root = new LinkedHashMap<>();
        root.put(this.data.characterID, entry);
        return EUIUtils.serialize(root);
    }

    private String buildLoadoutStringsJson(CustomCharacterDefinition def) {
        String name = def != null && def.name != null && !def.name.isEmpty()
                ? def.name
                : CCText.pick("自制角色", "Custom Character");
        ArrayList<String> descriptions = new ArrayList<>();
        descriptions.add(CCText.pick("自定义初始卡组", "Custom starting deck"));

        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("NAME", name);
        entry.put("AUTHOR", CCText.pick("玩家", "Player"));
        entry.put("DESCRIPTION", descriptions.toArray(new String[0]));

        Map<String, Object> root = new LinkedHashMap<>();
        root.put(CustomCharLoadout.getLoadoutID(this.getSlot()), entry);
        return EUIUtils.serialize(root);
    }
}
