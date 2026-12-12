package intentgraphauto;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.helpers.FontHelper;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import io.chaofan.sts.intentgraph.model.Arrow;
import io.chaofan.sts.intentgraph.model.Damage;
import io.chaofan.sts.intentgraph.model.DamageProvider;
import io.chaofan.sts.intentgraph.model.Icon;
import io.chaofan.sts.intentgraph.model.MonsterIntentGraph;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Draws a self generated intent graph for monsters that Intent Graph has no data for.
 * The panel is drawn with the same models (Icon / Arrow / box textures) the parent mod uses.
 */
public final class AutoGraphRenderer {

    private static final float GRID = 80f;
    private static final float MIN_WIDTH = 2.4f;
    private static final float PANEL_HEIGHT = 2.6f;
    private static final int MAX_BRANCHES = 3;

    private static final Damage ZERO_DAMAGE = zeroDamage();

    private AutoGraphRenderer() {
    }

    public static void render(AbstractMonster monster, SpriteBatch sb) {
        Observations.State current = Observations.currentState(monster);
        if (current == null) {
            return;
        }
        List<Observations.State> history = new ArrayList<>(Observations.recentStates(monster));
        if (history.isEmpty() || !history.get(history.size() - 1).key.equals(current.key)) {
            history.add(current);
        }
        while (history.size() > 4) {
            history.remove(0);
        }
        List<Observations.Branch> branches = Observations.nextBranches(monster);
        int branchCount = Math.min(branches.size(), MAX_BRANCHES);

        float scale = Settings.scale;
        String title = monster.name + (isChinese() ? "（自动推导）" : " (auto)");
        String footer = footerText(branches, branchCount);

        int currentColumn = history.size() - 1;
        int columns = Math.max(currentColumn + 1, currentColumn + Math.max(branchCount, 1));
        float width = Math.max(MIN_WIDTH, columns * 1.1f + 0.5f);
        float textWidth = Math.max(FontHelper.getWidth(FontHelper.tipHeaderFont, title, 1.0f),
                FontHelper.getWidth(FontHelper.cardDescFont_L, footer, 0.8f));
        float neededWidth = (textWidth + 44f * scale) / (GRID * scale);
        if (width < neededWidth) {
            width = neededWidth;
        }
        float maxWidth = ((float) Settings.WIDTH - 64f * scale) / (GRID * scale);
        if (maxWidth > MIN_WIDTH && width > maxWidth) {
            width = maxWidth;
        }
        float panelWidth = width * GRID * scale;
        float boxWidth = panelWidth + 64f * scale;
        float top = (float) Settings.HEIGHT - 80f * scale;
        float left = monster.hb.cX - 32f * scale - panelWidth / 2f;
        if (left + boxWidth > (float) Settings.WIDTH) {
            left = (float) Settings.WIDTH - boxWidth;
        }
        if (left < 0f) {
            left = 0f;
        }

        MonsterIntentGraph.renderBox(Settings.TOP_PANEL_SHADOW_COLOR, left + 9f * scale, top - 14f * scale,
                panelWidth, (PANEL_HEIGHT * GRID + 32f) * scale, sb);
        MonsterIntentGraph.renderBox(Color.WHITE, left, top,
                panelWidth, (PANEL_HEIGHT * GRID + 32f) * scale, sb);

        FontHelper.renderFontLeftTopAligned(sb, FontHelper.tipHeaderFont, title,
                left + 20f * scale, top - 20f * scale, Color.WHITE);

        float originX = left + 32f * scale;
        float originY = top - 64f * scale;

        Provider provider = new Provider();
        List<Icon> icons = new ArrayList<>();
        List<Arrow> arrows = new ArrayList<>();

        for (int i = 0; i < history.size(); i++) {
            addIcon(icons, provider, history.get(i), i, 0f, 0);
            if (i > 0) {
                arrows.add(horizontalArrow(i - 1, i));
            }
        }

        if (branchCount == 0) {
            addUnknownIcon(icons, currentColumn, 1f);
        } else {
            for (int i = 0; i < branchCount; i++) {
                Observations.Branch branch = branches.get(i);
                addIcon(icons, provider, branch.state, currentColumn + i, 1f, branch.percent);
            }
        }
        arrows.add(verticalArrow(currentColumn, 0f, 1f));

        for (Arrow arrow : arrows) {
            arrow.render(originX, originY, sb);
        }
        sb.setColor(Color.WHITE);
        for (Icon icon : icons) {
            icon.render(provider, originX, originY, sb);
        }
        sb.setColor(Color.WHITE);

        renderFooter(sb, originX, originY - 2.05f * GRID * scale, footer);
    }

