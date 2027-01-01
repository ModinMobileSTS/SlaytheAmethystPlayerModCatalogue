package acaciaunlock;

import acacia.util.ConfigHelper;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import gongsunshaolib.signature.SignatureAchievementNotifications;
import java.util.ArrayList;
import me.antileaf.signature.utils.SignatureHelper;
import me.antileaf.signature.utils.internal.SignatureHelperInternal;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 安卡希雅Mod 全内容解锁：
 * 1) 衣柜三套服装（婚纱 / 泳装 / 地雷装）的解锁标记直接写入 Mod 配置；
 * 2) 全部带签名卡面的卡牌在 SignatureLib 中解锁并启用
 *    （GSSL 的签名挑战与 12 张卡的 Extreme 变体都依赖签名解锁状态，
 *     因此签名解锁后它们会自动全部解锁）。
 */
public final class AcaciaContentUnlock {
    private static final Logger logger = LogManager.getLogger("AcaciaUnlock");
    private static final String MOD_ID = "acaciamod";
    private static final String PREFIX = MOD_ID + ":";

    private AcaciaContentUnlock() {
    }

    /**
     * @return true 表示已经能确认 Mod 的签名注册表存在（解锁逻辑已执行完毕）。
     */
    public static boolean apply() {
        boolean outfitChanged = unlockOutfits();

        ArrayList<String> registeredIds = new ArrayList<String>();
        int unlockedNow = 0;
        int enabledNow = 0;

        ArrayList<AbstractCard> cards = CardLibrary.getAllCards();
        if (cards != null) {
            for (AbstractCard card : cards) {
                if (card == null || card.cardID == null || !card.cardID.startsWith(PREFIX)) {
                    continue;
                }
                String id = card.cardID;
                if (!SignatureHelperInternal.isRegistered(id)) {
                    continue;
                }
                registeredIds.add(id);
                if (!SignatureHelper.isUnlocked(id)) {
                    SignatureHelper.unlock(id, true);
                    unlockedNow++;
                    // 与 SignatureLib 的 EasyUnlock 行为一致：新解锁的签名同时启用
                    if (!SignatureHelper.isEnabled(id)) {
                        SignatureHelper.enable(id, true);
                        enabledNow++;
                    }
                }
            }
        }

        if (registeredIds.isEmpty()) {
            // 父 Mod 尚未注册完签名卡面（例如回调顺序不同），交给下一帧重试
            return false;
        }

        int unlockedTotal = 0;
        for (String id : registeredIds) {
            if (SignatureHelper.isUnlocked(id)) {
                unlockedTotal++;
            }
        }

        // 抑制批量解锁产生的成就弹窗/提示音（正常游玩时这些弹窗会 30 张卡集体刷屏）
        SignatureAchievementNotifications.clear();

        logger.info("[AcaciaUnlock] 解锁完成：签名=" + unlockedTotal + "/" + registeredIds.size()
                + "（本次新解锁=" + unlockedNow + "，本次启用=" + enabledNow + "）；衣柜 婚纱="
                + ConfigHelper.weddingUnlocked() + " 泳装=" + ConfigHelper.swimsuitUnlocked()
                + " 地雷装=" + ConfigHelper.isJiraiUnlocked()
                + (outfitChanged ? "（本次写入了衣柜解锁标记）" : ""));

        return true;
    }

    private static boolean unlockOutfits() {
        boolean changed = false;
        try {
            if (!ConfigHelper.weddingUnlocked() || !ConfigHelper.swimsuitUnlocked()) {
                ConfigHelper.unlockHeartOutfits(true);
                changed = true;
            }
        } catch (Throwable t) {
            logger.warn("[AcaciaUnlock] 解锁婚纱/泳装失败", t);
        }
        try {
            if (!ConfigHelper.isJiraiUnlocked()) {
                ConfigHelper.unlockJirai();
                changed = true;
            }
        } catch (Throwable t) {
            logger.warn("[AcaciaUnlock] 解锁地雷装失败", t);
        }
        return changed;
    }
}
