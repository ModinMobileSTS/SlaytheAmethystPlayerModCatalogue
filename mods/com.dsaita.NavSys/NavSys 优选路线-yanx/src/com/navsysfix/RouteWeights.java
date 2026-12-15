package com.navsysfix;

import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.map.MapRoomNode;
import com.megacrit.cardcrawl.rooms.AbstractRoom;
import com.megacrit.cardcrawl.rooms.EventRoom;
import com.megacrit.cardcrawl.rooms.MonsterRoom;
import com.megacrit.cardcrawl.rooms.MonsterRoomBoss;
import com.megacrit.cardcrawl.rooms.MonsterRoomElite;
import com.megacrit.cardcrawl.rooms.RestRoom;
import com.megacrit.cardcrawl.rooms.ShopRoom;
import com.megacrit.cardcrawl.rooms.TreasureRoom;
import com.megacrit.cardcrawl.rooms.TreasureRoomBoss;

import java.util.List;

/**
 * Node value model: base weight x state factors x preference, exactly as the
 * three-layer design asks for.
 *
 * Layer 1 - base weight: the value of the node in a neutral state (configurable
 *            per node kind, so "elite hunter" and "question gambler" both work).
 * Layer 2 - state factors: HP, gold, deck strength, act, relic synergies. These
 *            are what keep the suggestion from killing the player.
 * Layer 3 - preference: per-kind multipliers plus the risk slider.
 *
 * Nothing here is keyed on a fixed list of vanilla room classes. A node's kind is
 * resolved through the room instance, then through the symbol the room draws on
 * the map ("E", "R", "$", "?", "M", "T", "B"), then through the class name. A mod
 * room therefore inherits the right rules as soon as it reports a normal map
 * symbol - no per-mod code.
 */
public final class RouteWeights {

    public enum Kind {
        ELITE,
        REST,
        SHOP,
        QUESTION,
        MONSTER,
        CHEST,
        BOSS,
        OTHER
    }

    private RouteWeights() {
    }

    /** Kind of a map node; never null. */
    public static Kind kindOf(MapRoomNode node) {
        if (node == null) {
            return Kind.OTHER;
        }
        AbstractRoom room = node.getRoom();
        if (room == null) {
            return Kind.OTHER;
        }
        Kind byClass = byClass(room);
        if (byClass != Kind.OTHER) {
            return byClass;
        }
        Kind bySymbol = bySymbol(room);
        if (bySymbol != Kind.OTHER) {
            return bySymbol;
        }
        return byName(room.getClass().getSimpleName());
    }

    /** Vanilla rooms are recognised by type first: it cannot be spoofed. */
    private static Kind byClass(AbstractRoom room) {
        if (room instanceof MonsterRoomElite) {
            return Kind.ELITE;
        }
        if (room instanceof RestRoom) {
            return Kind.REST;
        }
        if (room instanceof ShopRoom) {
            return Kind.SHOP;
        }
        if (room instanceof EventRoom) {
            return Kind.QUESTION;
        }
        if (room instanceof MonsterRoomBoss || room instanceof TreasureRoomBoss) {
            return Kind.BOSS;
        }
        if (room instanceof MonsterRoom) {
            return Kind.MONSTER;
        }
        if (room instanceof TreasureRoom) {
            return Kind.CHEST;
        }
        return Kind.OTHER;
    }

    /** Mod rooms: the symbol they draw is the most reliable self-description. */
    private static Kind bySymbol(AbstractRoom room) {
        String symbol;
        try {
            symbol = room.getMapSymbol();
        } catch (Throwable t) {
            return Kind.OTHER;
        }
        if (symbol == null) {
            return Kind.OTHER;
        }
        String trimmed = symbol.trim();
        if (trimmed.isEmpty()) {
            return Kind.OTHER;
        }
        switch (trimmed.charAt(0)) {
            case 'E':
                return Kind.ELITE;
            case 'R':
                return Kind.REST;
            case '$':
                return Kind.SHOP;
            case '?':
                return Kind.QUESTION;
            case 'M':
                return Kind.MONSTER;
            case 'T':
                return Kind.CHEST;
            case 'B':
                return Kind.BOSS;
            default:
                return Kind.OTHER;
        }
    }

