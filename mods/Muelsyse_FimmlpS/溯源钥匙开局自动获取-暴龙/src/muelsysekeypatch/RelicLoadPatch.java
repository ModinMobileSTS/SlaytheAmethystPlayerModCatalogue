package muelsysekeypatch;

import Muelsyse.patches.StarterSaveData;
import Muelsyse.relics.LifeCircle;
import Muelsyse.relics.NatureBreath;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;

/**
 * 遗物读档回调会把 sourceKey 写回旧存档的值（并把 SamiPatch.WhiteLockKey 一并覆盖），
 * 因此在读档回调之后再次置位，保证开关开启时钥匙不会因读档丢失。
 */
public class RelicLoadPatch {

    @SpirePatch2(clz = LifeCircle.class, method = "onLoad", paramtypez = {StarterSaveData.class})
    public static class LifeCircleLoadPatch {
        @SpirePostfixPatch
        public static void Postfix(LifeCircle __instance) {
            AutoSourceKeyMod.applyTo(__instance);
        }
    }

    @SpirePatch2(clz = NatureBreath.class, method = "onLoad", paramtypez = {StarterSaveData.class})
    public static class NatureBreathLoadPatch {
        @SpirePostfixPatch
        public static void Postfix(NatureBreath __instance) {
            AutoSourceKeyMod.applyTo(__instance);
        }
    }
}
