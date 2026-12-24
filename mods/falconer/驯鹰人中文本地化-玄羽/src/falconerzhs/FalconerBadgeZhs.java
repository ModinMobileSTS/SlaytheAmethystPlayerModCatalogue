package falconerzhs;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import falconermod.BasicMod;

/**
 * 在模组注册徽章前把英文简介替换为中文。
 */
@SpirePatch2(clz = BasicMod.class, method = "receivePostInitialize", paramtypez = {})
public class FalconerBadgeZhs {

    private static final String EN_DESC = "Adds the Falconer character class.";
    private static final String ZH_DESC = "添加“驯鹰人”角色职业。";

    @SpirePrefixPatch
    public static void prefix() {
        try {
            if (!ZhsMessage.isChinese()) {
                return;
            }
            if (BasicMod.info != null && BasicMod.info.Description != null
                    && EN_DESC.equals(BasicMod.info.Description.trim())) {
                BasicMod.info.Description = ZH_DESC;
            }
        } catch (Throwable ignored) {
            // 失败时保留原文，不影响游戏运行
        }
    }
}
