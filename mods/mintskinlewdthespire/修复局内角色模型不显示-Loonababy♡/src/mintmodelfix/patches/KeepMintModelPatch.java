package mintmodelfix.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import mintmodelfix.MintModelEnforcer;

/**
 * 每帧检查一次玩家模型：被其它 mod（Together in Spire / Skindex 的默认 Base 皮肤）
 * 换回原版骨架时，把 mint 皮肤骨架重新加载回来。
 */
@SpirePatch2(clz = AbstractPlayer.class, method = "update", paramtypez = {})
public class KeepMintModelPatch {

    @SpirePostfixPatch
    public static void Postfix(AbstractPlayer __instance) {
        try {
            MintModelEnforcer.ensure(__instance);
        } catch (Throwable ignored) {
            // 更新路径绝不能抛出异常
        }
    }
}
