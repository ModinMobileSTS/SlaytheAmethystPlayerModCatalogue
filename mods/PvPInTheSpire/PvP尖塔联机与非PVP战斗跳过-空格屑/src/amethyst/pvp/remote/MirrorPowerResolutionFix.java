package amethyst.pvp.remote;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.powers.AbstractPower;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import java.lang.reflect.Constructor;
import java.util.HashMap;
import pvp_in_the_spire.character.ControlMoster;
import pvp_in_the_spire.character.PlayerMonster;
import pvp_in_the_spire.powers.PowerMapping;

/**
 * 让父模组能镜像「带命名空间 ID 的自定义 power」。
 *
 * <p>父模组同步 buff 时只发 power 的 ID 字符串（{@code powerEncode} 写的是
 * {@code power.ID}），接收端用 {@code PowerMapping.getPowerById} 还原：
 *
 * <pre>
 * PowerCreate creator = creatorMapper.get(powerId);
 * if (creator == null) return null;      // 未登记的一律丢弃
 * </pre>
 *
 * <p>{@code creatorMapper} 里只有原版 power 和父模组自己登记的几个 ID。像
 * {@code valencina:OdinEye}（BaseMod 风格的 {@code 模组ID:名字}）根本查不到，
 * 于是对面的替身上**完全没有这个 buff**：图标不显示、金额不显示、伤害结算也不算，
 * 只有 buff 主人自己的客户端才结算 → 就出现「对方视角减伤生效、我方视角全额」。
 *
 * <p>这里在 {@code getPowerById} 前面加兜底：只处理带 {@code :} 的 ID（原版 ID 不含冒号，
 * 所以不影响父模组已有逻辑），按 {@code 模组ID:名字} 猜类名加载，并缓存结果。
 * 找不到类就原样交回父模组（行为与现在一致，不会更糟）。
 */
public final class MirrorPowerResolutionFix {

    private static final HashMap<String, Class<?>> CLASS_CACHE = new HashMap<String, Class<?>>();
    private static final HashMap<String, Constructor<?>> CTOR_CACHE = new HashMap<String, Constructor<?>>();
    private static final HashMap<String, Boolean> FAILED = new HashMap<String, Boolean>();
    private static final HashMap<String, Boolean> LOGGED = new HashMap<String, Boolean>();

    private static long lastDiscardLog = 0L;

    /** 常见自定义 power 类名规律，按命中概率排序。 */
    private static final String[] NAME_PATTERNS = {
            "%s.powers.%sPower",
            "%s.powers.%s",
            "%s.%sPower",
            "%s.%s",
            "%s.power.%sPower",
            "%s.powers.%sPowerPower",
    };

    private MirrorPowerResolutionFix() {
    }

    @SpirePatch2(clz = PowerMapping.class, method = "getPowerById",
            paramtypez = {String.class, AbstractCreature.class, int.class, boolean.class})
    public static class ResolveModdedPowerId {
        @SpirePrefixPatch
        public static SpireReturn<AbstractPower> prefix(String powerId, AbstractCreature owner,
                                                        int amount, boolean isSourceMonster) {
            try {
                // 非战斗房间（火堆 / 商店 / 事件 / 宝箱 / 奖励 / 切幕）：父模组的
                // ApplyPowerAction 构造里 AbstractDungeon.getMonsters() 会空指针，
                // 所以任何 buff 包（包括原版 ID）一律丢弃。
                // 在 getPowerById 里返回 null 是安全的：powerDecode 已经把
                // ID / owner / 层数全部读完，applyPowerDecode 会因 null 提前 return，
                // 字节流不会错位。
                if (!NonCombatMonsterGroupGuard.battleRoomReady()) {
                    logDiscard(powerId);
                    return SpireReturn.Return((AbstractPower) null);
                }
                // 原版 power 的 ID 不含冒号，全部交回父模组处理
                if (powerId == null || powerId.indexOf(':') < 0) {
                    return SpireReturn.Continue();
                }
                // 只镜像「替身」身上的 buff：真实玩家由父模组原本的逻辑处理，不要插手
                if (!isProxy(owner)) {
                    return SpireReturn.Continue();
                }
                AbstractPower built = build(powerId, owner, amount);
                if (built == null) {
                    return SpireReturn.Continue();
                }
                if (LOGGED.put(powerId, Boolean.TRUE) == null) {
                    RemoteSupport.log("[PvP-Diag] mirrored modded power: " + powerId
                            + " -> " + built.getClass().getName() + " x" + amount);
                }
                return SpireReturn.Return(built);
            } catch (Throwable t) {
                // 兜底：构造失败时保持父模组原行为
                return SpireReturn.Continue();
            }
        }
    }

    private static void logDiscard(String powerId) {
        long now = System.currentTimeMillis();
        if (now - lastDiscardLog < 4000L) {
            return;
        }
        lastDiscardLog = now;
        RemoteSupport.log("[PvP-Diag] dropped a power packet outside a battle room: " + powerId);
    }

