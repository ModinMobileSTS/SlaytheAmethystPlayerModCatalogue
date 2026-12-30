package somnambulantzhs;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import somnambulantmod.characters.TheSomnambulant;

@SpirePatch2(clz = TheSomnambulant.class, method = "getVampireText", paramtypez = {})
public class VampireTextPatch {

    @SpirePostfixPatch
    public static String postfix(String __result) {
        if (!SomnambulantZhs.useChinese()) {
            return __result;
        }
        return "走在漆黑的街道上，你遇见了几个身披斗篷的人，他们正在进行某种黑暗仪式。"
                + "当你走近时，他们诡异地同时转向你。他们中最高的一个露出尖牙，向你伸出一只苍白的手。"
                + " NL ~\"加入~ ~我们~ ~吧，~ ~困倦~ ~的~ ~家伙，~ ~来~ ~感受~ ~尖塔~ ~的~ ~梦境。\"~";
    }
}