    /** Last resort for mod rooms with a custom symbol: the class name. */
    private static Kind byName(String simpleName) {
        if (simpleName == null) {
            return Kind.OTHER;
        }
        String name = simpleName.toLowerCase();
        if (name.contains("elite")) {
            return Kind.ELITE;
        }
        if (name.contains("boss")) {
            return Kind.BOSS;
        }
        if (name.contains("rest") || name.contains("campfire")) {
            return Kind.REST;
        }
        if (name.contains("shop") || name.contains("merchant")) {
            return Kind.SHOP;
        }
        if (name.contains("treasure") || name.contains("chest")) {
            return Kind.CHEST;
        }
        if (name.contains("event") || name.contains("unknown") || name.contains("mystery")) {
            return Kind.QUESTION;
        }
        if (name.contains("monster") || name.contains("enemy") || name.contains("combat")) {
            return Kind.MONSTER;
        }
        return Kind.OTHER;
    }

    /** Base weight of a kind, straight from the config page. */
    public static float base(Kind kind) {
        switch (kind) {
            case ELITE:
                return NavSysConfigPanel.baseElite;
            case REST:
                return NavSysConfigPanel.baseRest;
            case SHOP:
                return NavSysConfigPanel.baseShop;
            case QUESTION:
                return NavSysConfigPanel.baseQuestion;
            case MONSTER:
                return NavSysConfigPanel.baseMonster;
            case CHEST:
                return NavSysConfigPanel.baseChest;
            case BOSS:
                return 100.0f;
            default:
                return 60.0f;
        }
    }

    /**
     * Base weight with every state factor and the player's preference applied.
     *
     * riskPercent is 0 (very careful) to 100 (very greedy). It modulates how
     * strongly risk is rewarded, but the hard floor below is never lifted: at
     * 25% HP or less an elite is worth nothing at all.
     */
    public static float weight(MapRoomNode node, int riskPercent) {
        Kind kind = kindOf(node);
        float weight = base(kind);
        float risk = Math.max(0, Math.min(100, riskPercent)) / 100.0f;
        float hp = hpRatio();
        float lowHp = NavSysConfigPanel.hpLowPercent / 100.0f;
        float highHp = NavSysConfigPanel.hpHighPercent / 100.0f;

        switch (kind) {
            case ELITE:
                if (hp <= 0.25f) {
                    // Hard safety constraint: no slider can make this worthwhile.
                    return 0.0f;
                }
                if (hp <= lowHp) {
                    weight *= 0.15f + 0.15f * risk;
                } else if (hp <= 0.5f) {
                    weight *= 0.5f + 0.2f * risk;
                } else if (hp >= highHp) {
                    weight *= 1.0f + 0.2f * risk;
                }
                weight *= deckEliteFactor(risk);
                weight *= actFactor(kind);
                weight *= eliteRewardFactor(node);
                break;
            case QUESTION:
                // Events can heal or save you when low, and are worth gambling on
                // when healthy. In between they are neutral.
                if (hp <= lowHp) {
                    weight *= 1.15f;
                } else if (hp >= highHp) {
                    weight *= 1.05f;
                }
                weight *= actFactor(kind);
                weight *= questionDeckFactor();
                weight *= relicBoost(hasRelicAny("SsserpentHead", "Ssserpent Head"), 1.25f);
                break;
            case REST:
                if (hp <= lowHp) {
                    weight *= 1.3f + 0.2f * risk;
                }
                weight *= restFactor(hp);
                break;
            case SHOP:
                weight *= goldFactor();
                weight *= actFactor(kind);
                weight *= relicBoost(hasRelicAny("Membership Card", "MembershipCard"), 1.30f);
                weight *= relicBoost(hasRelicAny("Smiling Mask", "SmilingMask"), 1.10f);
                weight *= relicBoost(hasRelicAny("The Courier", "Courier"), 1.15f);
                break;
            case MONSTER:
                weight *= deckMonsterFactor(risk);
                weight *= relicBoost(hasRelicAny("Meat on the Bone", "MeatOnTheBone"), 1.10f);
                break;
            default:
                break;
        }
        return weight * riskFactor(kind, risk) * preference(kind);
    }

