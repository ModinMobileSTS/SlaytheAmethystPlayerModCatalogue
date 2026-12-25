package duelistzhs;

import basemod.BaseMod;
import basemod.ReflectionHacks;
import basemod.interfaces.EditKeywordsSubscriber;
import basemod.interfaces.EditStringsSubscriber;
import com.badlogic.gdx.Gdx;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.CharacterStrings;
import com.megacrit.cardcrawl.localization.EventStrings;
import com.megacrit.cardcrawl.localization.LocalizedStrings;
import com.megacrit.cardcrawl.localization.MonsterStrings;
import com.megacrit.cardcrawl.localization.OrbStrings;
import com.megacrit.cardcrawl.localization.PotionStrings;
import com.megacrit.cardcrawl.localization.PowerStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import com.megacrit.cardcrawl.localization.TutorialStrings;
import com.megacrit.cardcrawl.localization.UIStrings;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
public class DuelistZhs implements EditStringsSubscriber, EditKeywordsSubscriber {

    private static final String TAG = "[DuelistZhs] ";
    private static final String ENG_DIR = "duelistModResources/localization/eng/";
    private static final String ZHS_DIR = "duelistModResources/localization/zhs/";
    private static final String PATCH_DIR = "duelistzhs/localization/zhs/";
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
            int[] characters = overlayMap("DuelistMod-Character-Strings.json", "characters", CharacterStrings.class);
            int[] events = overlayMap("DuelistMod-Event-Strings.json", "events", EventStrings.class);
            int uiKeys = overlayUiWithDict();
            int[] tutorials = overlayOwn("DuelistMod-Tip-Strings.json", "tutorials", TutorialStrings.class);
            int[] monsters = overlayOwn("DuelistMod-Monster-Strings.json", "monsters", MonsterStrings.class);
            int patchPowers = overlayPatchMap("powers", "powers", PowerStrings.class);
            int patchRelics = overlayPatchMap("relics", "relics", RelicStrings.class);
            int patchPotions = overlayPatchMap("potions", "potions", PotionStrings.class);
            int patchOrbs = overlayPatchMap("orbs", "orb", OrbStrings.class);
            int patchEvents = overlayPatchMap("events", "events", EventStrings.class);
            logMissingIndexes();
            logUntranslated();
            dumpUntranslated();
            BaseMod.logger.info(TAG + "zhs overlay applied: cards=" + fmt(cards)
                    + " patchCards=" + patchCards
                    + " powers=" + fmt(powers)
                    + " relics=" + fmt(relics)
                    + " potions=" + fmt(potions)
                    + " orbs=" + fmt(orbs)
                    + " patchPowers=" + patchPowers + " patchRelics=" + patchRelics + " patchPotions=" + patchPotions
                    + " patchOrbs=" + patchOrbs + " patchEvents=" + patchEvents
                    + " uiKeys=" + uiKeys
                    + " tutorials=" + fmt(tutorials)
                    + " monsters=" + fmt(monsters)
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
        int failed = 0;
        for (Map.Entry<String, JsonElement> entry : zhs.entrySet()) {
            String key = entry.getKey();
            // 只覆盖父模组已存在的键，避免写入已废弃的旧条目
            if (!live.containsKey(key)) {
                continue;
            }
            JsonElement engEntry = eng == null ? null : eng.get(key);
            JsonElement merged = engEntry == null ? entry.getValue() : mergeEntry(entry.getValue(), engEntry);
            T value = BaseMod.gson.fromJson(merged, valueClass);
            if (value != null) {
                live.put(key, value);
                applied++;
            } else {
                failed++;
            }
        }
        return new int[]{applied, failed};
    }

    /**
     * 用本补丁自带的整份译文文件（提示、怪物名/台词等）直接覆盖运行时表，
     * 数组长度与英文原文保持一致，避免模组按固定下标取值时越界。
     */
    private <T> int[] overlayOwn(String fileName, String liveField, Class<T> valueClass) {
        String path = PATCH_DIR + fileName;
        if (!resourceExists(path)) {
            return new int[]{0, 0};
        }
        Map<String, Object> live = ReflectionHacks.getPrivateStatic(LocalizedStrings.class, liveField);
        if (live == null) {
            return new int[]{0, 0};
        }
        JsonObject src = BaseMod.gson.fromJson(read(path), JsonObject.class);
        int applied = 0;
        int failed = 0;
        for (Map.Entry<String, JsonElement> entry : src.entrySet()) {
            T value = BaseMod.gson.fromJson(entry.getValue(), valueClass);
            if (value != null) {
                live.put(entry.getKey(), value);
                applied++;
            } else {
                failed++;
            }
        }
        return new int[]{applied, failed};
    }

