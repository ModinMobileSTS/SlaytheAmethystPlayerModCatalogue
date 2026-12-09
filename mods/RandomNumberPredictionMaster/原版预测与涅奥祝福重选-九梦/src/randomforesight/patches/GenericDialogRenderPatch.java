package randomforesight.patches;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.events.GenericEventDialog;
import randomforesight.EventPreview;
import randomforesight.Reflect;

/**
 * 图形（image）事件的对话框画完后，叠加该事件选项的随机结果预测。
 *
 * <p>{@code GenericEventDialog} 的选项列表是私有字段，这里用 {@link Reflect} 取出来；
 * 排提示框与画卡面的具体规则全在 {@code EventPreview} 里，本类只转发。</p>
 */
@SpirePatch2(clz = GenericEventDialog.class, method = "render", paramtypez = {SpriteBatch.class})
public class GenericDialogRenderPatch {

    @SpirePostfixPatch
    public static void Postfix(GenericEventDialog __instance, Object[] __args) {
        try {
            if (__args.length > 0 && __args[0] instanceof SpriteBatch) {
                EventPreview.render((SpriteBatch) __args[0], Reflect.get(__instance, "optionList"));
            }
        } catch (Throwable ignored) {
        }
    }
}
