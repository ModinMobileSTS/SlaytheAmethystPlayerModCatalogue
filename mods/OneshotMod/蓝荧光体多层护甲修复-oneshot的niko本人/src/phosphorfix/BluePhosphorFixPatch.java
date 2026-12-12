package phosphorfix;

import OneshotMod.cards.Blue_phosphor;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.actions.common.ApplyPowerAction;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.powers.PlatedArmorPower;

@SpirePatch2(
        clz = Blue_phosphor.class,
        method = "use",
        paramtypez = { AbstractPlayer.class, AbstractMonster.class }
)
public class BluePhosphorFixPatch {

    @SpirePostfixPatch
    public static void postfix(Blue_phosphor __instance, AbstractPlayer p, AbstractMonster m) {
        // 原逻辑仅在抽牌堆非空时才给予多层护甲，抽牌堆为空时补上该效果。
        if (AbstractDungeon.player.drawPile.group.isEmpty()) {
            AbstractDungeon.actionManager.addToBottom(new ApplyPowerAction(p, p, new PlatedArmorPower(p, __instance.magicNumber), __instance.magicNumber));
        }
    }
}