    /**
     * UI 文本（设置菜单标签、选项说明、挑战模式说明等）以英文原条目为骨架，
     * 逐条按“英文原文 -> 中文”字典替换，从而保证数组下标与原文完全一致。
     */
    private int overlayUiWithDict() {
        String engPath = ENG_DIR + "DuelistMod-UI-Strings.json";
        if (!resourceExists(engPath)) {
            return 0;
        }
        Map<String, UIStrings> live = ReflectionHacks.getPrivateStatic(LocalizedStrings.class, "ui");
        if (live == null) {
            return 0;
        }
        String dictPath = PATCH_DIR + "ui_text_dict.json";
        JsonObject dict = resourceExists(dictPath)
                ? BaseMod.gson.fromJson(read(dictPath), JsonObject.class)
                : new JsonObject();
        JsonObject eng = BaseMod.gson.fromJson(read(engPath), JsonObject.class);
        int keys = 0;
        int replaced = 0;
        for (Map.Entry<String, JsonElement> entry : eng.entrySet()) {
            JsonElement value = entry.getValue();
            if (value == null || !value.isJsonObject()) {
                continue;
            }
            JsonObject obj = BaseMod.gson.fromJson(value, JsonObject.class);
            replaced += translateUiNode(obj, dict);
            UIStrings incoming = BaseMod.gson.fromJson(obj, UIStrings.class);
            if (incoming != null) {
                live.put(entry.getKey(), incoming);
                keys++;
            }
        }
        BaseMod.logger.info(TAG + "ui dict overlay: keys=" + keys + " replacedTexts=" + replaced);
        return keys;
    }

    private int translateUiNode(JsonObject obj, JsonObject dict) {
        int replaced = 0;
        for (Map.Entry<String, JsonElement> field : obj.entrySet()) {
            JsonElement val = field.getValue();
            if (val == null) {
                continue;
            }
            if (val.isJsonArray()) {
                JsonArray arr = val.getAsJsonArray();
                for (int i = 0; i < arr.size(); i++) {
                    JsonElement el = arr.get(i);
                    if (el != null && el.isJsonPrimitive() && el.getAsJsonPrimitive().isString()) {
                        JsonElement zh = dict.get(el.getAsString());
                        if (zh != null && zh.isJsonPrimitive()) {
                            arr.set(i, guardedUiText(el.getAsString(), zh.getAsString()));
                            replaced++;
                        }
                    }
                }
            } else if (val.isJsonPrimitive() && val.getAsJsonPrimitive().isString()) {
                JsonElement zh = dict.get(val.getAsString());
                if (zh != null && zh.isJsonPrimitive()) {
                    field.setValue(guardedUiText(val.getAsString(), zh.getAsString()));
                    replaced++;
                }
            }
        }
        return replaced;
    }

    /**
     * 父模组会把部分 UI 文本当成“列表片段”拼接后再用 indexOf/lastIndexOf(",") 截断，
     * 因此中文译文必须保留英文原文里的结构字符（半角逗号、NL 换行标记），否则会在
     * 战斗开始时抛 StringIndexOutOfBoundsException。这里做一道兵库。
     */
    private static com.google.gson.JsonElement guardedUiText(String eng, String zh) {
        String out = zh == null ? "" : zh;
        if (eng != null) {
            if (eng.trim().endsWith(",") && !out.trim().endsWith(",")) {
                out = out + ",";
            }
            if (eng.contains("NL") && !out.contains("NL")) {
                out = out + " NL";
            }
        }
        return new com.google.gson.JsonPrimitive(out);
    }

