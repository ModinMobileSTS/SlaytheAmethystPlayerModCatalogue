package cardrefreshfix;

import cardrefresh.RefreshButton;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.rewards.RewardItem;
import com.megacrit.cardcrawl.screens.CardRewardScreen;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * 原实现只用单个字段 grantedFor 记录上一次加过次数的奖励条目（按对象身份比较）。
 * 当奖励界面里有两组卡牌奖励时，跳过某组后该奖励条目仍留在奖励列表里，
 * 于是可以「A 组 -> 跳过 -> B 组 -> 跳过 -> A 组 -> ...」来回切换，
 * 每次切换都算新条目，刷新次数被无限累加。
 *
 * 这里改为按奖励条目对象身份去重：同一个奖励组（同一次奖励）只会加 1 次刷新次数，
 * 重复点开被跳过的同一组不会再计数。
 */
@SpirePatch2(
    clz = RefreshButton.class,
    method = "onRewardOpened",
    paramtypez = { CardRewardScreen.class }
)
public class RewardChargeDedupPatch {

    /** 本轮游戏里已经计过刷新次数的奖励条目（按对象身份）。 */
    private static final Set<RewardItem> CREDITED =
            Collections.newSetFromMap(new IdentityHashMap<RewardItem, Boolean>());

    private static String lastRunKey = null;

    @SpirePrefixPatch
    public static SpireReturn<Void> Prefix(Object[] __args) {
        CardRewardScreen screen = (__args != null && __args.length > 0 && __args[0] instanceof CardRewardScreen)
                ? (CardRewardScreen) __args[0]
                : null;
        RewardItem item = screen == null ? null : screen.rItem;
        if (item == null) {
            // 非奖励来源的选牌（例如无 rItem 的界面），交给原逻辑处理。
            return SpireReturn.Continue();
        }

        // 换了一局游戏就清空去重记录，避免旧数据影响新一局。
        String runKey = Settings.seed == null ? null : Settings.seed.toString();
        if (runKey != null && !runKey.equals(lastRunKey)) {
            lastRunKey = runKey;
            CREDITED.clear();
        }

        if (!CREDITED.add(item)) {
            // 这组奖励已经计过次数（例如跳过后又点开同一组），不再累加。
            return SpireReturn.Return();
        }
        return SpireReturn.Continue();
    }
}
