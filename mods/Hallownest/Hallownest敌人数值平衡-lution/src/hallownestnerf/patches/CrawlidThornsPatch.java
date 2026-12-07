package hallownestnerf.patches;

import Hallownest.monsters.GreenpathEnemies.monsterCrawlid;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.actions.common.RemoveSpecificPowerAction;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 爬虫（第一层弱敌池「2_Tiktiks_and_1_Crawlid」「2_Baldur」等组合）：开局自带 1 层荆棘
 * （高进阶 2 层），只有 13~16 生命却让初始卡组每次攻击都要自伤。
 * 原版第一层没有任何荆棘敌人，因此把开局荆棘移除（开局动作施加后立即撤掉）。
 */
@SpirePatch2(clz = monsterCrawlid.class, method = "usePreBattleAction", paramtypez = {})
public class CrawlidThornsPatch {

    @SpirePostfixPatch
    public static void postfix(monsterCrawlid __instance) {
        AbstractDungeon.actionManager.addToBottom(new RemoveSpecificPowerAction(__instance, __instance, "Thorns"));
    }
}
