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

/** Shared rules for the Gem Hunter blight and the custom-mode modifiers. */
public final class GemRules {
    public static final String HUNTER = "wizardrobe:GemHunter";
    public static final String WRATH = "wizardrobe:SeventhMistressWrath";
    public static final String AUCTION = "wizardrobe:ExclusiveAuction";

    /** Damage multiplier of cards without any gem socketed (damage -30%). */
    public static final float NO_GEM_MULTIPLIER = 0.7f;
    /** Damage multiplier of cards with at least one gem socketed (damage +30%). */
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
        if (card == null) {
            return false;
        }
        if (card instanceof AbstractGuardianCard) {
            List<GuardianMod.socketTypes> sockets = ((AbstractGuardianCard) card).sockets;
            if (sockets != null) {
                for (GuardianMod.socketTypes gem : sockets) {
                    if (gem == null) continue;
                    return true;
                }
            }
        }
        PunchedSocketsModifier extra = PunchedSocketsModifier.get(card);
        if (extra == null) {
            return false;
        }
        extra.sanitize(card);
        if (extra.gems == null) {
            return false;
        }
        for (GuardianMod.socketTypes gem : extra.gems) {
            if (gem == null) continue;
            return true;
        }
        return false;
    }

    public static float multiplier(AbstractCard card) {
        return hasGem(card) ? GEM_MULTIPLIER : NO_GEM_MULTIPLIER;
    }

    /**
     * Pure scaling used by the damage hooks: applies the Gem Hunter multiplier to a fully
     * modified damage value (strength, vulnerable, weak, ... already included) and rounds UP.
     */
    public static float scaled(float damage, AbstractCard card) {
        if (damage <= 0.0f) {
            return damage;
        }
        // Use the exact rational factors 7/10 and 13/10 rather than approximate float multipliers.
        // This preserves genuine small fractions (no fixed epsilon) and exact products such as 10*1.3=13.
        float result = (float) Math.ceil(((double) damage * (hasGem(card) ? 13 : 7)) / 10.0d);
        return result < 0.0f ? 0.0f : result;
    }

    /**
     * Hook body used right before the vanilla MathUtils.floor(...) in AbstractCard.calculateCardDamage / applyPowers.
     * The multiplier therefore runs after every other damage modifier and the vanilla floor becomes a no-op
     * because the value is already an integer (ceiling).
     */
    public static float scale(AbstractCard card, Object target, float damage) {
        if (damage <= 0.0f || !hunterActive() || isNetworkPlayer(target)) {
            return damage;
        }
        float result = scaled(damage, card);
        if (MathUtils.floor(result) != card.baseDamage) {
            card.isDamageModified = true;
        }
        return result;
    }

    public static boolean hunterActive() {
        return AbstractDungeon.player != null && AbstractDungeon.player.hasBlight(HUNTER);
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
