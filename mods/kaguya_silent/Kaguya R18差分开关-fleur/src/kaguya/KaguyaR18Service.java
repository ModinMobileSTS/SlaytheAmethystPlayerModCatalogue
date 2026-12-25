package kaguya;

import com.evacipated.cardcrawl.mod.texturereplacer.TextureReplacer;

/**
 * Applies the R18 switch immediately: persists it, refreshes the character
 * select animation and re-registers / reloads the campfire scene textures.
 */
public final class KaguyaR18Service {
    private static final String[] SCENE_PATHS = {
        "images/scenes/silent1.png",
        "images/scenes/silent2.png",
        "images/scenes/silent3.png"
    };

    private KaguyaR18Service() {
    }

    static void apply(boolean enabled) {
        KaguyaInit.nsfw = enabled;
        KaguyaR18Config.save(enabled);
        try {
            KaguyaSelect.invalidate();
        } catch (Throwable throwable) {
            System.err.println("[Kaguya] Cannot refresh select animation: " + throwable);
        }
        try {
            KaguyaRigPack.register();
        } catch (Throwable throwable) {
            System.err.println("[Kaguya] Cannot refresh campfire scenes: " + throwable);
        }
        try {
            for (String path : SCENE_PATHS) {
                TextureReplacer.INSTANCE.reloadTexture$texturereplacer(path);
            }
        } catch (Throwable throwable) {
            System.err.println("[Kaguya] Cannot reload campfire scene textures: " + throwable);
        }
        boolean available = false;
        try {
            available = KaguyaR18Resolver.hasR18Assets();
        } catch (Throwable ignored) {
        }
        if (enabled && !available) {
            System.out.println("[Kaguya] R18 switch changed: nsfw=true (R18 assets not installed; normal/neko variants stay active)");
        } else {
            System.out.println("[Kaguya] R18 switch changed: nsfw=" + enabled);
        }
        KaguyaR18Patch.refreshHint();
    }
}
