package vupshionunlock;

import VUPShionMod.VUPShionMod;
import VUPShionMod.patches.CharacterSelectScreenPatches;
import VUPShionMod.skins.AbstractSkin;
import VUPShionMod.skins.AbstractSkinCharacter;
import VUPShionMod.util.SaveHelper;
import VUPShionMod.util.ShionConfig;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.screens.stats.AchievementGrid;
import com.megacrit.cardcrawl.screens.stats.StatsScreen;
import java.util.Locale;

/**
 * 解锁 ShionMod(Anastasia Project) 中所有需要满足条件才解锁的内容：
 * 1. 全部角色皮肤/形态（Shion 9 种、王川 5 种，以及 Liyezhu、EisluRen、Kuroisu、
 *    KosakaShiori、Sleynta、KamiShion、Rita 的皮肤）；
 * 2. 模组自带的全部成就（achievement 00 ~ 27）。
 *
 * 模组的皮肤与成就状态保存在 preferences/VUPShionSaves.properties 中，并以存档位
 * (CardCrawlGame.saveSlot) 为前缀。这里在模组读取皮肤存档（SaveHelper.loadSkins）
 * 之后立刻写入解锁状态并保存，因此进入角色选择界面时立即生效并持久保存。
 */
public final class ShionContentUnlock {
    /** 模组成就键为 00 ~ 27（见 VUPShionMod 的 deletePrefs 重置逻辑）。 */
    private static final int ACHIEVEMENT_KEY_COUNT = 28;

    /** 成就已写入，但统计界面的成就格子仍是旧的锁定状态，需要重建一次。 */
    private static boolean achievementGridNeedsRefresh = false;

    private ShionContentUnlock() {
    }

    /** 模组每次读取皮肤存档（进入角色选择界面等）后，强制解锁全部皮肤并持久化。 */
    @SpirePatch2(clz = SaveHelper.class, method = "loadSkins", paramtypez = {})
    public static class UnlockOnSkinsLoaded {
        @SpirePostfixPatch
        public static void Postfix() {
            try {
                unlockAllSkins();
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (unlockAllAchievements()) {
                achievementGridNeedsRefresh = true;
            }
        }
    }

    /**
     * 单个角色的皮肤初始化（AbstractSkin.initialize）可能重新设置解锁状态，
     * 因此在角色皮肤初始化之后再补一次解锁，保证界面上所有皮肤都是可选的。
     */
    @SpirePatch2(clz = AbstractSkinCharacter.class, method = "initialize", paramtypez = {})
    public static class UnlockAfterSkinInitialize {
        @SpirePostfixPatch
        public static void Postfix() {
            try {
                unlockAllSkins();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /** 打开统计界面时确保当前存档位的模组成就已解锁，并刷新成就格子的显示。 */
    @SpirePatch2(clz = StatsScreen.class, method = "open", paramtypez = {})
    public static class UnlockAchievementsInStatsScreen {
        @SpirePrefixPatch
        public static void Prefix() {
            if (unlockAllAchievements()) {
                achievementGridNeedsRefresh = true;
            }
        }

        @SpirePostfixPatch
        public static void Postfix() {
            if (!achievementGridNeedsRefresh) {
                return;
            }
            achievementGridNeedsRefresh = false;
            try {
                // 成就条目在构造时读取解锁状态与图标，重建一次即可显示为已解锁。
                StatsScreen.achievements = new AchievementGrid();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /** 解锁全部角色皮肤/形态（含隐藏皮肤），有变化时写回存档。 */
    public static void unlockAllSkins() {
        if (CharacterSelectScreenPatches.skinManager == null) {
            return;
        }
        boolean changed = false;
        for (AbstractSkinCharacter character : CharacterSelectScreenPatches.skinManager.skinCharacters) {
            if (character == null || character.skins == null) {
                continue;
            }
            for (AbstractSkin skin : character.skins) {
                if (skin == null) {
                    continue;
                }
                if (!skin.unlock) {
                    skin.unlock();
                    changed = true;
                } else if (skin.button != null && skin.button.locked) {
                    skin.button.locked = false;
                }
            }
        }
        if (changed) {
            SaveHelper.saveSkins();
        }
    }

    /**
     * 解锁当前存档位的全部模组成就。
     *
     * @return 是否写入了新的解锁状态（用于触发统计界面刷新）
     */
    public static boolean unlockAllAchievements() {
        boolean changed = false;
        try {
            ShionConfig config = new ShionConfig(VUPShionMod.VUPShionDefaults);
            for (int i = 0; i < ACHIEVEMENT_KEY_COUNT; i++) {
                String key = CardCrawlGame.saveSlot + "Achievement" + String.format(Locale.ROOT, "%02d", i);
                if (!config.getBool(key)) {
                    config.setBool(key, true);
                    changed = true;
                }
            }
            if (changed) {
                config.save();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return changed;
    }
}