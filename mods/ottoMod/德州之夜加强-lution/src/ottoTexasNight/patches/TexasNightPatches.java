package ottoTexasNight.patches;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import ottoMod.cards.TexasNight;

/**
 * 德州之夜：金币收益加强 + 卡面描述修正。
 *
 * 原卡：0 费稀有技能，消耗 / 保留 / 墓地，打出后获得 25 金币（升级 30），
 * 并施加“下回合死亡”（下个回合开始时失去 99999 点生命）。
 * 卡面写的却是“首次抽到时 保留 一回合”，而实现里是直接 retain = true，
 * 也就是每回合都会保留，因此这里把描述改成实际的“保留”。
 */
public final class TexasNightPatches {

    /** 未升级：75 金币。 */
    private static final int GOLD = 75;
    /** 升级后：120 金币。 */
    private static final int GOLD_UPGRADED = 120;

    /** !M! 会读取 magicNumber，所以金币数值与卡面自动保持一致。 */
    private static final String DESCRIPTION = "保留 。获得 !M! 金币。在下回合死亡。 消耗 。 墓地 。";

    private TexasNightPatches() {
    }

    /** 构造完成后写入新的金币数值与描述。 */
    @SpirePatch2(clz = TexasNight.class, method = "<ctor>", paramtypez = {})
    public static final class GoldAndText {
        @SpirePostfixPatch
        public static void Postfix(TexasNight __instance) {
            __instance.baseMagicNumber = GOLD;
            __instance.magicNumber = GOLD;
            __instance.rawDescription = DESCRIPTION;
            __instance.initializeDescription();
        }
    }

    /**
     * 原升级逻辑是 upgradeMagicNumber(5)（25 -> 30），并且会把 rawDescription
     * 重置成旧的 UPGRADE_DESCRIPTION 文本，因此升级后需要重新写入数值与描述。
     */
    @SpirePatch2(clz = TexasNight.class, method = "upgrade", paramtypez = {})
    public static final class UpgradeGold {
        @SpirePostfixPatch
        public static void Postfix(TexasNight __instance) {
            if (!__instance.upgraded) {
                return;
            }
            __instance.baseMagicNumber = GOLD_UPGRADED;
            __instance.magicNumber = GOLD_UPGRADED;
            __instance.rawDescription = DESCRIPTION;
            __instance.initializeDescription();
        }
    }
}
