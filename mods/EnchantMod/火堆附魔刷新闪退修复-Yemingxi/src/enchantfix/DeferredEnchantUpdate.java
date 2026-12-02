package enchantfix;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.vfx.AbstractGameEffect;
import enchantmod.vfx.CampfireEnchantEffect;
import java.util.ArrayList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 火堆附魔的结算逻辑（扣金币、刷新货架、给卡牌加附魔、开选牌界面、重开营火）原本在
 * CampfireEnchantEffect.update() 里执行，而 update() 是由 AbstractDungeon.update()
 * 在遍历 AbstractDungeon.effectList 时调用的。
 *
 * 扣金币会触发所有遗物的 onLoseGold()，给卡牌加附魔会触发各种卡牌修改器的钩子；这些第三方
 * 代码（含其他模组）一旦向 effectList / topLevelEffects 里加入新的效果，就会在遍历过程中
 * 修改集合，抛出 ConcurrentModificationException 直接闪退（刷新货架后再点附魔时最容易触发）。
 *
 * 处理方式：把该效果的 update 从遍历中摘出来，改为在 AbstractDungeon.update() 全部效果遍历
 * 结束后再统一执行。效果本身逻辑与执行频率不变，但所有副作用都发生在遍历之外，因此不会再有
 * 并发的列表修改。
 */
public final class DeferredEnchantUpdate {
    private static final Logger logger = LogManager.getLogger("EnchantFix");
    private static final ArrayList<AbstractGameEffect> PENDING = new ArrayList<>();
    private static boolean running = false;

    private DeferredEnchantUpdate() {
    }

    @SpirePatch2(clz = CampfireEnchantEffect.class, method = "update", paramtypez = {})
    public static class SkipInsideEffectLoop {
        @SpirePrefixPatch
        public static SpireReturn<Void> Prefix(CampfireEnchantEffect __instance) {
            if (running || __instance == null) {
                return SpireReturn.Continue();
            }
            if (!PENDING.contains(__instance)) {
                PENDING.add(__instance);
            }
            return SpireReturn.Return(null);
        }
    }

    @SpirePatch2(clz = AbstractDungeon.class, method = "update", paramtypez = {})
    public static class RunAfterEffectLoop {
        @SpirePostfixPatch
        public static void Postfix() {
            flush();
        }
    }

    private static void flush() {
        if (running || PENDING.isEmpty()) {
            return;
        }
        ArrayList<AbstractGameEffect> snapshot = new ArrayList<>(PENDING);
        PENDING.clear();
        running = true;
        try {
            for (AbstractGameEffect effect : snapshot) {
                if (effect == null || effect.isDone) {
                    continue;
                }
                try {
                    effect.update();
                }
                catch (Throwable t) {
                    logger.error("[EnchantFix] 附魔效果更新异常", t);
                }
            }
        }
        finally {
            running = false;
        }
    }
}
