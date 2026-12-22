package pclcustomchar;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import extendedui.ui.controls.EUIMainMenuPanelButton;
import java.util.ArrayList;
import pinacolada.patches.screens.CustomEditorMenuScreenPatches;
import pinacolada.resources.PGR;

public class CustomCharPatches {

    /*
     * Adds the custom character manager entry to Fabricate's custom editor panel on the main menu.
     */
    @SpirePatch2(clz = CustomEditorMenuScreenPatches.class, method = "getEditors", paramtypez = {})
    public static class CustomEditorMenuPatches_GetEditors {
        @SpirePostfixPatch
        public static void postfix(ArrayList<EUIMainMenuPanelButton> __result) {
            if (__result != null) {
                __result.add(CustomCharScreen.createPanelButton());
            }
        }
    }

    /*
     * Registers the custom character resources as soon as the parent mod finished its initialization.
     * This makes the registration independent of the mod load order (the resources have to exist
     * before BaseMod calls the edit strings / edit characters hooks).
     */
    @SpirePatch2(clz = PGR.class, method = "initialize", paramtypez = {})
    public static class PGR_InitializePatch {
        @SpirePostfixPatch
        public static void postfix() {
            CustomCharacters.ensureRegistered();
        }
    }

    /*
     * A custom character starts out with only a couple of built-in cards (plus whatever the player
     * created with Fabricate's card editor), so its uncommon / rare card pools can be empty. Several
     * vanilla code paths pick a random card from those pools without checking for emptiness, which
     * would crash, so the built-in basic cards are used as a fallback.
     */
    @SpirePatch2(clz = AbstractDungeon.class, method = "initializeCardPools", paramtypez = {})
    public static class EnsureCardPoolsPatch {
        @SpirePostfixPatch
        public static void postfix() {
            AbstractPlayer player = AbstractDungeon.player;
            if (player == null) {
                return;
            }
            int slot = CustomCharacters.slotOfColor(player.getCardColor());
            if (slot < 0) {
                return;
            }
            ensurePool(AbstractDungeon.srcCommonCardPool, AbstractDungeon.commonCardPool, slot);
            ensurePool(AbstractDungeon.srcUncommonCardPool, AbstractDungeon.uncommonCardPool, slot);
            ensurePool(AbstractDungeon.srcRareCardPool, AbstractDungeon.rareCardPool, slot);
        }

        private static void ensurePool(CardGroup srcPool, CardGroup pool, int slot) {
            if (srcPool == null || pool == null) {
                return;
            }
            if (!srcPool.group.isEmpty() && !pool.group.isEmpty()) {
                return;
            }
            addFallback(srcPool, slot);
            addFallback(pool, slot);
        }

        private static void addFallback(CardGroup group, int slot) {
            if (!group.group.isEmpty()) {
                return;
            }
            for (String suffix : new String[]{CustomBasicCards.STRIKE, CustomBasicCards.DEFEND}) {
                AbstractCard card = CardLibrary.getCard(CustomBasicCards.getCardID(slot, suffix));
                if (card != null) {
                    group.addToBottom(card.makeCopy());
                }
            }
        }
    }
}