    /**
     * How much the risk slider itself values a node kind.
     *
     * The state factors alone only separate the two painted routes by a few
     * percent at full HP, which produced two identical lines. This term makes the
     * slider mean something on its own: at risk 0.2 an elite is worth 0.85x,
     * at risk 0.8 it is worth 1.15x.
     */
    private static float riskFactor(Kind kind, float risk) {
        switch (kind) {
            case ELITE:
                return 0.75f + 0.5f * risk;
            case QUESTION:
                return 0.9f + 0.2f * risk;
            case MONSTER:
                return 1.1f - 0.2f * risk;
            default:
                return 1.0f;
        }
    }

    /** Player preference multiplier for a kind (0.5 - 2.0 via the slider). */
    public static float preference(Kind kind) {
        switch (kind) {
            case ELITE:
                return NavSysConfigPanel.prefElite / 100.0f;
            case QUESTION:
                return NavSysConfigPanel.prefQuestion / 100.0f;
            case SHOP:
                return NavSysConfigPanel.prefShop / 100.0f;
            case REST:
                return NavSysConfigPanel.prefRest / 100.0f;
            case MONSTER:
                return NavSysConfigPanel.prefMonster / 100.0f;
            default:
                return 1.0f;
        }
    }

    /**
     * Shop value follows the purse: a shop you reach with 250+ gold is worth far
     * more than one you reach broke.
     */
    public static float goldFactor() {
        float target = Math.max(1.0f, NavSysConfigPanel.shopGoldTarget);
        float gold = gold();
        if (gold >= target) {
            return 1.4f;
        }
        if (gold < 100.0f) {
            return 0.6f;
        }
        return 0.6f + 0.8f * (gold - 100.0f) / Math.max(1.0f, target - 100.0f);
    }

    /** A weak deck makes elites a coin flip and plain fights the better bet. */
    private static float deckEliteFactor(float risk) {
        float strength = NavSysConfigPanel.deckStrength / 100.0f;
        if (strength <= 0.35f) {
            return 0.3f + 0.2f * risk;
        }
        if (strength >= 0.65f) {
            return 1.2f + 0.3f * risk;
        }
        return 1.0f;
    }

    private static float deckMonsterFactor(float risk) {
        float strength = NavSysConfigPanel.deckStrength / 100.0f;
        if (strength <= 0.35f) {
            return 1.2f + 0.1f * risk;
        }
        return 1.0f;
    }

    /** Act 1 rewards greed, act 2 punishes elites, act 3 punishes variance. */
    private static float actFactor(Kind kind) {
        int act = act();
        if (act <= 1) {
            if (kind == Kind.ELITE) {
                return 1.15f;
            }
            if (kind == Kind.QUESTION) {
                return 1.05f;
            }
            return 1.0f;
        }
        if (act == 2) {
            if (kind == Kind.ELITE) {
                return 0.85f;
            }
            if (kind == Kind.SHOP) {
                return 1.15f;
            }
            return 1.0f;
        }
        return kind == Kind.QUESTION ? 0.85f : 1.0f;
    }

    /**
     * Question marks are where removals, relics and rare cards come from, so their
     * value follows what the deck still lacks: a fat or cursed deck wants the
     * removals, a thin relic bar wants the relics, and a finished deck has less to
     * gain from the variance.
     */
    private static float questionDeckFactor() {
        float factor = 1.0f;
        if (deckNeedsRemoval()) {
            factor *= 1.15f;
        }
        if (deckNeedsRelic()) {
            factor *= 1.10f;
        }
        if (NavSysConfigPanel.deckStrength >= 65) {
            factor *= 0.90f;
        }
        return factor;
    }

