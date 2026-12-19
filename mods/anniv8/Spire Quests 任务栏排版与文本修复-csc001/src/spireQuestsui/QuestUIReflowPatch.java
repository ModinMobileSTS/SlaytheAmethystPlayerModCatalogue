package spireQuestsui;

import basemod.BaseMod;
import basemod.ReflectionHacks;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.evacipated.cardcrawl.modthespire.lib.SpireInstrumentPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.evacipated.cardcrawl.modthespire.lib.SpirePrefixPatch;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.helpers.ImageMaster;
import com.megacrit.cardcrawl.localization.CardStrings;
import com.megacrit.cardcrawl.localization.RelicStrings;
import com.megacrit.cardcrawl.localization.UIStrings;
import java.util.List;
import javassist.CannotCompileException;
import javassist.expr.ExprEditor;
import javassist.expr.FieldAccess;
import spireQuests.Anniv8Mod;
import spireQuests.quests.AbstractQuest;
import spireQuests.quests.QuestManager;
import spireQuests.quests.QuestReward;
import spireQuests.ui.QuestUI;

public class QuestUIReflowPatch {
    private static final float TRACKER_FONT_SCALE = 0.86f;
    private static final float SMALL_BASE = 38.0f;
    private static final float QUEST_GAP_BASE = 12.0f;

    public static float smallSpacing() {
        return SMALL_BASE * Math.min(Settings.yScale, 1.0f);
    }

    public static float questSpacing() {
        return QUEST_GAP_BASE * Math.min(Settings.yScale, 1.0f);
    }

    private static float questAlpha() {
        Object value = ReflectionHacks.getPrivateStatic(QuestUI.class, "questAlpha");
        return value == null ? 0.0f : ((Float)value).floatValue();
    }

    @SpirePatch(clz = QuestUI.class, method = "update", paramtypez = { float.class, float.class })
    public static class UpdateSpacing {
        @SpireInstrumentPatch
        public static ExprEditor instrument() {
            return new ExprEditor() {
                @Override
                public void edit(FieldAccess f) throws CannotCompileException {
                    if (!QuestUI.class.getName().equals(f.getClassName())) {
                        return;
                    }
                    if ("SMALL_SPACING".equals(f.getFieldName())) {
                        f.replace("{ $_ = spireQuestsui.QuestUIReflowPatch.smallSpacing(); }");
                    } else if ("SPACING_BETWEEN_QUESTS".equals(f.getFieldName())) {
                        f.replace("{ $_ = spireQuestsui.QuestUIReflowPatch.questSpacing(); }");
                    }
                }
            };
        }
    }

    @SpirePatch(clz = QuestUI.class, method = "render", paramtypez = { SpriteBatch.class, float.class, float.class })
    public static class RenderSpacing {
        @SpireInstrumentPatch
        public static ExprEditor instrument() {
            return new ExprEditor() {
                @Override
                public void edit(FieldAccess f) throws CannotCompileException {
                    if (!QuestUI.class.getName().equals(f.getClassName())) {
                        return;
                    }
                    if ("SMALL_SPACING".equals(f.getFieldName())) {
                        f.replace("{ $_ = spireQuestsui.QuestUIReflowPatch.smallSpacing(); }");
                    } else if ("SPACING_BETWEEN_QUESTS".equals(f.getFieldName())) {
                        f.replace("{ $_ = spireQuestsui.QuestUIReflowPatch.questSpacing(); }");
                    }
                }
            };
        }
    }

    @SpirePatch2(clz = QuestUI.class, method = "render", paramtypez = { SpriteBatch.class, float.class, float.class })
    public static class RenderBackground {
        @SpirePrefixPatch
        public static void prefix(SpriteBatch sb, float xPos, float yPos) {
            FontHelper.tipBodyFont.getData().setScale(TRACKER_FONT_SCALE);

            float alpha = QuestUIReflowPatch.questAlpha();
            List<AbstractQuest> quests = QuestManager.quests();
            if (alpha <= 0.01f || quests == null || quests.isEmpty()) {
                return;
            }

            float small = QuestUIReflowPatch.smallSpacing();
            float questGap = QuestUIReflowPatch.questSpacing();
            String[] text = ReflectionHacks.getPrivateStatic(QuestUI.class, "TEXT");
            float width = 0.0f;
            if (text != null && text.length > 0 && text[0] != null) {
                width = FontHelper.getWidth(FontHelper.cardTitleFont, text[0], 1.1f) + 40.0f;
            }
            float totalHeight = 0.0f;
            for (AbstractQuest quest : quests) {
                totalHeight += 34.0f + questGap;
                float rewardOffset = !quest.fail() ? (float)(34 * quest.getQuestRewardsForActiveQuestList().size() + 8) : 0.0f;
                width = Math.max(width, FontHelper.getWidth(FontHelper.cardTitleFont, quest.name, 0.9f) + rewardOffset);
                if (quest.trackers == null) {
                    continue;
                }
                for (AbstractQuest.Tracker tracker : quest.trackers) {
                    if (tracker.hidden()) {
                        continue;
                    }
                    totalHeight += small;
                    String trackerText = tracker.toString();
                    if (trackerText != null) {
                        width = Math.max(width, FontHelper.getWidth(FontHelper.tipBodyFont, trackerText, TRACKER_FONT_SCALE));
                    }
                }
            }

            float top = yPos + 6.0f * Settings.scale;
            float bottom = yPos - totalHeight - 6.0f * Settings.scale;
            sb.setColor(0.0f, 0.0f, 0.0f, 0.48f * alpha);
            sb.draw(ImageMaster.WHITE_SQUARE_IMG, xPos - width - 10.0f, bottom, width + 16.0f, top - bottom);
            sb.setColor(Color.WHITE);
        }

        @SpirePostfixPatch
        public static void postfix() {
            FontHelper.tipBodyFont.getData().setScale(1.0f);
        }
    }

    @SpirePatch2(clz = Anniv8Mod.class, method = "receiveEditStrings", paramtypez = {})
    public static class LoadChineseOverrides {
        @SpirePostfixPatch
        public static void postfix() {
            if (Settings.language != Settings.GameLanguage.ZHS) {
                return;
            }
            BaseMod.loadCustomStringsFile(UIStrings.class, "anniv8patchResources/localization/zhs/UIstrings.json");
            BaseMod.loadCustomStringsFile(RelicStrings.class, "anniv8patchResources/localization/zhs/indi_keurodz/Relicstrings.json");
            BaseMod.loadCustomStringsFile(UIStrings.class, "anniv8patchResources/localization/zhs/indi_keurodz/UIstrings.json");
            BaseMod.loadCustomStringsFile(CardStrings.class, "anniv8patchResources/localization/zhs/modargo/Cardstrings.json");
        }
    }
}