    /**
     * 关键词提示：父模组把英文关键词注册进了游戏词典，这里在之后追加中文关键词
     * （保留英文名以免英文文本失效），这样中文卡牌描述里的关键词也能弹出中文提示。
     */
    @Override
    public void receiveEditKeywords() {
        if (Settings.language != Settings.GameLanguage.ZHS) {
            return;
        }
        try {
            String engPath = ENG_DIR + "DuelistMod-Keyword-Strings.json";
            String zhsPath = ZHS_DIR + "DuelistMod-Keyword-Strings.json";
            if (!resourceExists(engPath) || !resourceExists(zhsPath)) {
                return;
            }
            JsonArray eng = BaseMod.gson.fromJson(read(engPath), JsonArray.class);
            JsonArray zhs = BaseMod.gson.fromJson(read(zhsPath), JsonArray.class);
            Map<String, JsonObject> engByName = new HashMap<String, JsonObject>();
            for (int i = 0; i < eng.size(); i++) {
                JsonObject o = eng.get(i).getAsJsonObject();
                for (String n : namesOf(o)) {
                    engByName.put(n.toLowerCase(), o);
                }
            }
            Set<String> done = new HashSet<String>();
            Set<String> matchedEng = new HashSet<String>();
            int applied = registerKeywordsFrom(zhs, engByName, done, matchedEng);
            int patchApplied = 0;
            String patchPath = PATCH_DIR + "keywords_patch.json";
            if (resourceExists(patchPath)) {
                JsonArray patch = BaseMod.gson.fromJson(read(patchPath), JsonArray.class);
                patchApplied = registerKeywordsFrom(patch, engByName, done, matchedEng);
            }
            BaseMod.logger.info(TAG + "zhs keywords registered: " + applied + " patch=" + patchApplied
                    + " (zhs=" + zhs.size() + " eng=" + eng.size() + ")");
            int missing = 0;
            for (int i = 0; i < eng.size(); i++) {
                JsonObject o = eng.get(i).getAsJsonObject();
                String ep = str(o, "PROPER_NAME");
                String key = ep == null ? "" : ep.toLowerCase();
                if (key.isEmpty() || matchedEng.contains(key)) {
                    continue;
                }
                missing++;
                BaseMod.logger.info(TAG + "KEYMISS " + missing + " NAME=" + ep + " NAMES=" + namesOf(o)
                        + " DESC=" + str(o, "DESCRIPTION"));
            }
            if (missing > 0) {
                BaseMod.logger.info(TAG + "KEYMISS total=" + missing);
            }
        } catch (Throwable t) {
            BaseMod.logger.error(TAG + "zhs keyword overlay failed", t);
        }
    }

    private int registerKeywordsFrom(JsonArray src, Map<String, JsonObject> engByName,
                                     Set<String> done, Set<String> matchedEng) {
        int applied = 0;
        for (int i = 0; i < src.size(); i++) {
            JsonObject z = src.get(i).getAsJsonObject();
            String proper = str(z, "PROPER_NAME");
            String desc = str(z, "DESCRIPTION");
            if (proper == null || proper.isEmpty() || desc == null || desc.isEmpty() || !hasCjk(desc)) {
                continue;
            }
            List<String> names = new ArrayList<String>();
            List<String> zhsNames = namesOf(z);
            addNames(names, zhsNames);
            JsonObject e = null;
            for (String n : zhsNames) {
                JsonObject found = engByName.get(n.toLowerCase());
                if (found != null) {
                    e = found;
                    break;
                }
            }
            if (e != null) {
                addNames(names, namesOf(e));
                String ep = str(e, "PROPER_NAME");
                if (ep != null) {
                    matchedEng.add(ep.toLowerCase());
                }
            }
            String first = names.isEmpty() ? proper : names.get(0);
            if (!done.add(first.toLowerCase())) {
                continue;
            }
            BaseMod.addKeyword(proper, names.toArray(new String[0]), desc);
            applied++;
        }
        return applied;
    }

    private List<String> namesOf(JsonObject o) {
        List<String> out = new ArrayList<String>();
        JsonElement n = o.get("NAMES");
        if (n != null && n.isJsonArray()) {
            for (JsonElement el : n.getAsJsonArray()) {
                if (el != null && el.isJsonPrimitive() && el.getAsJsonPrimitive().isString()) {
                    String s = el.getAsString();
                    if (s != null && !s.isEmpty()) {
                        out.add(s);
                    }
                }
            }
        }
        return out;
    }

    private void addNames(List<String> target, List<String> src) {
        for (String s : src) {
            boolean dup = false;
            for (String t : target) {
                if (t.equalsIgnoreCase(s)) {
                    dup = true;
                    break;
                }
            }
            if (!dup) {
                target.add(s);
            }
        }
    }

    private String str(JsonObject o, String field) {
        JsonElement el = o.get(field);
        if (el != null && el.isJsonPrimitive() && el.getAsJsonPrimitive().isString()) {
            return el.getAsString();
        }
        return null;
    }

