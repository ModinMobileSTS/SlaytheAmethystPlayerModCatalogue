package wizardrobe.actions;

import com.evacipated.cardcrawl.modthespire.Loader;
import com.megacrit.cardcrawl.actions.AbstractGameAction;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.AbstractPower;
import java.lang.reflect.Field;
import wizardrobe.powers.GemificationPower;

/** Each client owns the same turn effect. Never broadcast its delta to other clients. */
public final class LocalGemificationAction extends AbstractGameAction {
    private final boolean reduce;
    private static Field[] syncFields;

    public LocalGemificationAction(AbstractCreature target, boolean reduce) {
        this.target = target;
        // No monster source: the network replay guard must not discard this local action.
        this.reduce = reduce;
        this.amount = 1;
        this.actionType = reduce ? ActionType.REDUCE_POWER : ActionType.POWER;
    }

    private static Field[] fields() {
        if (!Loader.isModLoaded("spireTogether")) return new Field[0];
        if (syncFields == null) {
            try {
                Class<?> type = Class.forName("spireTogether.patches.network.CreatureSyncPatches", false,
                        LocalGemificationAction.class.getClassLoader());
                syncFields = new Field[]{type.getField("syncMonsterPowerAdd"),
                        type.getField("syncMonsterReducePower"), type.getField("syncMonsterLosePower")};
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot isolate Gemification network deltas", e);
            }
        }
        return syncFields;
    }

    @Override public void update() {
        if (isDone) return;
        isDone = true;
        if (target == null || target.isDeadOrEscaped()) return;
        Field[] flags = fields();
        boolean[] old = new boolean[flags.length];
        int changed = 0;
        try {
            for (int i = 0; i < flags.length; i++) {
                old[i] = flags[i].getBoolean(null);
                flags[i].setBoolean(null, false);
                changed++;
            }
            if (!reduce) {
                // The standard action applies on its first update. Only this synchronous
                // call runs with sync disabled; unrelated queued actions keep normal sync.
                new ApplyPowerAction(target, target, new GemificationPower(target, 1), 1).update();
            } else {
                AbstractPower power = target.getPower(GemificationPower.POWER_ID);
                if (power != null) {
                    if (power.amount > 1) {
                        power.reducePower(1);
                        power.updateDescription();
                        AbstractDungeon.onModifyPower();
                    } else {
                        new RemoveSpecificPowerAction(target, target, power).update();
                    }
                }
            }
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot isolate Gemification network deltas", e);
        } finally {
            for (int i = changed - 1; i >= 0; i--) {
                try { flags[i].setBoolean(null, old[i]); }
                catch (IllegalAccessException e) { throw new IllegalStateException("Cannot restore network sync", e); }
            }
        }
    }
}
