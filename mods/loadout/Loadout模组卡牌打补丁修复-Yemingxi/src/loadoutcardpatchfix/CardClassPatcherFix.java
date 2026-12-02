package loadoutcardpatchfix;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.cards.AbstractCard;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import javassist.CannotCompileException;
import javassist.ClassPool;
import javassist.CtClass;
import javassist.CtConstructor;
import javassist.CtMethod;
import javassist.NotFoundException;
import javassist.expr.ExprEditor;
import javassist.expr.MethodCall;
import loadout.LoadoutMod;
import loadout.util.CardClassPatcher;
import loadout.util.SuperClassFilter;
import org.clapper.util.classutil.AbstractClassFilter;
import org.clapper.util.classutil.AndClassFilter;
import org.clapper.util.classutil.ClassFilter;
import org.clapper.util.classutil.ClassFinder;
import org.clapper.util.classutil.ClassInfo;
import org.clapper.util.classutil.ClassModifiersClassFilter;
import org.clapper.util.classutil.InterfaceOnlyClassFilter;
import org.clapper.util.classutil.NotClassFilter;

/**
 * Loadout 1.2.4 的 CardClassPatcher.run() 会把所有异常塞进
 * {@code catch (Exception ignored) { logger.info("Error patching {}!", ...) }}，
 * 于是每个"打不上"的 mod 卡只留一行类名，真实原因被吞掉（日志里 5034 条）。
 *
 * 真实失败点已核对：
 *  - update 步骤用 {@code ctClass.getDeclaredMethod("upgrade")}，只找本类声明的 upgrade()；
 *  - 头像步骤用 {@code ctClass.getDeclaredMethod("getPortraitImage")}，而 BaseMod 的
 *    CustomCard 自己声明了 getPortraitImage()，因此绝大多数不重写它的 mod 卡在这里抛
 *    NotFoundException —— 本体卡不是 CustomCard 子类，所以恰好全部"成功"。
 *
 * 本补丁用前缀接管 run()，重新实现同一套逻辑但：
 *  - 构造器 / upgrade / 头像三步各自独立 try-catch，任一步失败不影响其它步骤；
 *  - upgrade 与 getPortraitImage 沿继承链查找（找到覆盖它的那个类，同一个类只插一次）；
 *  - 头像插入代码改为空值安全（getTexture 返回 null 时退回原立绘）；
 *  - 真实异常带堆栈打出来（最多 8 条）并输出每批统计，不再静默吞掉。
 */
@SpirePatch2(clz = CardClassPatcher.class, method = "run", paramtypez = {})
public class CardClassPatcherFix {
    /** BaseMod 的 CustomCard，用字符串避免补丁类过早加载它。 */
    private static final String CUSTOM_CARD = "basemod.abstracts.CustomCard";

    private static final String MODIFY_SRC =
            "loadout.savables.CardModifications.modifyIfExist(this);";

    private static final String UPGRADE_BGN =
            "loadout.patches.AdditionalUpgradePatches.additionalUpgrade(this, ";

    private static final String PORTRAIT_SRC =
            "{ java.lang.String loadoutFixId = loadout.patches.AbstractCardPatch.getCustomPortraitId(this);"
            + " if (loadoutFixId != null && !loadoutFixId.isEmpty()) {"
            + " com.badlogic.gdx.graphics.Texture loadoutFixTex ="
            + " loadout.portraits.CardPortraitManager.INSTANCE.getTexture(loadoutFixId);"
            + " if (loadoutFixTex != null) { return loadoutFixTex; } } }";

    private static final Set<String> DONE_UPGRADE = Collections.synchronizedSet(new HashSet<String>());
    private static final Set<String> DONE_PORTRAIT = Collections.synchronizedSet(new HashSet<String>());

    private static int reported = 0;

    @SpirePrefixPatch
    public static SpireReturn<Void> Prefix(CardClassPatcher __instance) {
        try {
            if (replaceRun(__instance)) {
                return SpireReturn.Return();
            }
            return SpireReturn.Continue();
        } catch (Throwable t) {
            report("CardClassPatcher.run (setup)", t);
            // 交回 Loadout 原始实现，保证不会因为本补丁而完全不打补丁
            return SpireReturn.Continue();
        }
    }