    /**
     * 旧版中文条目可能比当前英文条目少一些数组元素（模组按固定下标访问会越界），
     * 因此以英文条目为骨架：数组元素逐个用中文替换（仅当该元素确实为中文），
     * 中文缺失的元素保留英文，数组长度始终与英文原文一致。
     */
    private JsonElement mergeEntry(JsonElement zhsEntry, JsonElement engEntry) {
        if (engEntry == null || !engEntry.isJsonObject() || zhsEntry == null || !zhsEntry.isJsonObject()) {
            return zhsEntry;
        }
        JsonObject e = BaseMod.gson.fromJson(engEntry, JsonObject.class);
        JsonObject z = zhsEntry.getAsJsonObject();
        for (Map.Entry<String, JsonElement> field : z.entrySet()) {
            String name = field.getKey();
            JsonElement zv = field.getValue();
            JsonElement ev = e.get(name);
            if (zv == null) {
                continue;
            }
            if (ev != null && ev.isJsonArray() && zv.isJsonArray()) {
                JsonArray ea = ev.getAsJsonArray();
                JsonArray za = zv.getAsJsonArray();
                int n = Math.min(ea.size(), za.size());
                for (int i = 0; i < n; i++) {
                    String zs = prim(za.get(i));
                    if (zs != null && hasCjk(zs)) {
                        ea.set(i, za.get(i));
                    }
                }
            } else if (zv.isJsonArray()) {
                e.add(name, zv);
            } else {
                String zs = prim(zv);
                if (zs != null && hasCjk(zs)) {
                    e.add(name, zv);
                } else if (ev == null) {
                    e.add(name, zv);
                }
            }
        }
        return e;
    }

