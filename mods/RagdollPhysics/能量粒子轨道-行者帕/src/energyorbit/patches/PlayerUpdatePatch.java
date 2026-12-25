package energyorbit.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import energyorbit.EnergyOrbitSystem;

/**
 * 每帧更新入口。
 *
 * <p>挂在 {@code AbstractPlayer.update()} 的 Prefix：整个地牢流程中只要玩家存在就会执行，
 * 系统内部自行判断“是否战斗 / 是否死亡 / 是否战斗结束”，非战斗场景会立刻清理状态。</p>
 */
@SpirePatch2(clz = AbstractPlayer.class, method = "update", paramtypez = {})
public class PlayerUpdatePatch {

    @SpirePrefixPatch
    public static void Prefix(AbstractPlayer __instance) {
        EnergyOrbitSystem.get().update(__instance);
    }
}
