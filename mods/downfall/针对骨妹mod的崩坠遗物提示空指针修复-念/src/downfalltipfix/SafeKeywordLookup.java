package downfalltipfix;

import com.megacrit.cardcrawl.helpers.GameDictionary;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeMap;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * 关键词表访问的空指针兜底工具。
 *
 * 原版 AbstractRelic.initializeTips() 的流程是：
 *   s = GameDictionary.parentWord.get(词);
 *   ... new PowerTip(TipHelper.capitalize(s), GameDictionary.keywords.get(s));
 * 一旦某个词条被写进了 GameDictionary.keywords 却没有对应的 parentWord 记录，
 * parentWord.get() 返回 null，TipHelper.capitalize(null) 就会抛空指针，
 * 使遗物构造失败（例如崩坠的幽魂外质 Hecktoplasm 在首领宝箱里生成时闪退）。
 *
 * 这里把这两处 TreeMap.get 替换成空安全的查表：查不到时退回词条本身，
 * 这样提示框仍然能正常生成，而不是让整局游戏崩溃。
 */
public final class SafeKeywordLookup {

    private static final Logger logger = LogManager.getLogger("DownfallTipFix");
    private static final Set<String> reported = new HashSet<String>();

    private SafeKeywordLookup() {
    }

    /** 空安全的 TreeMap 查表；查不到时返回键本身（键为 null 时返回空串）。 */
    @SuppressWarnings("rawtypes")
    public static Object lookup(TreeMap map, Object key) {
        if (key == null) {
            return "";
        }
        Object value;
        try {
            value = map.get(key);
        } catch (RuntimeException e) {
            value = null;
        }
        if (value != null) {
            return value;
        }
        if (!(key instanceof String)) {
            return key;
        }
        String text = (String) key;
        if (map == GameDictionary.parentWord) {
            // 补齐缺失的父词条，避免后续（例如 BaseMod.getKeywordTitle）再踩同一个坑。
            GameDictionary.parentWord.put(text, text);
            reportOnce(text);
        }
        return text;
    }

    /** 原版仅用作能量图标占位符的词条，补齐后没有意义，跳过以免日志噪音。 */
    private static boolean isIconPlaceholder(String key) {
        return "[R]".equals(key) || "[G]".equals(key) || "[B]".equals(key)
                || "[W]".equals(key) || "[E]".equals(key);
    }

    /** 补齐 GameDictionary 中所有缺少 parentWord 记录的关键词（启动时调用一次）。 */
    public static void healKeywordDictionary() {
        if (GameDictionary.keywords.isEmpty()) {
            return;
        }
        StringBuilder healed = new StringBuilder();
        String[] keys = GameDictionary.keywords.keySet().toArray(new String[0]);
        for (String key : keys) {
            if (key == null || GameDictionary.parentWord.containsKey(key) || isIconPlaceholder(key)) {
                continue;
            }
            String description = GameDictionary.keywords.get(key);
            if (description == null) {
                continue;
            }
            GameDictionary.parentWord.put(key, key);
            if (healed.length() > 0) {
                healed.append(", ");
            }
            healed.append(key);
        }
        if (healed.length() > 0) {
            logger.info("[DownfallTipFix] 启动时补齐了缺少 parentWord 记录的关键词: " + healed);
        }
    }

    /** 为缺失的关键词别名补一条记录，使其能被 BaseMod.getKeywordTitle/Description 查到。 */
    public static void ensureKeywordAlias(String alias, String... candidates) {
        if (alias == null || GameDictionary.keywords.containsKey(alias)) {
            return;
        }
        String parent = null;
        String description = null;
        if (candidates != null) {
            for (String candidate : candidates) {
                if (candidate == null || !GameDictionary.keywords.containsKey(candidate)) {
                    continue;
                }
                parent = GameDictionary.parentWord.get(candidate);
                if (parent == null) {
                    parent = candidate;
                }
                description = GameDictionary.keywords.get(parent);
                if (description == null) {
                    description = GameDictionary.keywords.get(candidate);
                }
                if (description != null) {
                    break;
                }
            }
        }
        if (description == null) {
            return;
        }
        if (parent == null) {
            parent = alias;
        }
        GameDictionary.keywords.put(alias, description);
        GameDictionary.parentWord.put(alias, parent);
        logger.info("[DownfallTipFix] 已为关键词 " + alias + " 补充本地化别名 -> " + parent);
    }

    private static void reportOnce(String key) {
        if (key == null || reported.contains(key)) {
            return;
        }
        reported.add(key);
        logger.info("[DownfallTipFix] 关键词 \"" + key + "\" 缺少 parentWord 记录，已补齐，遗物提示不再空指针。");
    }
}
