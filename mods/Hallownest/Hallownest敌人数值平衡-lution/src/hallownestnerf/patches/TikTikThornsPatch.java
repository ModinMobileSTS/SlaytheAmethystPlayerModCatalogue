package hallownestnerf.patches;

import Hallownest.monsters.GreenpathEnemies.monsterTikTik;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 啪嗒虫（第一层弱敌池「2_Tiktiks_and_1_Crawlid」，一次出场两只）：开局自带 1 层荆棘
 * （高进阶 2 层），初始卡组的打击/防御都是单卡单段，等于每次出手都要自伤。
 * 原版第一层没有任何荆棘敌人，因此把开局荆棘移除（开局动作施加后立即撤掉）。
 */
@SpirePatch2(clz = monsterTikTik.class, method = "usePreBattleAction", paramtypez = {})
public class TikTikThornsPatch {

    @SpirePostfixPatch
    public static void postfix(monsterTikTik __instance) {
        AbstractDungeon.actionManager.addToBottom(new RemoveSpecificPowerAction(__instance, __instance, "Thorns"));
    }
}
