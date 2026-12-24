package evolutionmodzhs;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import evolutionmod.character.EvolutionCharacter;

/**
 * 角色硬编码文本：心脏房间台词与吸血鬼事件台词。
 */
public class EvolutionCharacterPatch {

    @SpirePatch2(clz = EvolutionCharacter.class, method = "getSpireHeartText")
    public static class SpireHeartText {
        @SpirePrefixPatch
        public static SpireReturn<String> Prefix() {
            if (ZhsText.isChinese()) {
                return SpireReturn.Return(ZhsText.spireHeartText());
            }
            return SpireReturn.Continue();
        }
    }

    @SpirePatch2(clz = EvolutionCharacter.class, method = "getVampireText")
    public static class VampireText {
        @SpirePrefixPatch
        public static SpireReturn<String> Prefix() {
            if (ZhsText.isChinese()) {
                return SpireReturn.Return(ZhsText.vampireText());
            }
            return SpireReturn.Continue();
        }
    }
}
