package wizardrobe.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.daily.mods.AbstractDailyMod;
import wizardrobe.GemRules;

/** Registers the custom-mode modifiers with ModHelper so they show up and can be enabled in custom runs. */
@SpirePatch2(cls = "com.megacrit.cardcrawl.helpers.ModHelper", method = "getMod", paramtypez = {String.class})
public final class GemFeatureModPatch {
    private GemFeatureModPatch() {
    }

    @SpirePrefixPatch
    public static SpireReturn<AbstractDailyMod> Prefix(Object[] __args) {
        String id = (String) __args[0];
        if (GemRules.HUNTER.equals(id)) {
            return SpireReturn.Return(new AbstractDailyMod(id, "宝石猎人", GemRules.HUNTER_DESCRIPTION, "heirloom.png", true));
        }
        if (GemRules.GEM_POWER.equals(id)) {
            return SpireReturn.Return(new AbstractDailyMod(id, "宝石之力", GemRules.GEM_POWER_DESCRIPTION, "heirloom.png", true));
        }
        if (GemRules.WRATH.equals(id)) {
            return SpireReturn.Return(new AbstractDailyMod(id, "第七层女主人的怒火", "使用镶嵌宝石的牌时，随机获得1层虚弱、易伤或脆弱。", "cursed_run.png", false));
        }
        if (GemRules.AUCTION.equals(id)) {
            return SpireReturn.Return(new AbstractDailyMod(id, "篝火拍卖会独家拍卖", "每次参加篝火拍卖会将出现稀有遗物-打孔器。", "heirloom.png", true));
        }
        return SpireReturn.Continue();
    }
}
