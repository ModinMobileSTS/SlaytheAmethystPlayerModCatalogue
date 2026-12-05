package wizardrobe.blights;

import com.megacrit.cardcrawl.blights.AbstractBlight;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import wizardrobe.GemRules;
import wizardrobe.powers.GemificationPower;

/** Counts player turns through the native blight hook (including turn one). */
public final class Gemification extends AbstractBlight {
    public static final String ID = "wizardrobe:Gemification";
    public static final String DESCRIPTION = "玩家回合开始时，对手每三回合获得1层宝石化，精英每两回合获得1层宝石化，首领每回合获得1层宝石化。";

    public Gemification() {
        super(ID, "宝石化", DESCRIPTION, "trophy.png", true);
    }

    @Override public void atBattleStart() { counter = 0; }

    public static boolean due(AbstractMonster monster, int turn) {
        if (monster == null || turn < 1) return false;
        int interval = monster.type == AbstractMonster.EnemyType.BOSS ? 1
                : monster.type == AbstractMonster.EnemyType.ELITE ? 2 : 3;
        return turn % interval == 0;
    }

    @Override public void atTurnStart() {
        if (AbstractDungeon.player == null || AbstractDungeon.actionManager == null
                || AbstractDungeon.getCurrMapNode() == null || AbstractDungeon.getCurrRoom().monsters == null
                || AbstractDungeon.getCurrRoom().isBattleOver) return;
        counter = Math.max(0, counter) + 1;
        for (AbstractMonster monster : AbstractDungeon.getCurrRoom().monsters.monsters) {
            if (!monster.isDeadOrEscaped() && !monster.halfDead && !GemRules.isNetworkPlayer(monster) && due(monster, counter)) {
                AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(monster, monster,
                        new GemificationPower(monster, 1), 1));
            }
        }
    }
}