    private static String footerText(List<Observations.Branch> branches, int branchCount) {
        if (branchCount == 0) {
            return isChinese() ? "下一步：暂无记录，继续观察" : "Next: not observed yet";
        }
        int total = 0;
        for (int i = 0; i < branchCount; i++) {
            total += branches.get(i).count;
        }
        return isChinese()
                ? "下一步：实测概率（样本 " + total + " 次）"
                : "Next: observed odds (n=" + total + ")";
    }

    private static void renderFooter(SpriteBatch sb, float x, float y, String text) {
        BitmapFont font = FontHelper.cardDescFont_L;
        font.getData().setScale(0.8f);
        FontHelper.renderFontLeftTopAligned(sb, font, text, x, y, Settings.CREAM_COLOR);
        font.getData().setScale(1.0f);
    }

    private static void addIcon(List<Icon> icons, Provider provider, Observations.State state,
                                float x, float y, int percent) {
        AbstractMonster.Intent type = mapIntent(state.intent);
        Icon icon = new Icon();
        icon.type = type;
        icon.x = x;
        icon.y = y;
        icon.percentage = percent;
        if (isAttack(type)) {
            int damage = state.damage < 0 ? 0 : state.damage;
            Damage value = new Damage();
            value.min = damage;
            value.max = damage;
            provider.damages.add(value);
            icon.damageIndex = provider.damages.size() - 1;
            icon.attackCount = state.multi > 1 ? state.multi : 1;
        }
        icons.add(icon);
    }

    private static void addUnknownIcon(List<Icon> icons, float x, float y) {
        Icon icon = new Icon();
        icon.type = AbstractMonster.Intent.UNKNOWN;
        icon.x = x;
        icon.y = y;
        icons.add(icon);
    }

    private static Arrow horizontalArrow(float fromColumn, float toColumn) {
        Arrow arrow = new Arrow();
        arrow.path = new float[]{0f, fromColumn, 0.5f, toColumn};
        return arrow;
    }

    private static Arrow verticalArrow(float column, float fromRow, float toRow) {
        Arrow arrow = new Arrow();
        arrow.path = new float[]{1f, column, fromRow, toRow};
        return arrow;
    }

    private static boolean isAttack(AbstractMonster.Intent type) {
        return type == AbstractMonster.Intent.ATTACK
                || type == AbstractMonster.Intent.ATTACK_BUFF
                || type == AbstractMonster.Intent.ATTACK_DEBUFF
                || type == AbstractMonster.Intent.ATTACK_DEFEND;
    }

