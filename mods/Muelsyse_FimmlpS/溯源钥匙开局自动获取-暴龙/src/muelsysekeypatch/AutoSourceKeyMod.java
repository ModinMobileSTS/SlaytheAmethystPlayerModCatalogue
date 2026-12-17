package muelsysekeypatch;

import Muelsyse.patches.SamiPatch;
import Muelsyse.relics.LifeCircle;
import Muelsyse.relics.NatureBreath;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.relics.AbstractRelic;

/**
 * 溯源钥匙开局自动获取补丁。
 *
 * 本体模组中，溯源钥匙由遗物「生命吊坠」/「自然之息」的两个字段控制：
 * sourceKey = 已拥有，getSourceKey = 待领取（生命吊坠计数达到 20 时置位，战斗结算奖励中出现钥匙）。
 * 本补丁只负责在开关开启时把「已拥有」直接置位，其余逻辑保持不变。
 */
@SpireInitializer
public class AutoSourceKeyMod {

    public static final String LIFE_CIRCLE_ID = "muelsyse:LifeCircle";
    public static final String NATURE_BREATH_ID = "muelsyse:NatureBreath";

    public AutoSourceKeyMod() {
        AutoSourceKeyConfig.load();
    }

    public static void initialize() {
        new AutoSourceKeyMod();
    }

    /**
     * 开局（或读档）时调用：
     * 开关开启则直接让玩家拥有溯源钥匙；
     * 开关关闭则按遗物的真实状态同步顶栏标志，清除上一局遗留在屏幕上的钥匙贴图。
     */
    public static void grant(AbstractPlayer p) {
        if (p == null) {
            return;
        }
        AbstractRelic relic = p.getRelic(LIFE_CIRCLE_ID);
        if (relic == null) {
            relic = p.getRelic(NATURE_BREATH_ID);
        }
        if (relic == null) {
            // 没有相关遗物就不可能持有钥匙，直接清掉上一局残留的标志
            SamiPatch.WhiteLockKey = false;
            return;
        }
        if (AutoSourceKeyConfig.enabled) {
            applyTo(relic);
        } else {
            SamiPatch.WhiteLockKey = readSourceKey(relic);
        }
    }

    /** 读取遗物当前是否已拥有溯源钥匙。 */
    public static boolean readSourceKey(AbstractRelic relic) {
        if (relic instanceof LifeCircle) {
            return ((LifeCircle) relic).sourceKey;
        }
        if (relic instanceof NatureBreath) {
            return ((NatureBreath) relic).sourceKey;
        }
        return false;
    }

    /** 针对单个遗物置位（读档回调时使用）。 */
    public static void applyTo(AbstractRelic relic) {
        if (!AutoSourceKeyConfig.enabled || relic == null) {
            return;
        }
        if (relic instanceof LifeCircle) {
            LifeCircle lc = (LifeCircle) relic;
            lc.sourceKey = true;
            lc.getSourceKey = false;
            SamiPatch.WhiteLockKey = true;
        } else if (relic instanceof NatureBreath) {
            NatureBreath nb = (NatureBreath) relic;
            nb.sourceKey = true;
            nb.getSourceKey = false;
            SamiPatch.WhiteLockKey = true;
        }
    }
}
