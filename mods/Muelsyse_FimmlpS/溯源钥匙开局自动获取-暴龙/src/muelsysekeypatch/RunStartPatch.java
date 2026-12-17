package muelsysekeypatch;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.saveAndContinue.SaveFile;
import java.util.ArrayList;

/** 开局（新建一局）时授予钥匙。 */
@SpirePatch2(
        clz = AbstractDungeon.class,
        method = SpirePatch.CONSTRUCTOR,
        paramtypez = {String.class, String.class, AbstractPlayer.class, ArrayList.class})
public class RunStartPatch {

    @SpirePostfixPatch
    public static void Postfix(AbstractPlayer p) {
        AutoSourceKeyMod.grant(p);
    }
}