    private static AbstractPower build(String powerId, AbstractCreature owner, int amount) {
        if (owner == null || FAILED.containsKey(powerId)) {
            return null;
        }
        Class<?> type = CLASS_CACHE.get(powerId);
        if (type == null) {
            type = resolveClass(powerId);
            if (type == null || !AbstractPower.class.isAssignableFrom(type)) {
                FAILED.put(powerId, Boolean.TRUE);
                return null;
            }
            CLASS_CACHE.put(powerId, type);
        }
        Constructor<?> ctor = pickConstructor(type);
        if (ctor == null) {
            FAILED.put(powerId, Boolean.TRUE);
            return null;
        }
        try {
            Class<?>[] params = ctor.getParameterTypes();
            Object instance;
            if (params.length == 1) {
                instance = ctor.newInstance(owner);
            } else if (params.length == 2 && params[1] == int.class) {
                instance = ctor.newInstance(owner, Integer.valueOf(amount));
            } else if (params.length == 2 && params[1] == boolean.class) {
                instance = ctor.newInstance(owner, Boolean.FALSE);
            } else if (params.length == 3 && params[2] == int.class) {
                instance = ctor.newInstance(owner, owner, Integer.valueOf(amount));
            } else if (params.length == 3 && params[2] == boolean.class) {
                instance = ctor.newInstance(owner, Integer.valueOf(amount), Boolean.FALSE);
            } else {
                return null;
            }
            return instance instanceof AbstractPower ? normalize((AbstractPower) instance, powerId, owner) : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static boolean isProxy(AbstractCreature creature) {
        return creature instanceof PlayerMonster || creature instanceof ControlMoster;
    }

    /** 有的 mod 把字段放在别处初始化，这里补全必需字段，避免父模组后续 NPE。 */
    private static AbstractPower normalize(AbstractPower power, String powerId, AbstractCreature owner) {
        if (power.ID == null) {
            power.ID = powerId;
        }
        if (power.name == null) {
            power.name = powerId;
        }
        if (power.owner == null) {
            power.owner = owner;
        }
        if (power.type == null) {
            power.type = AbstractPower.PowerType.BUFF;
        }
        if (power.description == null) {
            power.description = power.name;
        }
        return power;
    }

    /** {@code 模组ID:名字} → 猜类名（{@code 模组ID.powers.名字Power} 等）。 */
    private static Class<?> resolveClass(String powerId) {
        int idx = powerId.indexOf(':');
        String namespace = powerId.substring(0, idx);
        String name = powerId.substring(idx + 1);
        if (namespace.isEmpty() || name.isEmpty()) {
            return null;
        }
        for (int i = 0; i < NAME_PATTERNS.length; ++i) {
            Class<?> type = loadClass(String.format(NAME_PATTERNS[i], namespace, name));
            if (type != null) {
                return type;
            }
        }
        // 有些 mod 的 ID 里带了额外前缀，例如 valencina:power:OdinEye 之类
        String trimmed = name;
        int colon = trimmed.lastIndexOf(':');
        if (colon >= 0 && colon + 1 < trimmed.length()) {
            trimmed = trimmed.substring(colon + 1);
            for (int i = 0; i < NAME_PATTERNS.length; ++i) {
                Class<?> type = loadClass(String.format(NAME_PATTERNS[i], namespace, trimmed));
                if (type != null) {
                    return type;
                }
            }
        }
        return null;
    }

    private static Class<?> loadClass(String className) {
        try {
            ClassLoader loader = Thread.currentThread().getContextClassLoader();
            if (loader != null) {
                return Class.forName(className, false, loader);
            }
        } catch (Throwable ignored) {
            // 换一种方式再试
        }
        try {
            return Class.forName(className);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Constructor<?> pickConstructor(Class<?> type) {
        Constructor<?> cached = CTOR_CACHE.get(type.getName());
        if (cached != null) {
            return cached;
        }
        Constructor<?> ctor = findConstructor(type, new Class<?>[]{AbstractCreature.class, int.class});
        if (ctor == null) {
            ctor = findConstructor(type, new Class<?>[]{AbstractCreature.class});
        }
        if (ctor == null) {
            ctor = findConstructor(type, new Class<?>[]{AbstractCreature.class, AbstractCreature.class, int.class});
        }
        if (ctor == null) {
            ctor = findConstructor(type, new Class<?>[]{AbstractCreature.class, int.class, boolean.class});
        }
        if (ctor != null) {
            CTOR_CACHE.put(type.getName(), ctor);
        }
        return ctor;
    }

    private static Constructor<?> findConstructor(Class<?> type, Class<?>[] params) {
        try {
            Constructor<?> ctor = type.getDeclaredConstructor(params);
            ctor.setAccessible(true);
            return ctor;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
