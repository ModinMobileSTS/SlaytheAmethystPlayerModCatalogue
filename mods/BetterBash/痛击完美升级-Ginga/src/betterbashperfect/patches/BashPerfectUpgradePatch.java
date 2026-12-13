package betterbashperfect.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.red.Bash;

/**
 * 母模组“更好的痛击”用 prefix patch 接管了 Bash.upgrade()：只调用 upgradeName() 和
 * upgradeBaseCost(1)，然后 SpireReturn.Return(null) 跳过原版方法体与后续 postfix，
 * 因此原版升级的伤害 +2 与易伤 +1 被丢掉了。
 *
 * 所以这里不打 Bash.upgrade()，而是补丁它一定会调用的 AbstractCard.upgradeName()：
 * 实例是痛击时补上原版的两个升级效果，使升级后的痛击为 1 费、10 伤害、3 层易伤。
 * 痛击的描述文本使用 !D! / !M! 占位符，所以卡面数字会自动显示新数值。
 */
@SpirePatch2(
    cls = "com.megacrit.cardcrawl.cards.AbstractCard",
    method = "upgradeName",
    paramtypez = {}
)
public final class BashPerfectUpgradePatch {

    private static final int DAMAGE_GAIN = 2;
    private static final int MAGIC_NUMBER_GAIN = 1;

    private BashPerfectUpgradePatch() {
    }

    @SpirePostfixPatch
    public static void Postfix(AbstractCard __instance) {
        if (!(__instance instanceof Bash)) {
            return;
        }
        // 等价于原版 AbstractCard.upgradeDamage(2)
        if (!__instance.upgradedDamage) {
            __instance.baseDamage += DAMAGE_GAIN;
            __instance.upgradedDamage = true;
        }
        // 等价于原版 AbstractCard.upgradeMagicNumber(1)
        if (!__instance.upgradedMagicNumber) {
            __instance.baseMagicNumber += MAGIC_NUMBER_GAIN;
            __instance.magicNumber = __instance.baseMagicNumber;
            __instance.upgradedMagicNumber = true;
        }
    }
}
