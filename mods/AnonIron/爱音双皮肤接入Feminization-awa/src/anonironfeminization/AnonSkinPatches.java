package anonironfeminization;

import AnonIron.patches.ReplaceIroncladAnimationall;
import AnonIron.patches.SkinSelectPatch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireReturn;
import com.megacrit.cardcrawl.characters.AbstractPlayer;
import com.megacrit.cardcrawl.characters.Ironclad;
import com.megacrit.cardcrawl.screens.charSelect.CharacterSelectScreen;
import com.megacrit.cardcrawl.screens.mainMenu.MainMenuScreen;

/**
 * 仅在 Feminization 选中爱音皮肤时启用 AnonIron 的渲染/音效，并隐藏 AnonIron 自带换装按钮。
 */
public class AnonSkinPatches {

    /** 战斗内玩家渲染：非爱音时跳过 AnonIron 的 spine 渲染。 */
    @SpirePatch2(clz = ReplaceIroncladAnimationall.LoadImgPatch.class, method = "Prefix",
            paramtypez = {AbstractPlayer.class, SpriteBatch.class})
    public static class PlayerRenderGate {
        @SpirePrefixPatch
        public static SpireReturn prefix() {
            if (AnonSkinGate.isAnonSelected()) {
                return SpireReturn.Continue();
            }
            return SpireReturn.Return(SpireReturn.Continue());
        }
    }

    /** 肩部图片同理：非爱音时交回原版逻辑。 */
    @SpirePatch2(clz = ReplaceIroncladAnimationall.ShoulderImg.class, method = "Prefix",
            paramtypez = {AbstractPlayer.class, SpriteBatch.class})
    public static class ShoulderRenderGate {
        @SpirePrefixPatch
        public static SpireReturn prefix() {
            if (AnonSkinGate.isAnonSelected()) {
                return SpireReturn.Continue();
            }
            return SpireReturn.Return(SpireReturn.Continue());
        }
    }

    /** 唐笑：仅爱音皮肤播放，且 6 秒内不重复。 */
    @SpirePatch2(clz = ReplaceIroncladAnimationall.OnselectMusic.class, method = "Music",
            paramtypez = {Ironclad.class})
    public static class SelectLaughGate {
        @SpirePrefixPatch
        public static SpireReturn prefix() {
            if (!AnonSkinGate.shouldPlayLaugh()) {
                return SpireReturn.Return(SpireReturn.Continue());
            }
            return SpireReturn.Continue();
        }
    }

    /** 隐藏 AnonIron 自带换装按钮的更新。 */
    @SpirePatch2(clz = SkinSelectPatch.UpdateButtonPatch.class, method = "Prefix",
            paramtypez = {CharacterSelectScreen.class})
    public static class SkinButtonUpdateGate {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix() {
            return SpireReturn.Return();
        }
    }

    /** 隐藏 AnonIron 自带换装按钮的绘制。 */
    @SpirePatch2(clz = SkinSelectPatch.RenderButtonPatch.class, method = "Postfix",
            paramtypez = {CharacterSelectScreen.class, SpriteBatch.class})
    public static class SkinButtonRenderGate {
        @SpirePrefixPatch
        public static SpireReturn<Void> prefix() {
            return SpireReturn.Return();
        }
    }

    /** 恢复原版战士选人图标。 */
    @SpirePatch2(clz = CharacterSelectScreen.class, method = "initialize", paramtypez = {})
    public static class RestoreIroncladIcon {
        @SpirePostfixPatch
        public static void postfix(CharacterSelectScreen __instance) {
            AnonSkinGate.ensureVanillaIcon(__instance);
        }
    }

    /** 每帧兜底：保持原版图标，并同步皮肤索引 / 停掉唐笑。 */
    @SpirePatch2(clz = CharacterSelectScreen.class, method = "update", paramtypez = {})
    public static class CharSelectSync {
        @SpirePostfixPatch
        public static void postfix(CharacterSelectScreen __instance) {
            AnonSkinGate.syncSelection();
            AnonSkinGate.ensureVanillaIcon(__instance);
        }
    }

    /** 退回主菜单 / 换角色时停止唐笑。 */
    @SpirePatch2(clz = MainMenuScreen.class, method = "update", paramtypez = {})
    public static class MainMenuSync {
        @SpirePostfixPatch
        public static void postfix() {
            AnonSkinGate.syncSelection();
        }
    }
}