    /**
     * Maps an intent (including intents added by other mods through @SpireEnum) onto a vanilla
     * intent the parent mod can draw, so custom intents never reach its enum switch.
     */
    static AbstractMonster.Intent mapIntent(AbstractMonster.Intent intent) {
        if (intent == null) {
            return AbstractMonster.Intent.UNKNOWN;
        }
        AbstractMonster.Intent vanilla = byVanillaName(intent.name());
        if (vanilla != null) {
            return vanilla;
        }
        String name = intent.name().toUpperCase(Locale.ENGLISH);
        boolean attack = containsAny(name, "ATTACK", "DAMAGE", "STRIKE", "HIT");
        boolean defend = containsAny(name, "DEFEND", "BLOCK", "GUARD", "SHIELD");
        boolean debuff = containsAny(name, "DEBUFF", "CURSE", "WEAKEN", "POISON");
        boolean buff = containsAny(name, "BUFF", "POWER", "HEAL", "RITUAL");
        if (attack) {
            if (buff) {
                return AbstractMonster.Intent.ATTACK_BUFF;
            }
            if (debuff) {
                return AbstractMonster.Intent.ATTACK_DEBUFF;
            }
            if (defend) {
                return AbstractMonster.Intent.ATTACK_DEFEND;
            }
            return AbstractMonster.Intent.ATTACK;
        }
        if (defend) {
            if (debuff) {
                return AbstractMonster.Intent.DEFEND_DEBUFF;
            }
            if (buff) {
                return AbstractMonster.Intent.DEFEND_BUFF;
            }
            return AbstractMonster.Intent.DEFEND;
        }
        if (debuff) {
            return name.contains("STRONG") ? AbstractMonster.Intent.STRONG_DEBUFF : AbstractMonster.Intent.DEBUFF;
        }
        if (buff) {
            return AbstractMonster.Intent.BUFF;
        }
        if (containsAny(name, "MAGIC", "SPELL", "CAST")) {
            return AbstractMonster.Intent.MAGIC;
        }
        if (name.contains("STUN")) {
            return AbstractMonster.Intent.STUN;
        }
        if (name.contains("SLEEP")) {
            return AbstractMonster.Intent.SLEEP;
        }
        if (containsAny(name, "ESCAPE", "FLEE")) {
            return AbstractMonster.Intent.ESCAPE;
        }
        return AbstractMonster.Intent.UNKNOWN;
    }

    private static AbstractMonster.Intent byVanillaName(String name) {
        if (name == null) {
            return null;
        }
        switch (name) {
            case "ATTACK":
                return AbstractMonster.Intent.ATTACK;
            case "ATTACK_BUFF":
                return AbstractMonster.Intent.ATTACK_BUFF;
            case "ATTACK_DEBUFF":
                return AbstractMonster.Intent.ATTACK_DEBUFF;
            case "ATTACK_DEFEND":
                return AbstractMonster.Intent.ATTACK_DEFEND;
            case "BUFF":
                return AbstractMonster.Intent.BUFF;
            case "DEBUFF":
                return AbstractMonster.Intent.DEBUFF;
            case "STRONG_DEBUFF":
                return AbstractMonster.Intent.STRONG_DEBUFF;
            case "DEFEND":
                return AbstractMonster.Intent.DEFEND;
            case "DEFEND_DEBUFF":
                return AbstractMonster.Intent.DEFEND_DEBUFF;
            case "DEFEND_BUFF":
                return AbstractMonster.Intent.DEFEND_BUFF;
            case "ESCAPE":
                return AbstractMonster.Intent.ESCAPE;
            case "MAGIC":
                return AbstractMonster.Intent.MAGIC;
            case "SLEEP":
                return AbstractMonster.Intent.SLEEP;
            case "STUN":
                return AbstractMonster.Intent.STUN;
            case "UNKNOWN":
                return AbstractMonster.Intent.UNKNOWN;
            case "NONE":
            case "DEBUG":
                return AbstractMonster.Intent.UNKNOWN;
            default:
                return null;
        }
    }

    private static boolean containsAny(String text, String... keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isChinese() {
        return Settings.language != null && "ZHS".equals(Settings.language.toString());
    }

    private static Damage zeroDamage() {
        Damage damage = new Damage();
        damage.min = 0;
        damage.max = 0;
        return damage;
    }

    private static final class Provider implements DamageProvider {
        final List<Damage> damages = new ArrayList<>();

        @Override
        public Damage getDamage(int index) {
            if (index >= 0 && index < damages.size()) {
                return damages.get(index);
            }
            return ZERO_DAMAGE;
        }
    }
}
