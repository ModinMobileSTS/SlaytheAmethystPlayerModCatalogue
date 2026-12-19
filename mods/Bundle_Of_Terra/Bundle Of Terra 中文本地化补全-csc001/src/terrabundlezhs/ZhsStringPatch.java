package terrabundlezhs;

import basemod.BaseMod;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.EventStrings;
import com.megacrit.cardcrawl.localization.MonsterStrings;
import com.megacrit.cardcrawl.localization.OrbStrings;
import com.megacrit.cardcrawl.localization.PotionStrings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import terrabundle.TerraBundle;

@SpirePatch2(cls = "terrabundle.TerraBundle", method = "receiveEditStrings", paramtypez = {})
public final class ZhsStringPatch {
    private ZhsStringPatch() {
    }

    @SpirePostfixPatch
    public static void Postfix(TerraBundle __instance) {
        if (Settings.language != Settings.GameLanguage.ZHS) {
            return;
        }
        BaseMod.loadCustomStrings(CardStrings.class, ZhsData.CARD_STRINGS);
        BaseMod.loadCustomStrings(RelicStrings.class, ZhsData.RELIC_STRINGS);
        BaseMod.loadCustomStrings(PowerStrings.class, ZhsData.POWER_STRINGS);
        BaseMod.loadCustomStrings(PotionStrings.class, ZhsData.POTION_STRINGS);
        BaseMod.loadCustomStrings(EventStrings.class, ZhsData.EVENT_STRINGS);
        BaseMod.loadCustomStrings(OrbStrings.class, ZhsData.ORB_STRINGS);
        BaseMod.loadCustomStrings(MonsterStrings.class, ZhsData.MONSTER_STRINGS);
    }
}
