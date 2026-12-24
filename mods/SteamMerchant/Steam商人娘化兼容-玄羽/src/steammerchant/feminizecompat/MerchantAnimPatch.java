package steammerchant.feminizecompat;

import SteamMerchant.SteamMerchant;
import com.esotericsoftware.spine.Skeleton;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.characters.AnimatedNpc;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 让 Steam 风格商人的商人立绘跟随娘化模组：
 * 娘化开启时改用娘化商人的 Spine 资源，并在娘化模组打开 R18 开关时切换到 nsfw 皮肤。
 */
@SpirePatch2(clz = SteamMerchant.class, method = SpirePatch.CONSTRUCTOR, paramtypez = { float.class, float.class })
public class MerchantAnimPatch {
    private static final Logger logger = LogManager.getLogger(MerchantAnimPatch.class.getName());

    /** 与 SteamMerchant 原构造函数中 AnimatedNpc 的偏移保持一致。 */
    private static final float NPC_OFFSET_X = 256.0f;
    private static final float NPC_OFFSET_Y = 30.0f;
    private static final String IDLE_ANIMATION = "idle";
    private static final String NSFW_SKIN = "nsfw";

    @SpirePostfixPatch
    public static void postfix(SteamMerchant __instance) {
        if (!FeminizeState.isMerchantFeminizationActive()) {
            return;
        }
        AnimatedNpc feminized;
        try {
            feminized = new AnimatedNpc(
                    SteamMerchant.DRAW_X + NPC_OFFSET_X * Settings.scale,
                    AbstractDungeon.floorY + NPC_OFFSET_Y * Settings.scale,
                    FeminizeState.MERCHANT_ATLAS,
                    FeminizeState.MERCHANT_JSON,
                    IDLE_ANIMATION);
        } catch (Throwable t) {
            logger.warn("加载娘化商人立绘失败，继续使用原商人立绘", t);
            return;
        }
        AnimatedNpc original = __instance.anim;
        __instance.anim = feminized;
        if (original != null) {
            try {
                original.dispose();
            } catch (Throwable t) {
                logger.warn("释放原商人立绘失败", t);
            }
        }
        boolean nsfw = FeminizeState.isNsfwEnabled();
        if (nsfw) {
            try {
                Skeleton skeleton = feminized.skeleton;
                if (skeleton != null) {
                    skeleton.setSkin(NSFW_SKIN);
                    skeleton.setSlotsToSetupPose();
                }
            } catch (Throwable t) {
                nsfw = false;
                logger.warn("切换娘化商人 nsfw 皮肤失败", t);
            }
        }
        logger.info("已应用娘化商人立绘：" + FeminizeState.MERCHANT_ATLAS + (nsfw ? "（nsfw 皮肤）" : ""));
    }
}
