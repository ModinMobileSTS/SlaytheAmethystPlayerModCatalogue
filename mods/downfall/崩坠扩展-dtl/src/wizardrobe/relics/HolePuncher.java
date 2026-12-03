package wizardrobe.relics;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.CardGroup;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.vfx.cardManip.ShowCardBrieflyEffect;
import wizardrobe.StartingRelicQueue;
import wizardrobe.WizardRobeMod;
import wizardrobe.cards.PunchedSocketsModifier;

/** A local, owned grid: never encodes an overlay as the network room's phase. */
public final class HolePuncher extends LobbyRareRelic {
    public static final String ID = WizardRobeMod.makeID("HolePuncher");
    private transient CardGroup choices;

    public HolePuncher() {
        super(ID, "images/relics/drill.png", "images/relics/outline/drill.png");
    }
    @Override public AbstractRelic makeCopy() { return new HolePuncher(); }
    @Override public void onEquip() { this.counter = Math.max(0, this.counter) + 1; }
    public boolean hasPendingSelection() { return this.counter > 0 || this.choices != null; }
    public boolean ownsGrid() {
        return choices != null && AbstractDungeon.gridSelectScreen != null
                && AbstractDungeon.gridSelectScreen.targetGroup == choices;
    }
    @Override public void update() {
        super.update();
        if (AbstractDungeon.player == null || AbstractDungeon.getCurrMapNode() == null
                || !AbstractDungeon.player.relics.contains(this)) return;
        if (choices != null) {
            if (!ownsGrid()) {
                // Another UI replaced the grid. Keep the charge and reopen when safe.
                choices = null;
                return;
            }
            if (!AbstractDungeon.gridSelectScreen.selectedCards.isEmpty()) {
                AbstractCard selected = AbstractDungeon.gridSelectScreen.selectedCards.get(0);
                if (!choices.contains(selected)) return;
                if (AbstractDungeon.player.masterDeck.contains(selected) && PunchedSocketsModifier.punch(selected)) {
                    flash();
                    AbstractDungeon.effectsQueue.add(new ShowCardBrieflyEffect(selected.makeStatEquivalentCopy()));
                    if (--counter <= 0) counter = -1;
                }
                AbstractDungeon.gridSelectScreen.selectedCards.clear();
                choices = null;
            } else if (!AbstractDungeon.isScreenUp && AbstractDungeon.screen == AbstractDungeon.CurrentScreen.NONE) {
                // Cancellation/interruption must not spend a charge.
                choices = null;
            }
            return;
        }
        if (counter <= 0 || !isDone || !StartingRelicQueue.mayStart(this) || !StartingRelicQueue.idle()
                || AbstractDungeon.getCurrRoom() == null
                || AbstractDungeon.getCurrRoom().phase == AbstractRoom.RoomPhase.COMBAT) return;
        CardGroup eligible = new CardGroup(CardGroup.CardGroupType.UNSPECIFIED);
        for (AbstractCard card : AbstractDungeon.player.masterDeck.group) {
            if (PunchedSocketsModifier.canPunch(card)) eligible.addToBottom(card);
        }
        if (eligible.isEmpty()) {
            counter = -1; // no legal target; same behavior as before
            return;
        }
        choices = eligible;
        AbstractDungeon.gridSelectScreen.open(choices, 1, DESCRIPTIONS[1], false, false, false, false);
    }
}
