package pclcustomchar;

import com.badlogic.gdx.graphics.Color;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.localization.CharacterStrings;
import pinacolada.characters.PCLCharacter;
import pinacolada.characters.PCLCharacterSpineAnimation;

/*
 * Playable character implementation shared by every player-made character. The concrete color,
 * name, stats and deck all come from the Fabricate resource bundle of its slot.
 */
public class CustomCharCharacter extends PCLCharacter {

    public CustomCharCharacter() {
        this(firstData());
    }

    public CustomCharCharacter(CustomCharPlayerData data) {
        super(nameOf(data), data, data.resources.images.createEnergyOrb(), animationOf(data),
                CustomCharImages.SHOULDER1, CustomCharImages.SHOULDER2, CustomCharImages.CORPSE, descriptionOf(data));
    }

    private static CustomCharPlayerData firstData() {
        for (int i = 0; i < CCEnums.MAX_CHARACTERS; i++) {
            CustomCharResources resources = CustomCharacters.getResources(i);
            if (resources != null && resources.data != null) {
                return resources.data;
            }
        }
        throw new RuntimeException("No custom character has been registered");
    }

    private static CharacterStrings stringsOf(CustomCharPlayerData data) {
        return data.getCharacterStrings();
    }

    private static String nameOf(CustomCharPlayerData data) {
        CharacterStrings strings = stringsOf(data);
        if (strings != null && strings.NAMES != null && strings.NAMES.length > 0 && strings.NAMES[0] != null) {
            return strings.NAMES[0];
        }
        return CCText.pick("自制角色", "Custom Character");
    }

    private static String descriptionOf(CustomCharPlayerData data) {
        CharacterStrings strings = stringsOf(data);
        if (strings != null && strings.TEXT != null && strings.TEXT.length > 0 && strings.TEXT[0] != null) {
            return strings.TEXT[0];
        }
        return CCText.pick("由玩家亲手打造的角色。", "A character crafted by the player.");
    }

    private static PCLCharacterSpineAnimation animationOf(CustomCharPlayerData data) {
        return data.resources.images.createSpineAnimation(
                CustomCharImages.SKELETON_ATLAS, CustomCharImages.SKELETON_JSON,
                CustomCharImages.SHOULDER1, CustomCharImages.SHOULDER2, CustomCharImages.CORPSE, 1.0f);
    }

    private AbstractCard.CardColor getColor() {
        return this.playerData != null && this.playerData.resources != null ? this.playerData.resources.cardColor : null;
    }

    @Override
    public AbstractCard.CardColor getCardColor() {
        AbstractCard.CardColor color = this.getColor();
        return color != null ? color : AbstractCard.CardColor.COLORLESS;
    }

    @Override
    public Color getCardRenderColor() {
        return new Color(0.62f, 0.55f, 0.86f, 1.0f);
    }

    @Override
    public Color getCardTrailColor() {
        return this.getCardRenderColor();
    }

    @Override
    public AbstractCard getStartCardForEvent() {
        int slot = this.getSlotFromColor();
        if (slot >= 0) {
            AbstractCard card = CardLibrary.getCard(CustomBasicCards.getCardID(slot, CustomBasicCards.STRIKE));
            if (card != null) {
                return card.makeCopy();
            }
        }
        return CardLibrary.getCard("Strike_R").makeCopy();
    }

    private int getSlotFromColor() {
        AbstractCard.CardColor color = this.getColor();
        for (int i = 0; i < CCEnums.MAX_CHARACTERS; i++) {
            if (CCEnums.color(i) == color) {
                return i;
            }
        }
        return -1;
    }
}
