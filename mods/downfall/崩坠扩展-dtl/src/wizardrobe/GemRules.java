package wizardrobe;

import com.badlogic.gdx.math.MathUtils;
import com.evacipated.cardcrawl.modthespire.Loader;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.helpers.ModHelper;
import guardian.GuardianMod;
import guardian.cards.AbstractGuardianCard;
import java.lang.reflect.Field;
import java.util.List;
import wizardrobe.cards.PunchedSocketsModifier;

/** Shared gem counting and custom modifier rules. */
public final class GemRules {
    public static final String HUNTER = "wizardrobe:GemHunter";
    public static final String WRATH = "wizardrobe:SeventhMistressWrath";
    public static final String AUCTION = "wizardrobe:ExclusiveAuction";
    public static final String GEM_POWER = "wizardrobe:GemPower";
    public static final String HUNTER_DESCRIPTION = "没有镶嵌宝石的牌对敌人造成的伤害降低30%；镶嵌宝石的牌对敌人造成的伤害提高30%。";
    public static final String GEM_POWER_DESCRIPTION = "攻击牌每镶嵌一颗宝石，对敌人造成的伤害额外提高10%，上限为50%。 NL 技能牌每镶嵌一颗宝石，打出时获得3格挡，上限为15；能力牌每镶嵌一颗宝石，打出时获得6格挡，上限为30。";

    /** Damage multiplier of cards without any gem socketed (damage -30%). */
    public static final float NO_GEM_MULTIPLIER = 0.7f;
    /** Gem Hunter alone grants a flat +30% on gemmed cards. */
    public static final float GEM_MULTIPLIER = 1.3f;
    private static final String NETWORK_PLAYER_CLASS = "spireTogether.monsters.CharacterEntity";

    private static Field connectedField;
    private static Field dataField;
    private static Field settingsField;
    private static Field customModsField;
    private static Field modIdField;
    private static boolean reflectionReady;

    private GemRules() {
    }

    /** True when the card has at least one filled socket, either native (Guardian) or punched by this mod. Empty sockets do not count. */
    public static boolean hasGem(AbstractCard card) {
        return gemCount(card) > 0;
    }

    public static int gemCount(AbstractCard card) {
        if (card == null) return 0;
        int count = 0;
        if (card instanceof AbstractGuardianCard) {
            List<GuardianMod.socketTypes> sockets = ((AbstractGuardianCard) card).sockets;
            if (sockets != null) {
                for (GuardianMod.socketTypes gem : sockets) {
                    if (gem != null) count++;
                }
            }
        }
        PunchedSocketsModifier extra = PunchedSocketsModifier.get(card);
        if (extra != null) {
            extra.sanitize(card);
            if (extra.gems != null) {
                for (GuardianMod.socketTypes gem : extra.gems) {
                    if (gem != null) count++;
                }
            }
        }
        return count;
    }

    private static int damageTenths(AbstractCard card, boolean hunter, boolean gemPower) {
        int count = gemCount(card);
        int tenths = hunter ? (count == 0 ? 7 : 13) : 10;
        if (gemPower && card != null && card.type == AbstractCard.CardType.ATTACK) {
            tenths += Math.min(count, 5);
        }
        return tenths;
    }

    public static float multiplier(AbstractCard card) {
        return damageTenths(card, true, false) / 10.0f;
    }

    /**
     * Pure scaling used by the damage hooks: applies the Gem Hunter multiplier to a fully
     * modified damage value (strength, vulnerable, weak, ... already included) and rounds UP.
     */
    public static float scaled(float damage, AbstractCard card) {
        return scaled(damage, card, true, false);
    }

    public static float scaled(float damage, AbstractCard card, boolean hunter, boolean gemPower) {
        if (damage <= 0.0f) return damage;
        int tenths = damageTenths(card, hunter, gemPower);
        if (tenths == 10) return damage;
        // Add percentages first, then scale and round once; do not multiply two bonuses.
        return (float) Math.ceil(((double) damage * tenths) / 10.0d);
    }

    /**
     * Hook body used right before the vanilla MathUtils.floor(...) in AbstractCard.calculateCardDamage / applyPowers.
     * The multiplier therefore runs after every other damage modifier and the vanilla floor becomes a no-op
     * because the value is already an integer (ceiling).
     */
    public static float scale(AbstractCard card, Object target, float damage) {
        if (damage <= 0.0f || AbstractDungeon.player == null || isNetworkPlayer(target)) return damage;
        boolean hunter = enabled(HUNTER);
        boolean gemPower = enabled(GEM_POWER);
        if (!hunter && !gemPower) return damage;
        float result = scaled(damage, card, hunter, gemPower);
        if (MathUtils.floor(result) != card.baseDamage) {
            card.isDamageModified = true;
        }
        return result;
    }

    public static boolean hunterActive() {
        return AbstractDungeon.player != null && enabled(HUNTER);
    }

    /** PvP targets from the optional Spire Together mod are left untouched. */
    public static boolean isNetworkPlayer(Object target) {
        Class<?> c = target == null ? null : target.getClass();
        while (c != null) {
            if (NETWORK_PLAYER_CLASS.equals(c.getName())) {
                return true;
            }
            c = c.getSuperclass();
        }
        return false;
    }

    public static boolean auctionLoaded() {
        return Loader.isModLoaded("CampfireAuction");
    }

    public static boolean enabled(String id) {
        if (!Loader.isModLoaded("spireTogether")) {
            return ModHelper.isModEnabled(id);
        }
        try {
            if (!reflectionReady) {
                ClassLoader loader = GemRules.class.getClassLoader();
                connectedField = Class.forName("spireTogether.SpireTogetherMod", false, loader).getField("isConnected");
                dataField = Class.forName("spireTogether.network.P2P.P2PManager", false, loader).getField("data");
                settingsField = Class.forName("spireTogether.network.P2P.P2PClientData", false, loader).getField("settings");
                customModsField = Class.forName("spireTogether.network.objects.settings.GameSettings", false, loader).getField("customMods");
                modIdField = Class.forName("spireTogether.network.objects.settings.NetworkCustomMod", false, loader).getField("id");
                reflectionReady = true;
            }
            if (!Boolean.TRUE.equals(connectedField.get(null))) {
                return ModHelper.isModEnabled(id);
            }
            Object data = dataField.get(null);
            if (data == null) {
                return false;
            }
            Object settings = settingsField.get(data);
            if (settings == null) {
                return false;
            }
            List<?> mods = (List<?>) customModsField.get(settings);
            if (mods == null) {
                return false;
            }
            for (Object mod : mods) {
                if (mod == null || !id.equals(modIdField.get(mod))) continue;
                return true;
            }
            return false;
        } catch (LinkageError | ReflectiveOperationException throwable) {
            return false;
        }
    }
}
