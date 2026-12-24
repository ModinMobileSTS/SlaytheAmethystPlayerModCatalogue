package snowpunkzhs;

import Snowpunk.SnowpunkMod;
import basemod.BaseMod;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.PotionStrings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import com.megacrit.cardcrawl.localization.UIStrings;

/**
 * 在模组自身加载完所有语言文本后，再用补丁包内的简体中文文本覆盖对应条目。
 * BaseMod.loadCustomStringsFile 是合并写入（putAll），因此这里只提供需要修正的键。
 */
@SpirePatch2(clz = SnowpunkMod.class, method = "receiveEditStrings", paramtypez = {})
public class ZhsStringsPatch {

    private static final String BASE = "snowpunk_zhs/localization/zhs/";

    @SpirePostfixPatch
    public static void postfix() {
        if (Settings.language != Settings.GameLanguage.ZHS) {
            return;
        }
        BaseMod.loadCustomStringsFile(CardStrings.class, BASE + "Cardstrings.json");
        BaseMod.loadCustomStringsFile(CardStrings.class, BASE + "PartAndCorestrings.json");
        BaseMod.loadCustomStringsFile(UIStrings.class, BASE + "UIstrings.json");
        BaseMod.loadCustomStringsFile(PowerStrings.class, BASE + "Powerstrings.json");
        BaseMod.loadCustomStringsFile(RelicStrings.class, BASE + "Relicstrings.json");
        BaseMod.loadCustomStringsFile(PotionStrings.class, BASE + "Potionstrings.json");

        // 多次升级卡牌的名称后缀（“Mk”等级）取自父模组 MkPatches / MkMod 的静态缓存，
        // 这些静态字段可能在补丁文本生效之前就已初始化，这里重新指向补丁文本。
        try {
            String[] mkText = CardCrawlGame.languagePack.getCardStrings("Snowpunk:MkMod").EXTENDED_DESCRIPTION;
            if (mkText != null && mkText.length > 0) {
                Snowpunk.patches.MkPatches.TEXT = mkText;
                Snowpunk.cardmods.MkMod.TEXT = mkText;
            }
        } catch (Throwable ignored) {
        }
    }
}
