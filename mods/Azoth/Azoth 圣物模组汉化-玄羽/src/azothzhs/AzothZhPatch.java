package azothzhs;

import Azoth.relics.RunicSphere;
import basemod.BaseMod;
import basemod.ModLabeledToggleButton;
import basemod.ModPanel;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.evacipated.cardcrawl.mod.stslib.Keyword;
import com.evacipated.cardcrawl.modthespire.lib.ByRef;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.google.gson.Gson;
import com.megacrit.cardcrawl.actions.animations.TalkAction;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import com.megacrit.cardcrawl.localization.UIStrings;
import java.util.function.Consumer;

/**
 * Azoth's Reliquariam 汉化补丁。
 *
 * 原模组在 receiveEditStrings 中无条件加载 eng 文本，因此这里在同样的时机
 * 追加加载 zhs 文本（BaseMod 的本地化表使用 putAll，后加载会覆盖先加载的值），
 * 这样只有当游戏语言为简体中文时才会替换为中文，其他语言保持原文。
 */
public class AzothZhPatch {

    private static final String LOCALIZATION_DIR = "AzothResources/localization/zhs/";
    private static final String MOD_ID = "azoth";

    public static boolean isSimplifiedChinese() {
        return Settings.language == Settings.GameLanguage.ZHS;
    }

    /** 在 Azoth 加载完英文文本后，若为简体中文则追加（覆盖）中文文本。 */
    @SpirePatch2(clz = Azoth.Azoth.class, method = "receiveEditStrings", paramtypez = {})
    public static class EditStringsPatch {
        @SpirePostfixPatch
        public static void Postfix() {
            if (!isSimplifiedChinese()) {
                return;
            }
            BaseMod.loadCustomStringsFile(PowerStrings.class, LOCALIZATION_DIR + "DefaultMod-Power-Strings.json");
            BaseMod.loadCustomStringsFile(RelicStrings.class, LOCALIZATION_DIR + "DefaultMod-Relic-Strings.json");
            BaseMod.loadCustomStringsFile(UIStrings.class, LOCALIZATION_DIR + "DefaultMod-UI-Strings.json");
        }
    }

    /** 中文环境下用中文关键词描述重新注册模组关键词。 */
    @SpirePatch2(clz = Azoth.Azoth.class, method = "receiveEditKeywords", paramtypez = {})
    public static class EditKeywordsPatch {
        @SpirePostfixPatch
        public static void Postfix() {
            if (!isSimplifiedChinese()) {
                return;
            }
            Gson gson = new Gson();
            String json = Gdx.files.internal(LOCALIZATION_DIR + "DefaultMod-Keyword-Strings.json").readString("UTF-8");
            Keyword[] keywords = gson.fromJson(json, Keyword[].class);
            if (keywords != null) {
                for (Keyword keyword : keywords) {
                    BaseMod.addKeyword(MOD_ID, keyword.PROPER_NAME, keyword.NAMES, keyword.DESCRIPTION);
                }
            }
        }
    }

    /** 符文宝珠（RunicSphere）的遗物统计文本为硬编码英文，这里替换为中文。 */
    @SpirePatch2(clz = RunicSphere.class, method = "getStatsDescription", paramtypez = {})
    public static class RunicSphereStatsPatch {
        @SpirePostfixPatch
        public static String Postfix(String __result) {
            if (!isSimplifiedChinese() || __result == null) {
                return __result;
            }
            return __result.replace("HP Healed: ", "已回复生命：");
        }
    }

    /** 符文宝珠（RunicSphere）的扩展统计文本为硬编码英文，这里替换为中文。 */
    @SpirePatch2(clz = RunicSphere.class, method = "getExtendedStatsDescription", paramtypez = {int.class, int.class})
    public static class RunicSphereExtendedStatsPatch {
        @SpirePostfixPatch
        public static String Postfix(String __result) {
            if (!isSimplifiedChinese() || __result == null) {
                return __result;
            }
            return __result.replace("HP Healed: ", "已回复生命：")
                    .replace(" NL Per turn: ", " NL 每回合：")
                    .replace(" NL Per combat: ", " NL 每场战斗：");
        }
    }

    /** 模组设置面板中的占位选项标签为硬编码英文，这里替换为中文。 */
    @SpirePatch2(clz = ModLabeledToggleButton.class, method = "<ctor>", paramtypez = {String.class, float.class, float.class,
            Color.class, BitmapFont.class, boolean.class, ModPanel.class, Consumer.class, Consumer.class})
    public static class ModSettingsLabelPatch {
        @SpirePrefixPatch
        public static void Prefix(@ByRef String[] labelText) {
            if (!isSimplifiedChinese() || labelText == null || labelText[0] == null) {
                return;
            }
            if ("Temporary Text - planning enable/disabling relics here.".equals(labelText[0])) {
                labelText[0] = "临时文本——计划在此启用/禁用遗物。";
            } else if ("Button 2".equals(labelText[0])) {
                labelText[0] = "按钮 2";
            }
        }
    }

    /** 模组菜单中显示的徽章名称与简介为硬编码英文，这里替换为中文（仅针对本模组）。 */
    @SpirePatch2(clz = BaseMod.class, method = "registerModBadge", paramtypez = {com.badlogic.gdx.graphics.Texture.class,
            String.class, String.class, String.class, ModPanel.class})
    public static class ModBadgePatch {
        @SpirePrefixPatch
        public static void Prefix(@ByRef String[] name, @ByRef String[] desc) {
            if (!isSimplifiedChinese()) {
                return;
            }
            if (name != null && "Azoth's Relics".equals(name[0])) {
                name[0] = "阿佐斯的遗物";
                if (desc != null && "Some new basic Relics".equals(desc[0])) {
                    desc[0] = "一些新的基础遗物。";
                }
            }
        }
    }

    /** 战斗中的英文台词（硬编码）替换为中文。 */
    @SpirePatch2(clz = TalkAction.class, method = "<ctor>", paramtypez = {boolean.class, String.class, float.class, float.class})
    public static class TalkTextPatch {
        @SpirePrefixPatch
        public static void Prefix(@ByRef String[] text) {
            if (!isSimplifiedChinese() || text == null || text[0] == null) {
                return;
            }
            if ("Is this perfected yet?".equals(text[0])) {
                text[0] = "这算完美了吗？";
            } else if ("Calipers would be good here!".equals(text[0])) {
                text[0] = "这时候有夹钳就好了！";
            }
        }
    }
}
