package blackshopfix.patches;

import blackshop.ShopkeeperFight;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;

/**
 * 黑店（blackshop）在进入商人战斗时，ShopkeeperFight.start() 会把
 * AbstractDungeon.previousScreen 赋值为 AbstractDungeon.CurrentScreen.NONE。
 * 原版所有“关闭当前界面”的逻辑（AbstractDungeon.closeCurrentScreen() /
 * genericScreenOverlayReset()）都以 previousScreen == null 作为“没有上一层界面、
 * 直接回到战斗”的判定条件；NONE 是非 null 的哨兵值，于是：
 *   - genericScreenOverlayReset() 不会把 isScreenUp 复位为 false；
 *   - closeCurrentScreen() 会走“返回上一层界面”的分支，把 screen 设成 NONE 后
 *     仍然保持 isScreenUp = true。
 * 结果：商人战斗中任何会打开并关闭选择界面的操作（攻击/技能/能力/无色药水、
 * 他山之石、发现、指定丢弃/指定消耗、牌堆选择 GRID 等）结束后，
 * AbstractRoom.update() 里的 if (!AbstractDungeon.isScreenUp) 一直为假，
 * actionManager.update() 与 player.updateInput() 被永久跳过，
 * 药水/卡牌对应的等待动作无法结算，战斗彻底卡住。
 *
 * 修复方式：在 start() 成功返回后把 NONE 哨兵归一化为 null，恢复原版的
 * previousScreen 语义（与 AbstractDungeon.reset() 保持一致）。
 */
@SpirePatch2(clz = ShopkeeperFight.class, method = "start", paramtypez = {})
public class ShopkeeperFightPreviousScreenFix {

    @SpirePostfixPatch
    public static void Postfix(boolean __result) {
        if (!__result) {
            return;
        }
        if (AbstractDungeon.previousScreen == AbstractDungeon.CurrentScreen.NONE) {
            AbstractDungeon.previousScreen = null;
        }
    }
}
