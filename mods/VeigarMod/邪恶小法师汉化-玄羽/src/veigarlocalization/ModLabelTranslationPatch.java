package veigarlocalization;

import basemod.ModLabel;
import basemod.ModPanel;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import java.util.function.Consumer;

@SpirePatch2(
        clz = ModLabel.class,
        method = com.evacipated.cardcrawl.modthespire.lib.SpirePatch.CONSTRUCTOR,
        paramtypez = {
                String.class,
                float.class,
                float.class,
                Color.class,
                BitmapFont.class,
                ModPanel.class,
                Consumer.class
        }
)
public class ModLabelTranslationPatch {

    @SpirePostfixPatch
    public static void postfix(ModLabel __instance) {
        if (!LocalizationHelper.isChinese() || __instance == null || __instance.text == null) {
            return;
        }
        String translated = translate(__instance.text);
        if (translated != null) {
            __instance.text = translated;
        }
    }

    private static String translate(String text) {
        if ("Enable voice lines".equals(text)) {
            return "启用语音";
        }
        if ("Skins".equals(text)) {
            return "皮肤";
        }
        if ("Original".equals(text)) {
            return "原版";
        }
        if ("White Mage".equals(text)) {
            return "白衣法师";
        }
        if ("Curling".equals(text)) {
            return "冰壶维迦";
        }
        if ("Greybeard".equals(text)) {
            return "灰胡子";
        }
        if ("Leprechaun".equals(text)) {
            return "小妖精";
        }
        if ("Baron".equals(text)) {
            return "男爵";
        }
        if ("Superb Villain".equals(text)) {
            return "超级反派";
        }
        if ("Bad Santa".equals(text)) {
            return "坏圣诞老人";
        }
        if ("Final Boss".equals(text)) {
            return "最终首领";
        }
        if ("Omega Squad".equals(text)) {
            return "欧米伽小队";
        }
        if ("Elderwood".equals(text)) {
            return "长者之森";
        }
        if ("Furyhorn Cosplay".equals(text)) {
            return "怒角装扮";
        }
        if ("Astronaut".equals(text)) {
            return "宇航员";
        }
        if ("Monster Tamer".equals(text)) {
            return "驯兽师";
        }
        if ("King Beegar".equals(text)) {
            return "蜂王贝加尔";
        }
        if ("Fright Night".equals(text)) {
            return "惊魂夜";
        }
        return null;
    }
}
