package pclcustomchar;

import java.util.ArrayList;
import pinacolada.resources.loadout.PCLLoadout;

/*
 * Core loadout of a player-made character. Offers the built-in basic cards of its own card color so
 * the default starting deck (4 attacks + 4 defends) is valid right away; every other card has to be
 * created by the player with Fabricate's custom card editor.
 */
public class CustomCharLoadout extends PCLLoadout {
    public static final int MIN_CARDS = 8;
    /** Room for the default 4 + 4 basic cards plus a few extra cards / stat adjustments. */
    public static final int MAX_VALUE = 60;

    public CustomCharLoadout(CustomCharResources resources) {
        super(resources.cardColor, getLoadoutID(resources.getSlot()), 0, MAX_VALUE, MIN_CARDS, PCLLoadout.MAX_LIMIT);
        PCLLoadout.register(this);
    }

    public static String getLoadoutID(int slot) {
        return CustomCharacters.getResourceID(slot) + "_core";
    }

    protected int getSlot() {
        for (int i = 0; i < CCEnums.MAX_CHARACTERS; i++) {
            if (CCEnums.color(i) == this.color) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public ArrayList<String> getAvailableCardIDs() {
        ArrayList<String> list = new ArrayList<>();
        int slot = this.getSlot();
        if (slot >= 0) {
            list.add(CustomBasicCards.getCardID(slot, CustomBasicCards.STRIKE));
            list.add(CustomBasicCards.getCardID(slot, CustomBasicCards.DEFEND));
        }
        list.addAll(super.getAvailableCardIDs());
        return list;
    }

    /**
     * Fabricate removes every card of the character's color from the card pools unless the card
     * belongs to one of the active loadouts. The built-in basic cards have no Fabricate card data,
     * so they have to be registered as loadout cards explicitly.
     */
    @Override
    public boolean isCardFromLoadout(String cardID) {
        if (cardID != null) {
            int slot = this.getSlot();
            if (slot >= 0 && (cardID.equals(CustomBasicCards.getCardID(slot, CustomBasicCards.STRIKE))
                    || cardID.equals(CustomBasicCards.getCardID(slot, CustomBasicCards.DEFEND)))) {
                return true;
            }
        }
        return super.isCardFromLoadout(cardID);
    }
}
