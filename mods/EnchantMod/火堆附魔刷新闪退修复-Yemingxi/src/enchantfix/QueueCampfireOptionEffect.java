package enchantfix;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import enchantmod.ui.EnchantCampfireOption;
import enchantmod.vfx.CampfireEnchantEffect;

/**
 * 营火「附魔」按钮原来直接 effectList.add(new CampfireEnchantEffect())，
 * 属于在遍历外部直接写效果列表；改为走 effectsQueue 入队，由游戏自己安全地并入 effectList，
 * 彻底避免附魔入口处再出现列表并发修改。
 */
public final class QueueCampfireOptionEffect {

    private QueueCampfireOptionEffect() {
    }

    @SpirePatch2(clz = EnchantCampfireOption.class, method = "useOption", paramtypez = {})
    public static class UseOptionPatch {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(EnchantCampfireOption __instance) {
            if (__instance == null || !__instance.usable) {
                return SpireReturn.Return(null);
            }
            AbstractDungeon.effectsQueue.add(new CampfireEnchantEffect());
            return SpireReturn.Return(null);
        }
    }
}
