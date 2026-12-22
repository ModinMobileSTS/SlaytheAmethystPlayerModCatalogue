package giantheadpatch.triad;

import bigheadmod.cards.attack.Triad_Creates_All;
import com.evacipated.cardcrawl.modthespire.lib.LineFinder;
import com.evacipated.cardcrawl.modthespire.lib.Matcher;
import com.evacipated.cardcrawl.modthespire.lib.SpireInsertLocator;
import com.evacipated.cardcrawl.modthespire.lib.SpireInsertPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import javassist.CtBehavior;

/**
 * 在 三生万物.use() 调用 CardLibrary.getCopy 之前，记录当前循环到的那张实体卡牌，
 * 这样替换后的辅助方法能精确复制同一张牌（保留升级次数、耗能、misc 等状态）。
 */
@SpirePatch2(
        clz = Triad_Creates_All.class,
        method = "use",
        paramtypez = {AbstractPlayer.class, AbstractMonster.class}
)
public class TriadCopyContextPatch {

    @SpireInsertPatch(locator = Locator.class, localvars = {"card"})
    public static void insert(AbstractCard card) {
        TriadCopyHelper.record(card);
    }

    public static class Locator extends SpireInsertLocator {
        @Override
        public int[] Locate(CtBehavior ctMethodToPatch) throws Exception {
            Matcher matcher = new Matcher.MethodCallMatcher(CardLibrary.class, "getCopy");
            return LineFinder.findInOrder(ctMethodToPatch, matcher);
        }
    }
}
