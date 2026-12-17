package muelsysekeypatch;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.saveAndContinue.SaveFile;

/** 读取存档（继续游戏）时同样授予钥匙，避免读档把状态改回未拥有。 */
@SpirePatch2(
        clz = AbstractDungeon.class,
        method = SpirePatch.CONSTRUCTOR,
        paramtypez = {String.class, AbstractPlayer.class, SaveFile.class})
public class RunLoadPatch {

    @SpirePostfixPatch
    public static void Postfix(AbstractPlayer p) {
        AutoSourceKeyMod.grant(p);
    }
}
