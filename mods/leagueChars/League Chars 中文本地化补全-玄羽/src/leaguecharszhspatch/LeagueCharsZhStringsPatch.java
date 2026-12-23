package leaguecharszhspatch;

import basemod.BaseMod;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.CharacterStrings;
import com.megacrit.cardcrawl.localization.EventStrings;
import com.megacrit.cardcrawl.localization.OrbStrings;
import com.megacrit.cardcrawl.localization.PotionStrings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import leagueChars.LeagueCharsMod;

/**
 * 在 League Chars 加载完自身字符串后，额外载入补全的简体中文本地化。
 */
@SpirePatch2(clz = LeagueCharsMod.class, method = "receiveEditStrings", paramtypez = {})
public class LeagueCharsZhStringsPatch {
    private static final String DIR = "leaguecharszhspatch/localization/zhs/";

    private static boolean isChinese() {
        return Settings.language != null
                && Settings.language.name().toLowerCase().startsWith("zh");
    }

    @SpirePostfixPatch
    public static void postfix() {
        if (!isChinese()) {
            return;
        }
        BaseMod.loadCustomStringsFile(CardStrings.class, DIR + "CardStrings.json");
        BaseMod.loadCustomStringsFile(PowerStrings.class, DIR + "PowerStrings.json");
        BaseMod.loadCustomStringsFile(RelicStrings.class, DIR + "RelicStrings.json");
        BaseMod.loadCustomStringsFile(CharacterStrings.class, DIR + "CharacterStrings.json");
        BaseMod.loadCustomStringsFile(EventStrings.class, DIR + "EventStrings.json");
        BaseMod.loadCustomStringsFile(OrbStrings.class, DIR + "OrbStrings.json");
        BaseMod.loadCustomStringsFile(PotionStrings.class, DIR + "PotionStrings.json");
    }
}
