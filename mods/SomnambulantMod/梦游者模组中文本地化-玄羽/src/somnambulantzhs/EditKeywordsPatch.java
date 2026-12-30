package somnambulantzhs;

import basemod.BaseMod;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import somnambulantmod.SomnambulantMod;

/**
 * The parent mod registers three keywords with English names and descriptions.
 * Register Chinese names/descriptions right after, so the Chinese card text can
 * highlight them and show Chinese tooltips.
 */
@SpirePatch2(clz = SomnambulantMod.class, method = "receiveEditKeywords", paramtypez = {})
public class EditKeywordsPatch {

    @SpirePostfixPatch
    public static void postfix() {
        if (!SomnambulantZhs.useChinese()) {
            return;
        }
        BaseMod.addKeyword(
                new String[]{"思维屏障", "mental barrier", "mental barriers"},
                "在你的回合结束时，获得等同于你 思维屏障 层数的 格挡 ，然后将 思维屏障 减少 1 层。");
        BaseMod.addKeyword(
                new String[]{"飞行", "flying"},
                "飞行 中的敌人受到的攻击伤害降低 50% 。攻击会使 飞行 减少 1 层。当 飞行 被移除时，目标会被眩晕。");
        BaseMod.addKeyword(
                new String[]{"幻影", "figment", "figments"},
                "幻影 是由 梦境 生成的特殊卡牌，不会出现在卡牌奖励中。");
    }
}
