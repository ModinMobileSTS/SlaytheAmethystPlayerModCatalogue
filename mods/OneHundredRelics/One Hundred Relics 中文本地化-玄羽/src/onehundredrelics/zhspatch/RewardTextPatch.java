package onehundredrelics.zhspatch;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.rewards.RewardItem;

/**
 * 将 One Hundred Relics 中两处硬编码的英文奖励标题替换为中文。
 * 仅在中文语言环境下生效。
 */
public class RewardTextPatch {

    private static boolean isChinese() {
        return Settings.language != null
                && Settings.language.name().toLowerCase().startsWith("zh");
    }

    private static void replaceRewardText(String oldText, String newText) {
        if (!isChinese()) {
            return;
        }
        if (AbstractDungeon.getCurrRoom() == null) {
            return;
        }
        for (RewardItem item : AbstractDungeon.getCurrRoom().rewards) {
            if (item != null && oldText.equals(item.text)) {
                item.text = newText;
            }
        }
    }

    @SpirePatch2(
            cls = "onehundredrelics.relics.RoastLizard",
            method = "onVictory",
            paramtypez = {},
            requiredModId = "OneHundredRelics"
    )
    public static class RoastLizardPatch {
        @SpirePostfixPatch
        public static void postfix() {
            replaceRewardText("Train your Lizard", "训练你的蜥蜴");
        }
    }

    @SpirePatch2(
            cls = "onehundredrelics.relics.SharpNails",
            method = "onVictory",
            paramtypez = {},
            requiredModId = "OneHundredRelics"
    )
    public static class SharpNailsPatch {
        @SpirePostfixPatch
        public static void postfix() {
            replaceRewardText("Absolve Weakness", "洗清虚弱");
        }
    }
}
