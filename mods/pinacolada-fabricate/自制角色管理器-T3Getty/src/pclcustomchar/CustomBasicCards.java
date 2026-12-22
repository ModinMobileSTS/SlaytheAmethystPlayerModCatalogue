package pclcustomchar;

import basemod.BaseMod;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.unlock.UnlockTracker;
import extendedui.EUIUtils;
import java.util.LinkedHashMap;
import java.util.Map;

/*
 * Built-in basic cards of every player-made card color plus their localization.
 */
public final class CustomBasicCards {
    public static final String STRIKE = "STRIKE";
    public static final String DEFEND = "DEFEND";

    private CustomBasicCards() {
    }

    public static String getCardID(int slot, String suffix) {
        return CustomCharacters.MOD_ID + ":" + CCEnums.color(slot).name() + "_" + suffix;
    }

    public static void register(int slot) {
        AbstractCard.CardColor color = CCEnums.color(slot);
        registerCard(new CustomBasicAttack(color, getCardID(slot, STRIKE)));
        registerCard(new CustomBasicDefend(color, getCardID(slot, DEFEND)));
    }

    protected static void registerCard(AbstractCard card) {
        card.isLocked = false;
        BaseMod.addCard(card);
        UnlockTracker.unlockCard(card.cardID);
        UnlockTracker.markCardAsSeen(card.cardID);
    }

    public static String buildCardStringsJson() {
        Map<String, Object> root = new LinkedHashMap<>();
        for (int slot = 0; slot < CCEnums.MAX_CHARACTERS; slot++) {
            if (CCEnums.color(slot) == null) {
                continue;
            }
            root.put(getCardID(slot, STRIKE), cardStrings(
                    CCText.pick("打击", "Strike"),
                    CCText.pick("造成 !D! 点伤害。", "Deal !D! damage.")));
            root.put(getCardID(slot, DEFEND), cardStrings(
                    CCText.pick("防御", "Defend"),
                    CCText.pick("获得 !B! 点格挡。", "Gain !B! Block.")));
        }
        return EUIUtils.serialize(root);
    }

    private static Map<String, Object> cardStrings(String name, String description) {
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("NAME", name);
        entry.put("DESCRIPTION", description);
        return entry;
    }
}
