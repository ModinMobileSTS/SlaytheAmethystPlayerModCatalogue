package bundleofenergyzhs;

import BundleOfEnergy.BundleOfEnergyMain;
import basemod.BaseMod;
import basemod.interfaces.EditKeywordsSubscriber;
import basemod.interfaces.EditStringsSubscriber;
import com.badlogic.gdx.Gdx;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;

@SpireInitializer
public class BundleOfEnergyZhs implements EditStringsSubscriber, EditKeywordsSubscriber {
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
        try {
            String json = Gdx.files.internal(LOC_ROOT + "Keywords.json").readString("UTF-8");
            JsonArray array = new JsonParser().parse(json).getAsJsonArray();
            for (JsonElement element : array) {
                JsonObject object = element.getAsJsonObject();
                String properName = object.get("PROPER_NAME").getAsString();
                String description = object.get("DESCRIPTION").getAsString();
                JsonArray namesJson = object.getAsJsonArray("NAMES");
                String[] names = new String[namesJson.size()];
                for (int i = 0; i < names.length; i++) {
                    names[i] = namesJson.get(i).getAsString();
                }
                BaseMod.addKeyword("bundle_of_energy", properName, names, description);
            }
        } catch (Throwable t) {
            System.out.println("[BundleOfEnergyZhs] keyword load failed: " + t);
        }
    }

    private static void load(Class<?> type, String fileName) {
        try {
            BaseMod.loadCustomStringsFile(type, LOC_ROOT + fileName);
        } catch (Throwable e) {
            System.out.println("[BundleOfEnergyZhs] load failed: " + fileName + " -> " + e);
        }
    }

    private static void translateModBadge() {
        try {
            if (BundleOfEnergyMain.info != null) {
                BundleOfEnergyMain.info.Description = "\u5305\u542b\u79cd\u7c7b\u4e30\u5bcc\u7684\u80fd\u91cf\u7c7b\u9057\u7269\uff08\u6700\u591a 50 \u4ef6\uff09\uff0c\u786e\u4fdd\u5b9d\u7bb1\u91cc\u603b\u80fd\u5f00\u51fa\u8db3\u591f\u7684\u80fd\u91cf\u9057\u7269\uff01";
            }
        } catch (Throwable ignore) {
        }
    }
}