    /** A big deck (or one carrying curses) still wants the removals events offer. */
    private static boolean deckNeedsRemoval() {
        return deckSize() >= 20 || curseCount() > 0;
    }

    /** Few relics means an event relic is still a real upgrade. */
    private static boolean deckNeedsRelic() {
        return relicCount() < 7;
    }

    /**
     * A question mark is worth more when a shop is coming up within three floors:
     * the events that pay gold (the serpent, the golden idol) can be spent there.
     */
    public static float weightInPath(List<MapRoomNode> path, int index, int riskPercent) {
        MapRoomNode node = path == null ? null : path.get(index);
        float weight = weight(node, riskPercent);
        if (kindOf(node) == Kind.QUESTION && shopWithinNext(path, index, 3)) {
            weight *= 1.10f;
        }
        return weight;
    }

    private static boolean shopWithinNext(List<MapRoomNode> path, int index, int window) {
        int limit = Math.min(path.size(), index + 1 + window);
        for (int i = index + 1; i < limit; i++) {
            if (kindOf(path.get(i)) == Kind.SHOP) {
                return true;
            }
        }
        return false;
    }

    private static int deckSize() {
        try {
            if (AbstractDungeon.player == null || AbstractDungeon.player.masterDeck == null) {
                return 0;
            }
            return AbstractDungeon.player.masterDeck.size();
        } catch (Throwable t) {
            return 0;
        }
    }

    private static int curseCount() {
        try {
            if (AbstractDungeon.player == null || AbstractDungeon.player.masterDeck == null) {
                return 0;
            }
            int curses = 0;
            for (AbstractCard card : AbstractDungeon.player.masterDeck.group) {
                if (card != null && card.type == AbstractCard.CardType.CURSE) {
                    ++curses;
                }
            }
            return curses;
        } catch (Throwable t) {
            return 0;
        }
    }

    private static int relicCount() {
        try {
            return AbstractDungeon.player == null ? 0 : AbstractDungeon.player.relics.size();
        } catch (Throwable t) {
            return 0;
        }
    }

    public static float hpRatio() {
        try {
            if (AbstractDungeon.player == null || AbstractDungeon.player.maxHealth <= 0) {
                return 1.0f;
            }
            float ratio = AbstractDungeon.player.currentHealth / (float) AbstractDungeon.player.maxHealth;
            return Math.max(0.0f, Math.min(1.0f, ratio));
        } catch (Throwable t) {
            return 1.0f;
        }
    }

    public static int gold() {
        try {
            return AbstractDungeon.player == null ? 0 : AbstractDungeon.player.gold;
        } catch (Throwable t) {
            return 0;
        }
    }

    private static int act() {
        try {
            return AbstractDungeon.actNum;
        } catch (Throwable t) {
            return 1;
        }
    }

    public static boolean hasRelic(String id) {
        try {
            return AbstractDungeon.player != null && AbstractDungeon.player.hasRelic(id);
        } catch (Throwable t) {
            return false;
        }
    }

