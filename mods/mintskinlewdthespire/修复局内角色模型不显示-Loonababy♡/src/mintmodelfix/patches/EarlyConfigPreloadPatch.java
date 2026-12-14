package mintmodelfix.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import mintmodelfix.MintModelConfig;

/**
 * 修复 mint 皮肤 mod 的开关读取时机。
 *
 * mintskinlewdthespire 在 BaseMod 的 PostInitialize 里才调用 MintModConfig.init() 读取开关，
 * 而 BaseMod 的 PostInitialize 是在 CardCrawlGame.create() 末尾（mode = SPLASH 之前）才触发；
 * 四个角色的 new Ironclad/TheSilent/Defect/Watcher 早就在 create() 里的
 * new CharacterManager() 中构造完毕，看到的是默认的 false，皮肤 Spine 模型从未加载。
 *
 * 这里在 create() 最开始就把同一份 SpireConfig 里的开关预读进 MintModConfig 的静态字段，
 * 稍后 MintModConfig.init() 再读一遍同样的值并注册设置面板。
 */
@SpirePatch2(clz = CardCrawlGame.class, method = "create", paramtypez = {})
public class EarlyConfigPreloadPatch {

    @SpirePrefixPatch
    public static void Prefix() {
        MintModelConfig.preload();
    }
}
