package loadoutbutton;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireInstrumentPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import javassist.CannotCompileException;
import javassist.expr.ExprEditor;
import javassist.expr.MethodCall;
import loadout.relics.AllInOneBag;

/**
 * 只替换 AllInOneBag.renderInTopPanel 里两处贴图绘制（原版左侧竖标签 + 箭头），
 * 其余逻辑（物品栏图标渲染、提示、xggg 图标）保持原样。
 */
@SpirePatch2(clz = AllInOneBag.class, method = "renderInTopPanel", paramtypez = { SpriteBatch.class })
public class AllInOneBagRenderPatch {

    @SpireInstrumentPatch
    public static ExprEditor instrument() {
        return new ExprEditor() {
            private int drawIndex = 0;

            @Override
            public void edit(MethodCall m) throws CannotCompileException {
                if (!"com.badlogic.gdx.graphics.g2d.SpriteBatch".equals(m.getClassName())) {
                    return;
                }
                if (!"draw".equals(m.getMethodName())) {
                    return;
                }
                String sig = m.getSignature();
                if (sig == null || !sig.startsWith("(Lcom/badlogic/gdx/graphics/Texture;")) {
                    return;
                }
                if (this.drawIndex == 0) {
                    m.replace("{ loadoutbutton.TopRightButton.drawButton($0, loadout.relics.AllInOneBag.INSTANCE); }");
                } else if (this.drawIndex == 1) {
                    m.replace("{ loadoutbutton.TopRightButton.drawArrow($0, loadout.relics.AllInOneBag.INSTANCE); }");
                }
                this.drawIndex++;
            }
        };
    }
}
