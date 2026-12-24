package steammerchant.feminizecompat;

import SteamMerchant.NewShopScreen;
import com.badlogic.gdx.graphics.Texture;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Field;

/**
 * 娘化开启时，把 Steam 风格商店的指向手图片替换为娘化模组的指向手。
 * 在 setImages() 之后替换静态 handImg，随后 init() 会用新图片尺寸计算 HAND_W/HAND_H。
 */
@SpirePatch2(clz = NewShopScreen.class, method = "setImages", paramtypez = {})
public class ShopHandPatch {
    private static final Logger logger = LogManager.getLogger(ShopHandPatch.class.getName());
    private static final String HAND_FIELD = "handImg";

    @SpirePostfixPatch
    public static void postfix() {
        if (!FeminizeState.isMerchantFeminizationActive()) {
            return;
        }
        try {
            Texture feminizedHand = ImageMaster.loadImage(FeminizeState.MERCHANT_HAND);
            if (feminizedHand == null) {
                logger.warn("未找到娘化指向手图片：" + FeminizeState.MERCHANT_HAND);
                return;
            }
            Field handField = NewShopScreen.class.getDeclaredField(HAND_FIELD);
            handField.setAccessible(true);
            Texture original = (Texture) handField.get(null);
            handField.set(null, feminizedHand);
            logger.info("已将商店指向手图片替换为娘化版本：" + FeminizeState.MERCHANT_HAND);
            if (original != null && original != feminizedHand) {
                try {
                    original.dispose();
                } catch (Throwable t) {
                    logger.warn("释放原指向手图片失败", t);
                }
            }
        } catch (Throwable t) {
            logger.warn("替换娘化指向手图片失败", t);
        }
    }
}