    private String prim(JsonElement el) {
        if (el != null && el.isJsonPrimitive() && el.getAsJsonPrimitive().isString()) {
            return el.getAsString();
        }
        return null;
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

    /**
     * 诊断：统计运行时的各个字符串表里仍然没有中文的条目，便于逐批补译。
     */
    private void logUntranslated() {
        reportRemaining("cards", "cards", "NAME", "DESCRIPTION");
        reportRemaining("powers", "powers", "NAME", "DESCRIPTIONS");
        reportRemaining("relics", "relics", "NAME", "DESCRIPTION");
        reportRemaining("potions", "potions", "NAME", "DESCRIPTIONS");
        reportRemaining("orb", "orbs", "NAME", "DESCRIPTION");
        reportRemaining("ui", "ui", null, "TEXT");
        reportRemaining("characters", "characters", null, "NAMES");
        reportRemaining("events", "events", "NAME", "DESCRIPTIONS");
        reportRemaining("tutorials", "tutorials", null, "TEXT");
        reportRemaining("monsters", "monsters", "NAME", "DIALOG");
    }

    private void reportRemaining(String liveField, String label, String nameField, String descField) {
        Map<String, Object> live = ReflectionHacks.getPrivateStatic(LocalizedStrings.class, liveField);
        if (live == null) {
            return;
        }
        StringBuilder names = new StringBuilder();
        StringBuilder descs = new StringBuilder();
        int badName = 0;
        int badDesc = 0;
        for (Map.Entry<String, Object> e : live.entrySet()) {
            JsonElement tree = BaseMod.gson.toJsonTree(e.getValue());
            if (tree == null || !tree.isJsonObject()) {
                continue;
            }
            JsonObject o = tree.getAsJsonObject();
            if (nameField != null && !objHasCjk(o, nameField)) {
                badName++;
                if (badName <= 80) {
                    if (names.length() > 0) {
                        names.append(", ");
                    }
                    names.append(e.getKey());
                }
            }
            if (descField != null && !objHasCjk(o, descField)) {
                badDesc++;
                if (badDesc <= 80) {
                    if (descs.length() > 0) {
                        descs.append(", ");
                    }
                    descs.append(e.getKey());
                }
            }
        }
        BaseMod.logger.info(TAG + "REMAIN " + label + " name=" + badName + " desc=" + badDesc);
        if (badName > 0) {
            BaseMod.logger.info(TAG + "REMAINNAME " + label + " " + names);
        }
        if (badDesc > 0) {
            BaseMod.logger.info(TAG + "REMAINDESC " + label + " " + descs);
        }
    }

    private boolean objHasCjk(JsonObject o, String field) {
        JsonElement v = o.get(field);
        if (v == null) {
            return false;
        }
        if (v.isJsonArray()) {
            for (JsonElement el : v.getAsJsonArray()) {
                String s = prim(el);
                if (s != null && s.trim().length() > 0 && hasCjk(s)) {
                    return true;
                }
            }
            return false;
        }
        String s = prim(v);
        return s != null && hasCjk(s);
    }

    private List<String> patchFilesFor(String prefix) {
        List<String> files = new ArrayList<String>();
        String first = PATCH_DIR + prefix + "_patch.json";
        if (resourceExists(first)) {
            files.add(first);
        }
        for (int i = 2; i <= 60; i++) {
            String file = PATCH_DIR + prefix + "_patch_" + i + ".json";
            if (resourceExists(file)) {
                files.add(file);
            }
        }
        return files;
    }

    /**
     * 用本补丁自带的覆盖文件（powers_patch.json 等）逐字段替换运行时的字符串条目，
     * 未提供的字段（或非中文的元素）保留原有内容。
     */
    @SuppressWarnings("unchecked")
    private <T> int overlayPatchMap(String prefix, String liveField, Class<T> valueClass) {
        Map<String, Object> live = ReflectionHacks.getPrivateStatic(LocalizedStrings.class, liveField);
        if (live == null) {
            return 0;
        }
        int count = 0;
        for (String file : patchFilesFor(prefix)) {
            JsonObject patch = BaseMod.gson.fromJson(read(file), JsonObject.class);
            for (Map.Entry<String, JsonElement> entry : patch.entrySet()) {
                String key = entry.getKey();
                Object cur = live.get(key);
                if (cur == null) {
                    continue;
                }
                JsonElement base = BaseMod.gson.toJsonTree(cur);
                JsonElement merged = mergePatchOverride(entry.getValue(), base);
                T value = BaseMod.gson.fromJson(merged, valueClass);
                if (value != null) {
                    live.put(key, value);
                    count++;
                }
            }
        }
        return count;
    }

    private JsonElement mergePatchOverride(JsonElement ours, JsonElement base) {
        if (base == null || !base.isJsonObject() || ours == null || !ours.isJsonObject()) {
            return ours;
        }
        JsonObject b = BaseMod.gson.fromJson(base, JsonObject.class);
        JsonObject o = ours.getAsJsonObject();
        for (Map.Entry<String, JsonElement> field : o.entrySet()) {
            String name = field.getKey();
            JsonElement ov = field.getValue();
            JsonElement bv = b.get(name);
            if (ov == null) {
                continue;
            }
            if (ov.isJsonArray() && bv != null && bv.isJsonArray()) {
                JsonArray oa = ov.getAsJsonArray();
                JsonArray ba = bv.getAsJsonArray();
                int n = Math.min(oa.size(), ba.size());
                for (int i = 0; i < n; i++) {
                    String s = prim(oa.get(i));
                    if (s != null && hasCjk(s)) {
                        ba.set(i, oa.get(i));
                    }
                }
            } else if (ov.isJsonArray()) {
                b.add(name, ov);
            } else {
                String s = prim(ov);
                if (s != null && hasCjk(s)) {
                    b.add(name, ov);
                }
            }
        }
        return b;
    }

    /**
     * 把仍然没有中文的本模组条目（英文原文，含完整字段）输出到日志，供后续批量翻译。
     */
    private void dumpUntranslated() {
        dumpCategory("cards", "cards", "DESCRIPTION");
        dumpCategory("powers", "powers", "DESCRIPTIONS");
        dumpCategory("relics", "relics", "DESCRIPTIONS");
        dumpCategory("potions", "potions", "DESCRIPTIONS");
        dumpCategory("orb", "orbs", "DESCRIPTION");
        dumpCategory("events", "events", "DESCRIPTIONS");
    }

    private void dumpCategory(String liveField, String label, String descField) {
        Map<String, Object> live = ReflectionHacks.getPrivateStatic(LocalizedStrings.class, liveField);
        if (live == null) {
            return;
        }
        int n = 0;
        for (Map.Entry<String, Object> e : live.entrySet()) {
            String key = e.getKey();
            if (key == null || !key.startsWith("theDuelist:")) {
                continue;
            }
            JsonElement tree = BaseMod.gson.toJsonTree(e.getValue());
            if (tree == null || !tree.isJsonObject()) {
                continue;
            }
            JsonObject o = tree.getAsJsonObject();
            boolean nameOk = objHasCjk(o, "NAME");
            boolean descOk = objHasCjk(o, descField) || objHasCjk(o, "EXTENDED_DESCRIPTION");
            if (nameOk && descOk) {
                continue;
            }
            n++;
            BaseMod.logger.info(TAG + "EN " + label + " " + key + " " + BaseMod.gson.toJson(o));
        }
        BaseMod.logger.info(TAG + "EN total " + label + "=" + n);
    }

    private boolean resourceExists(String path) {
        return Gdx.files.internal(path).exists();
    }

    private String read(String path) {
        return Gdx.files.internal(path).readString("UTF-8");
    }
}
