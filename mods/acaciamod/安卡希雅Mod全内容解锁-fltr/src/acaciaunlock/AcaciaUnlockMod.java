package acaciaunlock;

import basemod.BaseMod;
import basemod.interfaces.PostInitializeSubscriber;
import basemod.interfaces.PostUpdateSubscriber;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@SpireInitializer
public class AcaciaUnlockMod implements PostInitializeSubscriber, PostUpdateSubscriber {
    private static final Logger logger = LogManager.getLogger("AcaciaUnlock");
    private static final int MAX_ATTEMPTS = 10;

    private static boolean applied = false;
    private static int attempts = 0;

    public static void initialize() {
        BaseMod.subscribe(new AcaciaUnlockMod());
    }

    @Override
    public void receivePostInitialize() {
        tryApply();
    }

    @Override
    public void receivePostUpdate() {
        if (applied || attempts >= MAX_ATTEMPTS) {
            return;
        }
        // PostInitialize 阶段若父 Mod 尚未注册完签名卡面，则在首帧再重试一次
        tryApply();
    }

    private static void tryApply() {
        if (applied) {
            return;
        }
        attempts++;
        try {
            if (AcaciaContentUnlock.apply()) {
                applied = true;
            }
        } catch (Throwable t) {
            logger.warn("[AcaciaUnlock] 解锁过程出现异常", t);
        }
    }
}
