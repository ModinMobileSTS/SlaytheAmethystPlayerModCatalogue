package energyorbit.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.ui.panels.EnergyPanel;
import energyorbit.EnergyOrbitSystem;

/**
 * 回合结束检测。
 *
 * <p>{@code AbstractRoom.endTurn()} 是玩家主动结束回合（含 Time Eater 之类的强制结束）时执行的入口，
 * 每次玩家回合结束只会调用一次。此时剩余能量仍然是 {@code EnergyPanel.totalCount}，
 * 正好可以用来判断“有多少能量被浪费”，交给系统做闪烁 + 收拢。</p>
 */
@SpirePatch2(clz = AbstractRoom.class, method = "endTurn", paramtypez = {})
public class TurnEndPatch {

    @SpirePrefixPatch
    public static void Prefix(AbstractRoom __instance) {
        if (__instance == null || __instance.phase != AbstractRoom.RoomPhase.COMBAT) {
            return;
        }
        AbstractPlayer player = AbstractDungeon.player;
        if (player == null || player.isDead || player.isDying) {
            return;
        }
        EnergyOrbitSystem.get().onPlayerTurnEnd(EnergyPanel.getCurrentEnergy());
    }
}