    /** @return true 表示已由本补丁处理完毕，跳过 Loadout 原始 run()。 */
    private static boolean replaceRun(CardClassPatcher instance) {
        ClassFinder finder = (ClassFinder) readField(instance, "finder");
        ClassPool pool = (ClassPool) readField(instance, "clazzPool");
        String label = String.valueOf(readField(instance, "threadName"));
        if (finder == null || pool == null) {
            return false;
        }

        Collection<ClassInfo> found = new ArrayList<ClassInfo>();
        ClassFilter filter = new AndClassFilter(
                new NotClassFilter(new InterfaceOnlyClassFilter()),
                new NotClassFilter(new AbstractClassFilter()),
                new ClassModifiersClassFilter(Modifier.PUBLIC),
                new SuperClassFilter(pool, AbstractCard.class));
        try {
            finder.findClasses(found, filter);
        } catch (Throwable t) {
            report("ClassFinder(" + label + ")", t);
            return false;
        }
        writeField(instance, "list", found);

        CtClass customCard = null;
        try {
            customCard = pool.get(CUSTOM_CARD);
        } catch (Throwable t) {
            report("pool.get(" + CUSTOM_CARD + ")", t);
        }

        int total = 0;
        int patched = 0;
        int classErrors = 0;
        int ctorErrors = 0;
        int upgradeErrors = 0;
        int upgradeMissing = 0;
        int portraitErrors = 0;
        int portraitMissing = 0;

        for (ClassInfo classInfo : found) {
            total++;
            String className = classInfo.getClassName();
            CtClass ctClass;
            try {
                ctClass = pool.get(className);
            } catch (Throwable t) {
                classErrors++;
                report(className + " (pool.get)", t);
                continue;
            }

            boolean touched = false;

            // 1) 构造器：每个构造器单独容错
            CtConstructor[] ctors;
            try {
                ctors = ctClass.getDeclaredConstructors();
            } catch (Throwable t) {
                ctors = new CtConstructor[0];
                ctorErrors++;
                report(className + " (getDeclaredConstructors)", t);
            }
            for (CtConstructor ctor : ctors) {
                try {
                    ctor.insertAfter(MODIFY_SRC);
                    touched = true;
                } catch (Throwable t) {
                    ctorErrors++;
                    report(className + ".<init>", t);
                }
            }

            // 2) upgrade()：沿继承链找实际声明它的类
            try {
                CtMethod upgrade = findDeclared(ctClass, "upgrade", "()V");
                if (upgrade == null) {
                    upgradeMissing++;
                } else {
                    instrumentUpgrade(upgrade);
                    touched = true;
                }
            } catch (Throwable t) {
                upgradeErrors++;
                report(className + ".upgrade", t);
            }

            // 3) getPortraitImage()：同样沿继承链查找，只对 CustomCard 子类处理
            if (customCard != null) {
                try {
                    if (ctClass.subtypeOf(customCard)) {
                        CtMethod portrait = findDeclared(ctClass, "getPortraitImage",
                                "()Lcom/badlogic/gdx/graphics/Texture;");
                        if (portrait == null) {
                            portraitMissing++;
                        } else {
                            instrumentPortrait(portrait);
                            touched = true;
                        }
                    }
                } catch (Throwable t) {
                    portraitErrors++;
                    report(className + ".getPortraitImage", t);
                }
            }

            if (touched) {
                patched++;
            }
        }

        if (total > 0) {
            LoadoutMod.logger.info("[LoadoutFix] " + label
                    + " classes=" + total
                    + " patched=" + patched
                    + " ctorErrors=" + ctorErrors
                    + " upgradeErrors=" + upgradeErrors
                    + " upgradeNotFound=" + upgradeMissing
                    + " portraitErrors=" + portraitErrors
                    + " portraitNotFound=" + portraitMissing
                    + " classErrors=" + classErrors);
        }
        return true;
    }

    private static void instrumentUpgrade(CtMethod upgrade) throws CannotCompileException {
        CtClass owner = upgrade.getDeclaringClass();
        synchronized (DONE_UPGRADE) {
            if (DONE_UPGRADE.contains(owner.getName())) {
                return;
            }
            final boolean[] doUpgrade = {true, true, true, true};
            upgrade.instrument(new ExprEditor() {
                @Override
                public void edit(MethodCall m) throws CannotCompileException {
                    String methodName = m.getMethodName();
                    if ("upgradeBaseCost".equals(methodName)) {
                        doUpgrade[0] = false;
                    } else if ("upgradeDamage".equals(methodName)) {
                        doUpgrade[1] = false;
                    } else if ("upgradeBlock".equals(methodName)) {
                        doUpgrade[2] = false;
                    } else if ("upgradeMagicNumber".equals(methodName)) {
                        doUpgrade[3] = false;
                    }
                }
            });
            upgrade.insertAfter(UPGRADE_BGN + doUpgrade[0] + ", " + doUpgrade[1]
                    + ", " + doUpgrade[2] + ", " + doUpgrade[3] + ");");
            DONE_UPGRADE.add(owner.getName());
        }
    }

    private static void instrumentPortrait(CtMethod portrait) throws CannotCompileException {
        CtClass owner = portrait.getDeclaringClass();
        synchronized (DONE_PORTRAIT) {
            if (DONE_PORTRAIT.contains(owner.getName())) {
                return;
            }
            portrait.insertBefore(PORTRAIT_SRC);
            DONE_PORTRAIT.add(owner.getName());
        }
    }

    /** 先找本类声明的方法，找不到再沿父类链向上找。 */
    private static CtMethod findDeclared(CtClass ctClass, String name, String signature)
            throws NotFoundException {
        CtClass current = ctClass;
        while (current != null) {
            for (CtMethod method : current.getDeclaredMethods()) {
                if (method.getName().equals(name) && method.getSignature().equals(signature)) {
                    return method;
                }
            }
            current = current.getSuperclass();
        }
        return null;
    }

    private static Object readField(Object target, String name) {
        try {
            Field field = target.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(target);
        } catch (Throwable t) {
            return null;
        }
    }

    private static void writeField(Object target, String name, Object value) {
        try {
            Field field = target.getClass().getDeclaredField(name);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Throwable ignored) {
            // 只是保持 Loadout 内部状态一致，失败无影响
        }
    }

    /** 带堆栈输出真实异常，最多 8 条，其余只统计。 */
    private static void report(String where, Throwable t) {
        synchronized (CardClassPatcherFix.class) {
            if (reported >= 8) {
                return;
            }
            reported++;
        }
        LoadoutMod.logger.warn("[LoadoutFix] failed patching " + where, t);
    }
}
