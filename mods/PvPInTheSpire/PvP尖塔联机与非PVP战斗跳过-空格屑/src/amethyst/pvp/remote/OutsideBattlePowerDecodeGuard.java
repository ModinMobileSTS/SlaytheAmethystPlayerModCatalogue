package amethyst.pvp.remote;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import java.io.DataInputStream;
import pvp_in_the_spire.patches.ActionNetworkPatches;

/**
 * 战斗外收到「强制施加 buff」包（10030）时直接丢弃，避免父模组在
 * {@code ApplyPowerAction} 构造里踩 {@code AbstractDungeon.getMonsters()} 的空指针。
 *
 * <p>父模组原逻辑：
 *
 * <pre>
 * buildPowerByReflect(...);
 * AbstractDungeon.actionManager.addToBottom(
 *         new ApplyPowerAction(target, source, PowerShell.createShell(power), amount, effect));  // 非战斗房间必炸
 * </pre>
 *
 * <p>这里在方法入口把包**完整读完**（字段顺序与父模组一致：类名 / source / target /
 * 层数 / 特效），保证字节流不会错位，然后只丢掉这次施加动作。战斗房间内原样放行。
 */
public final class OutsideBattlePowerDecodeGuard {

    private static long lastLogTime = 0L;

    private OutsideBattlePowerDecodeGuard() {
    }

    @SpirePatch2(clz = ActionNetworkPatches.class, method = "forceDecodePower",
            paramtypez = {DataInputStream.class})
    public static class ForceDecodeGuard {

        @SpirePrefixPatch
        public static SpireReturn<Void> prefix(DataInputStream streamHandle) {
            try {
                if (NonCombatMonsterGroupGuard.battleRoomReady()) {
                    return SpireReturn.Continue();
                }
                // 与父模组 forceDecodePower 的读取顺序严格一致，读完再丢弃
                streamHandle.readUTF();                                        // className
                ActionNetworkPatches.creatureDecode(streamHandle, false);      // source
                ActionNetworkPatches.creatureDecode(streamHandle, false);      // target
                streamHandle.readInt();                                        // amount
                streamHandle.readUTF();                                        // attack effect
                logThrottled("[PvP-Diag] dropped a forced power packet outside a battle room");
                return SpireReturn.Return();
            } catch (Throwable t) {
                // 读失败也直接结束：父模组原本在这种情况下同样会放弃这个包
                return SpireReturn.Return();
            }
        }
    }

    private static void logThrottled(String message) {
        long now = System.currentTimeMillis();
        if (now - lastLogTime < 4000L) {
            return;
        }
        lastLogTime = now;
        RemoteSupport.log(message);
    }
}
