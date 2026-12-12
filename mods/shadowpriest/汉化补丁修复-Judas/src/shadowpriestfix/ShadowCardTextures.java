package shadowpriestfix;

import basemod.BaseMod;
import basemod.interfaces.PostInitializeSubscriber;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.evacipated.cardcrawl.modthespire.lib.SpireInitializer;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.helpers.CardLibrary;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * 收集影牧师（shadowpriest）卡牌使用的所有纹理（含 MOD 缓存的卡面大图），
 * 用于识别并保护它们不被释放。
 */
@SpireInitializer
public final class ShadowCardTextures implements PostInitializeSubscriber {
    private static final IdentityHashMap<Texture, String> GUARDED = new IdentityHashMap<Texture, String>();

    private ShadowCardTextures() {
    }

    public static void initialize() {
        BaseMod.subscribe(new ShadowCardTextures());
    }

    @Override
    public void receivePostInitialize() {
        int cards = 0;
        AbstractCard sample = null;
        try {
            Map raw = CardLibrary.cards;
            if (raw != null) {
                for (Object v : raw.values()) {
                    if (!(v instanceof AbstractCard)) {
                        continue;
                    }
                    AbstractCard card = (AbstractCard) v;
                    if (!isShadowpriestCard(card)) {
                        continue;
                    }
                    ++cards;
                    if (sample == null) {
                        sample = card;
                    }
                    registerCard(card);
                }
            }
        } catch (Throwable t) {
            Diag.log("init failed: " + t + "\n" + Diag.stack(t));
        }
        Diag.log("init: shadowpriestCards=" + cards + " guardedTextures=" + GUARDED.size()
            + " closeFix=" + SharedPortraitDisposeFix.isAvailable());
        logLinkage(sample);
    }

    /** 诊断：确认补丁能解析父 MOD 的类。 */
    private static void logLinkage(AbstractCard sample) {
        try {
            Class<?> priest = Class.forName("shadowpriest.cards.PriestCard");
            Diag.log("linkage: PriestCard sameLoader="
                + (priest.getClassLoader() == ShadowCardTextures.class.getClassLoader())
                + " sampleIsPriestCard=" + (sample != null && priest.isInstance(sample)));
        } catch (Throwable t) {
            Diag.log("linkage: FAILED to resolve shadowpriest.cards.PriestCard: " + t);
        }
    }

    public static boolean isShadowpriestCard(Object card) {
        return card != null && card.getClass().getName().startsWith("shadowpriest");
    }

    public static String reason(Texture t) {
        return t == null ? null : GUARDED.get(t);
    }

    public static void guard(Texture t, String why) {
        if (t != null && !GUARDED.containsKey(t)) {
            GUARDED.put(t, why);
        }
    }

    private static void registerCard(AbstractCard card) {
        guardRegion(card.portrait, card.cardID + ":portrait");
        guardRegion(card.jokePortrait, card.cardID + ":jokePortrait");
        for (Class<?> type = card.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                Class<?> ft = field.getType();
                if (!Texture.class.isAssignableFrom(ft) && !TextureRegion.class.isAssignableFrom(ft)) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Object value = field.get(card);
                    if (value instanceof Texture) {
                        guard((Texture) value, card.cardID + ":" + field.getName());
                    } else if (value instanceof TextureRegion) {
                        guard(((TextureRegion) value).getTexture(), card.cardID + ":" + field.getName());
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        try {
            Method m = findGetPortraitImage(card.getClass());
            if (m != null) {
                m.setAccessible(true);
                Object value = m.invoke(card);
                if (value instanceof Texture) {
                    guard((Texture) value, card.cardID + ":getPortraitImage");
                }
            }
        } catch (Throwable t) {
            Diag.logOnce("portraitImageFail", "getPortraitImage failed for " + card.cardID + ": " + t);
        }
    }

    private static void guardRegion(Object region, String why) {
        if (region instanceof TextureRegion) {
            guard(((TextureRegion) region).getTexture(), why);
        }
    }

    private static Method findGetPortraitImage(Class<?> start) {
        for (Class<?> type = start; type != null && type != Object.class; type = type.getSuperclass()) {
            try {
                Method m = type.getDeclaredMethod("getPortraitImage");
                if (m.getReturnType() == Texture.class) {
                    return m;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }
}
