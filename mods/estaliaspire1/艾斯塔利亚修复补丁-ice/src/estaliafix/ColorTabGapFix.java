package estaliafix;

import basemod.ReflectionHacks;
import basemod.patches.com.megacrit.cardcrawl.screens.mainMenu.ColorTabBar.ColorTabBarFix;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.core.CardCrawlGame;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.Hitbox;
import com.megacrit.cardcrawl.helpers.input.InputHelper;
import com.megacrit.cardcrawl.screens.mainMenu.ColorTabBar;
import com.megacrit.cardcrawl.screens.mainMenu.TabBarListener;
import java.util.List;

/**
 * 顶部“浅蓝色”标签页是本模组的标签页：左侧不再重复显示它。
 * BaseMod 绘制/更新左侧模组标签时，临时把艾丝标签从列表移除，
 * 其余标签自动上移一格、排序连续；随后把标签放回列表，
 * 在顶部颜色栏单独画出并接管点击/拖动。
 */
public class ColorTabGapFix {

    private static final Class<?> FIELDS = ColorTabBarFix.Fields.class;
    private static final Class<?> MOD_TAB = ColorTabBarFix.ModColorTab.class;

    private static Object renderTab;
    private static int renderIndex = -1;
    private static int renderModTabIndex = -1;
    private static Object updateTab;
    private static int updateIndex = -1;
    private static int updateModTabIndex = -1;

    @SpirePatch2(clz = ColorTabBar.class, method = "render",
            paramtypez = {SpriteBatch.class, float.class})
    public static class Render {
        @SpirePrefixPatch
        public static void prefix() {
            renderTab = null;
            renderIndex = -1;
            renderModTabIndex = modTabIndex();
            try {
                List<Object> tabs = modTabs();
                if (tabs == null) {
                    return;
                }
                int index = estaliaIndex(tabs);
                if (index < 0) {
                    return;
                }
                renderIndex = index;
                renderTab = tabs.remove(index);
                setModTabIndex(renderModTabIndex > index ? renderModTabIndex - 1 : renderModTabIndex);
            } catch (Throwable t) {
                log("移除左侧重复的艾丝标签失败: " + t);
                restoreRender();
            }
        }

        @SpirePostfixPatch
        public static void postfix(ColorTabBar __instance, Object[] __args) {
            try {
                SpriteBatch sb = (SpriteBatch) __args[0];
                float y = ((Float) __args[1]).floatValue();
                restoreRender();
                if (renderTab == null) {
                    return;
                }
                boolean selected = __instance.curTab == ColorTabBarFix.Enums.MOD
                        && modTabIndex() == renderIndex;
                estalia.LibraryTab.draw(sb, y, selected);
                Hitbox hb = hitbox(renderTab);
                if (hb != null) {
                    hb.render(sb);
                }
            } catch (Throwable t) {
                log("顶部浅蓝色标签绘制失败: " + t);
            } finally {
                renderTab = null;
                renderIndex = -1;
            }
        }
    }

    @SpirePatch2(clz = ColorTabBar.class, method = "update", paramtypez = {float.class})
    public static class Update {
        @SpirePrefixPatch
        public static void prefix() {
            updateTab = null;
            updateIndex = -1;
            updateModTabIndex = modTabIndex();
            try {
                List<Object> tabs = modTabs();
                if (tabs == null) {
                    return;
                }
                int index = estaliaIndex(tabs);
                if (index < 0) {
                    return;
                }
                updateIndex = index;
                updateTab = tabs.remove(index);
                setModTabIndex(updateModTabIndex > index ? updateModTabIndex - 1 : updateModTabIndex);
            } catch (Throwable t) {
                log("移除左侧重复标签热区失败: " + t);
                restoreUpdate();
            }
        }

        @SpirePostfixPatch
        public static void postfix(ColorTabBar __instance, Object[] __args) {
            try {
                float y = ((Float) __args[0]).floatValue();
                restoreUpdate();
                if (updateTab == null) {
                    return;
                }
                Hitbox hb = hitbox(updateTab);
                if (hb == null) {
                    return;
                }
                float defaultY = y - 64.0f * updateIndex * Settings.scale - 14.0f * Settings.scale;
                estalia.LibraryTab.move(hb, 157.0f * Settings.scale, defaultY, y, updateIndex);
                hb.update();
                if (hb.justHovered) {
                    CardCrawlGame.sound.playA("UI_HOVER", -0.4f);
                }
                boolean selected = __instance.curTab == ColorTabBarFix.Enums.MOD
                        && modTabIndex() == updateIndex;
                if (InputHelper.justClickedLeft && hb.hovered && !selected) {
                    InputHelper.justClickedLeft = false;
                    __instance.curTab = ColorTabBarFix.Enums.MOD;
                    setModTabIndex(updateIndex);
                    TabBarListener delegate = (TabBarListener) ReflectionHacks.getPrivate(
                            __instance, ColorTabBar.class, "delegate");
                    if (delegate != null) {
                        delegate.didChangeTab(__instance, ColorTabBarFix.Enums.MOD);
                    }
                }
            } catch (Throwable t) {
                log("顶部浅蓝色标签更新失败: " + t);
            } finally {
                updateTab = null;
                updateIndex = -1;
            }
        }
    }

    private static void restoreRender() {
        if (renderTab == null) {
            return;
        }
        List<Object> tabs = modTabs();
        if (tabs != null) {
            tabs.add(Math.min(renderIndex, tabs.size()), renderTab);
        }
        setModTabIndex(renderModTabIndex);
    }

    private static void restoreUpdate() {
        if (updateTab == null) {
            return;
        }
        List<Object> tabs = modTabs();
        if (tabs != null) {
            tabs.add(Math.min(updateIndex, tabs.size()), updateTab);
        }
        int current = modTabIndex();
        setModTabIndex(current >= updateIndex ? current + 1 : current);
    }

    private static Hitbox hitbox(Object tab) {
        return (Hitbox) ReflectionHacks.getPrivate(tab, MOD_TAB, "hb");
    }

    @SuppressWarnings("unchecked")
    private static List<Object> modTabs() {
        return (List<Object>) ReflectionHacks.getPrivateStatic(FIELDS, "modTabs");
    }

    private static int modTabIndex() {
        Object value = ReflectionHacks.getPrivateStatic(FIELDS, "modTabIndex");
        return value instanceof Integer ? ((Integer) value).intValue() : -1;
    }

    private static void setModTabIndex(int index) {
        ReflectionHacks.setPrivateStatic(FIELDS, "modTabIndex", Integer.valueOf(index));
    }

    private static int estaliaIndex(List<?> tabs) {
        AbstractCard.CardColor wanted = estalia.Enums.COLOR;
        for (int i = 0; i < tabs.size(); ++i) {
            Object color = ReflectionHacks.getPrivate(tabs.get(i), MOD_TAB, "color");
            if (color == wanted) {
                return i;
            }
        }
        return -1;
    }

    private static void log(String msg) {
        System.out.println("[EstaliaFix] " + msg);
    }
}
