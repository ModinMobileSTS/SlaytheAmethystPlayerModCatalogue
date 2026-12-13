package downfalltipfix;

import collector.potions.TempHPPotion;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;

/**
 * 收藏家的临时生命药水在 initializeData() 里用关键词 ID "expansioncontent:temp_hp" 查词条，
 * 但中文（及其他部分语言）的关键词表把该词条的 ID 也翻译掉了，导致
 * BaseMod.getKeywordTitle() 内部 TipHelper.capitalize(null) 抛空指针（日志里的 "Catching"）。
 * 这里在构造前补一条别名，让提示文本能正常查到。
 */
@SpirePatch2(clz = TempHPPotion.class, method = "initializeData", paramtypez = {})
public class PotionTipPatch {

    @SpirePrefixPatch
    public static void prefix() {
        ensureTempHpKeyword();
    }

    public static void ensureTempHpKeyword() {
        SafeKeywordLookup.ensureKeywordAlias(
                "expansioncontent:temp_hp",
                "expansioncontent:临时生命",
                "expansioncontent:臨時生命",
                "expansioncontent:temporary hp",
                "expansioncontent:temporaryhp",
                "expansioncontent:temp hp");
    }
}
