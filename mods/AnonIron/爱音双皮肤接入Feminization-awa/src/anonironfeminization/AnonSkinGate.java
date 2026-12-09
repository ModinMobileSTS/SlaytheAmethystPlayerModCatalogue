package anonironfeminization;

import AnonIron.other.SkinSelectScreen;
import AnonIron.patches.ReplaceIroncladAnimationall;
import basemod.ReflectionHacks;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.screens.charSelect.CharacterOption;
import com.megacrit.cardcrawl.screens.charSelect.CharacterSelectScreen;
import com.megacrit.cardcrawl.screens.mainMenu.MainMenuScreen;
import feminization.utils.CharacterSelectionInfo;
import feminization.utils.FeminizationUtil;

import java.util.ArrayList;

/**
 * 判断当前 Feminization 选中的战士皮肤是否为爱音，并处理唐笑音效与选人图标。
 */
public class AnonSkinGate {

    public static final String LAUGH_SOUND = "tangxiao";
    public static final long LAUGH_COOLDOWN_MS = 6000L;

    private static long lastLaughAt = 0L;
    private static boolean laughActive = false;

    private AnonSkinGate() {
    }

    /** 当前 Feminization 选中的战士皮肤 id，取不到时返回 null。 */
    public static String currentSkinId() {
        try {
            int idx = FeminizationUtil.ironcladSelected;
            if (idx >= 0 && idx < FeminizationUtil.ironcladSelections.size()) {
                CharacterSelectionInfo info = FeminizationUtil.ironcladSelections.get(idx);
                if (info != null && info.id != null && info.id.length() > 0) {
                    return info.id;
                }
            }
            String fallback = FeminizationUtil.ironcladId;
            if (fallback != null && fallback.length() > 0) {
                return fallback;
            }
        } catch (Throwable t) {
            // 忽略：Feminization 未加载或状态异常时视为未选中爱音
        }
        return null;
    }

    /** 是否选中了爱音的任意一套皮肤（仅在战士角色下生效）。 */
    public static boolean isAnonSelected() {
        try {
            if (CardCrawlGame.chosenCharacter != AbstractPlayer.PlayerClass.IRONCLAD) {
                return false;
            }
            String id = currentSkinId();
            return id != null && id.startsWith("ironclad_anon");
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean inCharSelect() {
        try {
            return CardCrawlGame.mainMenuScreen != null
                    && CardCrawlGame.mainMenuScreen.screen == MainMenuScreen.CurScreen.CHAR_SELECT;
        } catch (Throwable t) {
            return false;
        }
    }

    /** 是否轮到播放唐笑：爱音皮肤下每 6 秒最多一次。 */
    public static boolean shouldPlayLaugh() {
        try {
            if (!isAnonSelected()) {
                stopLaugh();
                return false;
            }
            long now = System.currentTimeMillis();
            if (lastLaughAt != 0L && now - lastLaughAt < LAUGH_COOLDOWN_MS) {
                return false;
            }
            lastLaughAt = now;
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /** 立即停掉唐笑并清零计时。 */
    public static void stopLaugh() {
        lastLaughAt = 0L;
        try {
            CardCrawlGame.sound.stop(LAUGH_SOUND);
        } catch (Throwable t) {
            // 忽略
        }
    }

    /**
     * 每帧同步：
     * 1. 选人界面里把 AnonIron 自己的皮肤索引对齐到 Feminization 的选中项，使私服在战斗中生效；
     * 2. 离开爱音（换角色 / 换皮肤 / 退回主菜单）时立即停掉唐笑并清零计时。
     */
    public static void syncSelection() {
        try {
            if (inCharSelect() && isAnonSelected()) {
                boolean casual = AnonSkinPatchMod.SKIN_ID_CASUAL.equals(currentSkinId());
                int target = casual ? 1 : 0;
                SkinSelectScreen inst = SkinSelectScreen.Inst;
                if (inst != null && inst.index != target) {
                    inst.index = target;
                    ReplaceIroncladAnimationall.LoadImg();
                }
            }
        } catch (Throwable t) {
            // 同步失败不影响游戏
        }
        try {
            boolean active = inCharSelect() && isAnonSelected();
            if (laughActive && !active) {
                stopLaugh();
            }
            laughActive = active;
        } catch (Throwable t) {
            // 忽略
        }
    }

    /** 把战士选人按钮图标恢复成原版。 */
    public static void ensureVanillaIcon(CharacterSelectScreen screen) {
        try {
            if (ImageMaster.CHAR_SELECT_IRONCLAD == null) {
                return;
            }
            CharacterSelectScreen target = screen;
            if (target == null && CardCrawlGame.mainMenuScreen != null) {
                target = CardCrawlGame.mainMenuScreen.charSelectScreen;
            }
            if (target == null) {
                return;
            }
            ArrayList<CharacterOption> options = target.options;
            if (options == null || options.isEmpty()) {
                return;
            }
            CharacterOption first = options.get(0);
            if (first == null) {
                return;
            }
            Object current = ReflectionHacks.getPrivate(first, CharacterOption.class, "buttonImg");
            if (current != ImageMaster.CHAR_SELECT_IRONCLAD) {
                ReflectionHacks.setPrivate(first, CharacterOption.class, "buttonImg", ImageMaster.CHAR_SELECT_IRONCLAD);
            }
        } catch (Throwable t) {
            // 忽略
        }
    }
}
