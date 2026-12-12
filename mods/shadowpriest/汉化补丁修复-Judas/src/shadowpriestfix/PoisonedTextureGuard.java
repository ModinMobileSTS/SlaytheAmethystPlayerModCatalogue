package shadowpriestfix;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import java.lang.reflect.Field;
import java.util.IdentityHashMap;

/**
 * 兜底 + 定位：RamSaver 替换过 Texture 实现，已释放的纹理在 bind() 时会抛
 * "Texture has been disposed"。这里在 SpriteBatch 切换纹理之前检查目标纹理是否
 * 已经被释放：若是，记录绘制调用栈并跳过这次切换，避免整局闪退。
 *
 * 正常修复生效时这里不会触发；一旦触发，日志里的栈就是闪退点。
 */
@SpirePatch2(
    clz = SpriteBatch.class,
    method = "switchTexture",
    paramtypez = {Texture.class}
)
public final class PoisonedTextureGuard {
    private static final IdentityHashMap<Class<?>, Field> FIELDS = new IdentityHashMap<Class<?>, Field>();
    private static boolean announced = false;

    private PoisonedTextureGuard() {
    }

    @SpirePrefixPatch
    public static SpireReturn<Void> Prefix(SpriteBatch __instance, Object[] __args) {
        Texture texture = __args != null && __args.length > 0 && __args[0] instanceof Texture
            ? (Texture) __args[0] : null;
        try {
            if (texture == null) {
                return SpireReturn.Continue();
            }
            Field field = fieldFor(texture.getClass());
            if (field == null) {
                return SpireReturn.Continue();
            }
            if (!field.getBoolean(texture)) {
                return SpireReturn.Continue();
            }
            String owner = ShadowCardTextures.reason(texture);
            Diag.logOnce("poison:" + (owner == null ? "<other>" : owner) + ":" + Diag.topCaller(),
                "BIND-POISONED owner=" + (owner == null ? "<other texture>" : owner)
                    + " tex=" + Diag.id(texture) + "\n" + Diag.callStack(16));
            return SpireReturn.Return();
        } catch (Throwable ignored) {
        }
        return SpireReturn.Continue();
    }

    private static Field fieldFor(Class<?> type) {
        if (FIELDS.containsKey(type)) {
            return FIELDS.get(type);
        }
        Field found = null;
        for (Class<?> c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField("explicitlyDisposed");
                f.setAccessible(true);
                found = f;
                break;
            } catch (Throwable ignored) {
            }
        }
        FIELDS.put(type, found);
        if (!announced) {
            announced = true;
            Diag.log("switchTexture guard armed: class=" + type.getName() + " fieldFound=" + (found != null));
        }
        return found;
    }
}
