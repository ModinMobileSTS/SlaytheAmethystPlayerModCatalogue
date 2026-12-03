package wizardrobe.relics;

import com.megacrit.cardcrawl.actions.common.GainBlockAction;
import com.megacrit.cardcrawl.actions.common.HealAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.relics.AbstractRelic;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import wizardrobe.WizardRobeMod;

/** Compile Directive: +3 Block per compile; every 3 compiles heal 1 HP, up to 3 heals per combat. */
public final class CompileDirective extends LobbyRareRelic {
    public static final String ID = WizardRobeMod.makeID("CompileDirective");
    private static final int BLOCK_PER_COMPILE = 3;
    private static final int COMPILES_PER_HEAL = 3;
    private static final int HEALS_PER_COMBAT = 3;
    private int compilesThisCombat;

    public CompileDirective() {
        super(ID, "bronzeResources/images/relics/bottledCode.png", "bronzeResources/images/relics/outline/bottledCode.png");
        this.setCounter(HEALS_PER_COMBAT);
    }

    @Override
    public AbstractRelic makeCopy() {
        return new CompileDirective();
    }

    @Override
    public void atBattleStart() {
        this.compilesThisCombat = 0;
        this.setCounter(HEALS_PER_COMBAT);
    }

    @Override
    public void onVictory() {
        this.setCounter(HEALS_PER_COMBAT);
    }

    public void onFunctionCompiled(AbstractPlayer player) {
        if (player.isDead || player.isDying || player.isEscaping || AbstractDungeon.actionManager == null || AbstractDungeon.getCurrMapNode() == null) {
            return;
        }
        AbstractRoom room = AbstractDungeon.getCurrRoom();
        if (room == null || room.phase != AbstractRoom.RoomPhase.COMBAT) {
            return;
        }
        this.flash();
        AbstractDungeon.actionManager.addToBottom(new GainBlockAction(player, player, BLOCK_PER_COMPILE));
        ++this.compilesThisCombat;
        if (this.compilesThisCombat % COMPILES_PER_HEAL != 0) {
            return;
        }
        if (this.counter > 0 && this.counter <= HEALS_PER_COMBAT && player.currentHealth < player.maxHealth) {
            this.setCounter(this.counter - 1);
            AbstractDungeon.actionManager.addToBottom(new HealAction(player, player, 1));
        }
    }
}