    /** True when the player owns any of the given relic ids. */
    public static boolean hasRelicAny(String... ids) {
        if (ids == null) {
            return false;
        }
        for (String id : ids) {
            if (hasRelic(id)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Relic multipliers go through one global strength setting, so a player who
     * thinks the synergy model is wrong can turn every one of them off with a
     * single slider instead of hunting for the offending entry.
     */
    private static float synergy(float multiplier) {
        float strength = NavSysConfigPanel.relicSynergy / 100.0f;
        return 1.0f + (multiplier - 1.0f) * strength;
    }

    private static float relicBoost(boolean owned, float multiplier) {
        return owned ? synergy(multiplier) : 1.0f;
    }

    /**
     * Elites are worth more than their relic when they carry the emerald key
     * (the flaming elite - one per act, and the only chance to get the key), and
     * several relics make the fight itself cheaper: Black Star doubles the drop,
     * Slaver's Collar adds energy, Preserved Insect cuts the elite's HP,
     * Sling of Courage adds strength.
     */
    private static float eliteRewardFactor(MapRoomNode node) {
        float factor = 1.0f;
        if (node != null && node.hasEmeraldKey) {
            factor *= synergy(NavSysConfigPanel.emeraldKeyBonus / 100.0f);
        }
        factor *= relicBoost(hasRelicAny("Black Star", "BlackStar"), 1.30f);
        factor *= relicBoost(hasRelicAny("SlaversCollar", "Slaver's Collar"), 1.15f);
        factor *= relicBoost(hasRelicAny("PreservedInsect", "Preserved Insect"), 1.20f);
        factor *= relicBoost(hasRelicAny("Sling", "Sling of Courage"), 1.10f);
        return factor;
    }

    /**
     * A campfire is worth as much as the options it offers: Shovel / Peace Pipe /
     * Girya / Dream Catcher / Ancient Tea Set add options, Regal Pillow makes the
     * heal worth more the more HP is missing, while Coffee Dripper and Fusion
     * Hammer each take half of the menu away.
     */
    private static float restFactor(float hp) {
        float factor = 1.0f;
        factor *= relicBoost(hasRelicAny("Shovel"), 1.15f);
        factor *= relicBoost(hasRelicAny("Peace Pipe", "PeacePipe"), 1.15f);
        factor *= relicBoost(hasRelicAny("Girya"), 1.10f);
        factor *= relicBoost(hasRelicAny("Dream Catcher", "DreamCatcher"), 1.10f);
        factor *= relicBoost(hasRelicAny("Ancient Tea Set", "AncientTeaSet"), 1.10f);
        if (hasRelicAny("Regal Pillow", "RegalPillow")) {
            factor *= synergy(1.0f + 0.30f * (1.0f - hp));
        }
        factor *= relicBoost(hasRelicAny("Coffee Dripper", "CoffeeDripper"), 0.50f);
        factor *= relicBoost(hasRelicAny("Fusion Hammer", "FusionHammer"), 0.65f);
        return factor;
    }

    /**
     * Fingerprint of every weight setting. A slider change alters it, which makes
     * the painted route recompute immediately instead of waiting for the next
     * room - the point of exposing the numbers is to see the effect live.
     */
    public static int configVersion() {
        int version = NavSysConfigPanel.baseElite;
        version = version * 31 + NavSysConfigPanel.baseRest;
        version = version * 31 + NavSysConfigPanel.baseShop;
        version = version * 31 + NavSysConfigPanel.baseQuestion;
        version = version * 31 + NavSysConfigPanel.baseMonster;
        version = version * 31 + NavSysConfigPanel.baseChest;
        version = version * 31 + NavSysConfigPanel.prefElite;
        version = version * 31 + NavSysConfigPanel.prefQuestion;
        version = version * 31 + NavSysConfigPanel.prefShop;
        version = version * 31 + NavSysConfigPanel.prefRest;
        version = version * 31 + NavSysConfigPanel.prefMonster;
        version = version * 31 + NavSysConfigPanel.riskTolerance;
        version = version * 31 + NavSysConfigPanel.deckStrength;
        version = version * 31 + NavSysConfigPanel.decayPercent;
        version = version * 31 + NavSysConfigPanel.questionStreakPenalty;
        version = version * 31 + NavSysConfigPanel.eliteNoRestPenalty;
        version = version * 31 + NavSysConfigPanel.noRestStreakPenalty;
        version = version * 31 + NavSysConfigPanel.shopBeforeEliteBonus;
        version = version * 31 + NavSysConfigPanel.hpLowPercent;
        version = version * 31 + NavSysConfigPanel.hpHighPercent;
        version = version * 31 + NavSysConfigPanel.shopGoldTarget;
        version = version * 31 + NavSysConfigPanel.emeraldKeyBonus;
        version = version * 31 + NavSysConfigPanel.relicSynergy;
        return version;
    }
}
