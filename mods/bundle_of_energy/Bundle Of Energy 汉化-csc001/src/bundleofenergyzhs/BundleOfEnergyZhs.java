package bundleofenergyzhs;

import basemod.BaseMod;
import basemod.interfaces.EditKeywordsSubscriber;
import basemod.interfaces.EditStringsSubscriber;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;

/**
 * Bundle Of Energy 简体中文文本。
 *
 * 原模组只会读取它自己 jar 内的 eng 文本（receiveEditStrings 里写死了 defaultLanguage = eng），
 * 因此这里在它之后把所有文本重新写入 BaseMod 的语言包，覆盖掉同名条目。
 * 游戏语言为简体中文时生效，其他语言保持原样。
 */
@SpireInitializer
public class BundleOfEnergyZhs implements EditStringsSubscriber, EditKeywordsSubscriber {

    /** 本补丁 jar 内的文本位置（与原模组的 bundle_of_energy/localization/... 区分开）。 */
    private static final String LOC_ROOT = "bundle_of_energy_zhs/localization/zhs/";

    public static void initialize() {
        BaseMod.subscribe(new BundleOfEnergyZhs());
    }

    private static boolean useChinese() {
        return Settings.language == Settings.GameLanguage.ZHS;
    }

    @Override
    public void receiveEditStrings() {
        if (!useChinese()) {
            return;
        }
        load(RelicStrings.class, "RelicStrings.json");
        load(CardStrings.class, "CardStrings.json");
        load(PowerStrings.class, "PowerStrings.json");
        translateModBadge();
    }

    @Override
    public void receiveEditKeywords() {
        if (!useChinese()) {
            return;
        }
        // 关键词的触发名保持原样（它们是遗物描述里的引用键），只替换显示说明。
        BaseMod.addKeyword("bundle_of_energy", "Crisp Chaofan",
                new String[]{"Crisp Chaofan", "Crisp_Chaofan", "crisp chaofan", "crisp_chaofan"},
                "一件以角色模组《BladeGunner》创作者 Chaofan 为灵感设计的遗物。");
        BaseMod.addKeyword("bundle_of_energy", "Oceanic OccultPyromancer",
                new String[]{"Oceanic OccultPyromancer", "Oceanic_OccultPyromancer",
                        "oceanic occultPyromancer", "oceanic_occultPyromancer"},
                "一件以角色模组《The Bogwarden》美术 OccultPyromancer 为灵感设计的遗物。");
        BaseMod.addKeyword("bundle_of_energy", "Cinematic Canastus",
                new String[]{"Cinematic Canastus", "Cinematic_Canastus",
                        "cinematic canastus", "cinematic_canastus"},
                "SFM 动画师，也是角色模组《The Dreamwalker》的创作者。");
    }

    /** 单个文本文件读取失败时只记录日志，避免影响游戏启动。 */
    private static void load(Class<?> type, String fileName) {
        try {
            BaseMod.loadCustomStringsFile(type, LOC_ROOT + fileName);
        } catch (Throwable e) {
            System.out.println("[BundleOfEnergyZhs] 无法载入 " + fileName + "：" + e);
        }
    }

    /** 模组徽章/模组列表里显示的原版英文简介。 */
    private static void translateModBadge() {
        try {
            if (BundleOfEnergy.BundleOfEnergyMain.info != null) {
                BundleOfEnergy.BundleOfEnergyMain.info.Description =
                        "包含种类丰富的能量类遗物（最多 50 件），确保宝箱里总能开出足够的能量遗物！";
            }
        } catch (Throwable ignored) {
            // 拿不到 ModInfo 时保持原样即可。
        }
    }
}
