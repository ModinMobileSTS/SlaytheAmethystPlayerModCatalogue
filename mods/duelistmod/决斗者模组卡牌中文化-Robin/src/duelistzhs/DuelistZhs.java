package duelistzhs;

import basemod.BaseMod;
import basemod.ReflectionHacks;
import basemod.interfaces.EditStringsSubscriber;
import com.badlogic.gdx.Gdx;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.CharacterStrings;
import com.megacrit.cardcrawl.localization.EventStrings;
import com.megacrit.cardcrawl.localization.LocalizedStrings;
import com.megacrit.cardcrawl.localization.OrbStrings;
import com.megacrit.cardcrawl.localization.PotionStrings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import com.megacrit.cardcrawl.localization.UIStrings;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 让 Duelist Mod 在简体中文环境下真正显示中文文本。
 *
 * 背景：模组自带的 duelistmod.helpers.Localization.localize() 只处理 ENG，
 * 其它语言一律回退到 "eng"，因此游戏内中文语言下仍会加载英文资源。
 * 由于模组自带的 zhs 文件并不完整（且缺少怪物/提示字符串文件，直接切换会崩溃），
 * 这里采用“覆盖法”：在父模组加载完英文之后，把已存在的中文条目覆盖进运行时的
 * LocalizedStrings 表，缺失条目继续保留英文；再叠加本补丁自带的补充翻译。
 *
 * 安全保护：旧版中文里某些 *Strings 的数组字段（如 OrbStrings.DESCRIPTION）比当前
 * 英文版本短，而模组代码按固定下标取值会越界崩溃，因此数组长度不足的条目会被跳过。
 */
@SpireInitializer
public class DuelistZhs implements EditStringsSubscriber {

    private static final String TAG = "[DuelistZhs] ";
    private static final String ENG_DIR = "duelistModResources/localization/eng/";
    private static final String ZHS_DIR = "duelistModResources/localization/zhs/";
    private static final boolean DIAG = false;

    public static void initialize() {
        new DuelistZhs();
    }

    public DuelistZhs() {
        BaseMod.subscribe(this);
    }

    @Override
    public void receiveEditStrings() {
        if (Settings.language != Settings.GameLanguage.ZHS) {
            return;
        }
        try {
            int[] cards = overlayCards();
            int patchCards = overlayPatchCards();
            int[] powers = overlayMap("DuelistMod-Power-Strings.json", "powers", PowerStrings.class);
            int[] relics = overlayMap("DuelistMod-Relic-Strings.json", "relics", RelicStrings.class);
            int[] potions = overlayMap("DuelistMod-Potion-Strings.json", "potions", PotionStrings.class);
            int[] orbs = overlayMap("DuelistMod-Orb-Strings.json", "orb", OrbStrings.class);
            int[] ui = overlayMap("DuelistMod-UI-Strings.json", "ui", UIStrings.class);
            int[] characters = overlayMap("DuelistMod-Character-Strings.json", "characters", CharacterStrings.class);
            int[] events = overlayMap("DuelistMod-Event-Strings.json", "events", EventStrings.class);
            logMissingIndexes();
            BaseMod.logger.info(TAG + "zhs overlay applied: cards=" + fmt(cards)
                    + " patchCards=" + patchCards
                    + " powers=" + fmt(powers)
                    + " relics=" + fmt(relics)
                    + " potions=" + fmt(potions)
                    + " orbs=" + fmt(orbs)
                    + " ui=" + fmt(ui)
                    + " characters=" + fmt(characters)
                    + " events=" + fmt(events));
        } catch (Throwable t) {
            BaseMod.logger.error(TAG + "zhs overlay failed", t);
        }
    }

    private String fmt(int[] pair) {
        return pair[0] + "(skip " + pair[1] + ")";
    }

    private int[] overlayCards() {
        return overlayMap("DuelistMod-Card-Strings.json", "cards", CardStrings.class);
    }

    private <T> int[] overlayMap(String fileName, String liveField, Class<T> valueClass) {
        String zhsPath = ZHS_DIR + fileName;
        if (!resourceExists(zhsPath)) {
            return new int[]{0, 0};
        }
        Map<String, Object> live = ReflectionHacks.getPrivateStatic(LocalizedStrings.class, liveField);
        if (live == null) {
            return new int[]{0, 0};
        }
        JsonObject zhs = BaseMod.gson.fromJson(read(zhsPath), JsonObject.class);
        String engPath = ENG_DIR + fileName;
        JsonObject eng = resourceExists(engPath) ? BaseMod.gson.fromJson(read(engPath), JsonObject.class) : null;

        int applied = 0;
        int skipped = 0;
        for (Map.Entry<String, JsonElement> entry : zhs.entrySet()) {
            String key = entry.getKey();
            // 只覆盖父模组已存在的键，避免写入已废弃的旧条目
            if (!live.containsKey(key)) {
                continue;
            }
            if (eng != null && !arrayFieldsCompatible(entry.getValue(), eng.get(key))) {
                skipped++;
                continue;
            }
            T value = BaseMod.gson.fromJson(entry.getValue(), valueClass);
            if (value != null) {
                live.put(key, value);
                applied++;
            }
        }
        if (skipped > 0) {
            BaseMod.logger.warn(TAG + fileName + " skipped " + skipped + " outdated entries with shorter arrays");
        }
        return new int[]{applied, skipped};
    }

