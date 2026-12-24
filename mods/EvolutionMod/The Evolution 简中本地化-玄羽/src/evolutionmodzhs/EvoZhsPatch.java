package evolutionmodzhs;

import basemod.BaseMod;
import basemod.interfaces.EditKeywordsSubscriber;
import basemod.interfaces.EditStringsSubscriber;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.CharacterStrings;
import com.megacrit.cardcrawl.localization.OrbStrings;
import com.megacrit.cardcrawl.localization.PotionStrings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * 入口类：在模组自身加载完英文文本之后，用中文文本覆盖同名条目，
 * 并以中文重新注册模组关键字。
 *
 * 订阅顺序保证我们排在 EvolutionMod 之后（本补丁依赖 EvolutionMod），
 * 因此 BaseMod.loadCustomStrings 会覆盖掉模组刚载入的英文内容。
 */
@SpireInitializer
public class EvoZhsPatch implements EditStringsSubscriber, EditKeywordsSubscriber {

    private static final String RESOURCE_DIR = "evolutionmodzhs/localization/zhs/";

    public EvoZhsPatch() {
        BaseMod.subscribe(this);
    }

    public static void initialize() {
        new EvoZhsPatch();
    }

    @Override
    public void receiveEditStrings() {
        if (!ZhsText.isChinese()) {
            return;
        }
        int loaded = 0;
        loaded += loadStrings(CardStrings.class, "cards.json") ? 1 : 0;
        loaded += loadStrings(OrbStrings.class, "orbs.json") ? 1 : 0;
        loaded += loadStrings(CharacterStrings.class, "characters.json") ? 1 : 0;
        loaded += loadStrings(PotionStrings.class, "potions.json") ? 1 : 0;
        loaded += loadStrings(PowerStrings.class, "powers.json") ? 1 : 0;
        loaded += loadStrings(RelicStrings.class, "relics.json") ? 1 : 0;
        System.out.println("[TheEvolutionZhs] 已应用简体中文文本，文本文件数：" + loaded);
    }

    @Override
    public void receiveEditKeywords() {
        if (!ZhsText.isChinese()) {
            return;
        }
        ZhsText.registerKeywords();
    }

    private static boolean loadStrings(Class<?> type, String fileName) {
        String json = readResource(fileName);
        if (json == null) {
            System.out.println("[TheEvolutionZhs] 缺少本地化资源：" + fileName);
            return false;
        }
        BaseMod.loadCustomStrings(type, json);
        return true;
    }

    private static String readResource(String fileName) {
        String[] candidates = new String[]{
                "/" + RESOURCE_DIR + fileName,
                "/resources/" + RESOURCE_DIR + fileName
        };
        for (String path : candidates) {
            InputStream in = EvoZhsPatch.class.getResourceAsStream(path);
            if (in == null) {
                continue;
            }
            try {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                }
                in.close();
                return new String(out.toByteArray(), "UTF-8");
            } catch (IOException e) {
                System.out.println("[TheEvolutionZhs] 读取失败 " + path + "：" + e);
            }
        }
        return null;
    }
}