    /**
     * 旧版中文条目的数组字段如果比当前英文条目短，模组代码按固定下标访问会越界，跳过该条目。
     */
    private boolean arrayFieldsCompatible(JsonElement zhsEntry, JsonElement engEntry) {
        if (engEntry == null || !engEntry.isJsonObject()) {
            return true;
        }
        if (zhsEntry == null || !zhsEntry.isJsonObject()) {
            return true;
        }
        JsonObject z = zhsEntry.getAsJsonObject();
        JsonObject e = engEntry.getAsJsonObject();
        for (Map.Entry<String, JsonElement> field : z.entrySet()) {
            JsonElement zv = field.getValue();
            if (zv == null || !zv.isJsonArray()) {
                continue;
            }
            JsonElement ev = e.get(field.getKey());
            if (ev != null && ev.isJsonArray() && ev.getAsJsonArray().size() > zv.getAsJsonArray().size()) {
                return false;
            }
        }
        return true;
    }

    private List<String> patchFiles() {
        List<String> files = new ArrayList<String>();
        files.add("duelistzhs/localization/zhs/cards_patch.json");
        for (int i = 2; i <= 60; i++) {
            String file = "duelistzhs/localization/zhs/cards_patch_" + i + ".json";
            if (resourceExists(file)) {
                files.add(file);
            }
        }
        return files;
    }

    private int overlayPatchCards() {
        Map<String, CardStrings> live = ReflectionHacks.getPrivateStatic(LocalizedStrings.class, "cards");
        if (live == null) {
            return 0;
        }
        Type type = new TypeToken<HashMap<String, CardStrings>>() { }.getType();
        int count = 0;
        for (String file : patchFiles()) {
            if (!resourceExists(file)) {
                BaseMod.logger.error(TAG + "patch resource missing: " + file);
                continue;
            }
            HashMap<String, CardStrings> patch = BaseMod.gson.fromJson(read(file), type);
            for (Map.Entry<String, CardStrings> entry : patch.entrySet()) {
                String key = entry.getKey();
                CardStrings incoming = entry.getValue();
                CardStrings current = live.get(key);
                if (current == null) {
                    live.put(key, incoming);
                } else {
                    if (incoming.NAME != null) {
                        current.NAME = incoming.NAME;
                    }
                    if (incoming.DESCRIPTION != null) {
                        current.DESCRIPTION = incoming.DESCRIPTION;
                    }
                    if (incoming.UPGRADE_DESCRIPTION != null) {
                        current.UPGRADE_DESCRIPTION = incoming.UPGRADE_DESCRIPTION;
                    }
                    if (incoming.EXTENDED_DESCRIPTION != null) {
                        current.EXTENDED_DESCRIPTION = incoming.EXTENDED_DESCRIPTION;
                    }
                }
                count++;
            }
        }
        return count;
    }

    /**
     * 临时诊断：按英文卡牌字符串的文件顺序输出仍未汉化的条目下标，便于分批翻译。
     */
    private void logMissingIndexes() {
        if (!DIAG) {
            return;
        }
        JsonObject eng = BaseMod.gson.fromJson(read(ENG_DIR + "DuelistMod-Card-Strings.json"), JsonObject.class);
        JsonObject zhs = BaseMod.gson.fromJson(read(ZHS_DIR + "DuelistMod-Card-Strings.json"), JsonObject.class);
        String rawEng = read(ENG_DIR + "DuelistMod-Card-Strings.json");
        List<Integer> missingIdx = new ArrayList<Integer>();
        int index = 0;
        for (Map.Entry<String, JsonElement> e : eng.entrySet()) {
            boolean translated = false;
            JsonElement z = zhs.get(e.getKey());
            if (z != null && z.isJsonObject()) {
                JsonElement n = z.getAsJsonObject().get("NAME");
                translated = n != null && hasCjk(n.getAsString());
            }
            if (!translated) {
                missingIdx.add(index);
                if (index == 529 || index % 40 == 0) {
                    int pos = rawEng.indexOf("\"" + e.getKey() + "\"");
                    BaseMod.logger.info(TAG + "DIAGPOS " + index + " " + e.getKey() + " " + pos);
                }
            }
            index++;
        }
        BaseMod.logger.info(TAG + "DIAG total=" + index + " missing=" + missingIdx.size());
        for (int start = 0; start < missingIdx.size(); start += 40) {
            StringBuilder sb = new StringBuilder();
            for (int i = start; i < Math.min(start + 40, missingIdx.size()); i++) {
                if (sb.length() > 0) {
                    sb.append(',');
                }
                sb.append(missingIdx.get(i));
            }
            BaseMod.logger.info(TAG + "DIAGIDX " + start + " " + sb);
        }
    }

    private boolean hasCjk(String s) {
        if (s == null) {
            return false;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= 0x4E00 && c <= 0x9FFF) {
                return true;
            }
        }
        return false;
    }

    private boolean resourceExists(String path) {
        return Gdx.files.internal(path).exists();
    }

    private String read(String path) {
        return Gdx.files.internal(path).readString("UTF-8");
    }
}
