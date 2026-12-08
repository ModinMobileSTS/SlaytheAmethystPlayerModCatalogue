package shadowpriestzh;

import com.evacipated.cardcrawl.modthespire.lib.SpirePatch2;
import com.evacipated.cardcrawl.modthespire.lib.SpirePostfixPatch;
import com.megacrit.cardcrawl.core.AbstractCreature;
import com.megacrit.cardcrawl.core.Settings;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import java.util.Locale;
import shadowpriest.powers.AtonementPower;
import shadowpriest.powers.BarrierPower;
import shadowpriest.powers.BodyAndSoulPower;
import shadowpriest.powers.DarkReinforcementPower;
import shadowpriest.powers.DesperatePrayerPower;
import shadowpriest.powers.DragonwrathPower;
import shadowpriest.powers.EventHorizonPower;
import shadowpriest.powers.FadePower;
import shadowpriest.powers.GuardianAngelPower;
import shadowpriest.powers.HaloPower;
import shadowpriest.powers.HastePower;
import shadowpriest.powers.InsidiousIrePower;
import shadowpriest.powers.InsightDebtPower;
import shadowpriest.powers.InsightLockPower;
import shadowpriest.powers.MadnessPower;
import shadowpriest.powers.MasteryPower;
import shadowpriest.powers.MindSoothePower;
import shadowpriest.powers.PowerInfusionPower;
import shadowpriest.powers.ProtectedChannelPower;
import shadowpriest.powers.PsychicLinkPower;
import shadowpriest.powers.ReapingMadnessPower;
import shadowpriest.powers.ReflectionThornsPower;
import shadowpriest.powers.SearingNightmarePower;
import shadowpriest.powers.ShadowCommittalPower;
import shadowpriest.powers.ShadowCrashPower;
import shadowpriest.powers.ShadowDotPower;
import shadowpriest.powers.ShadowMendDebtPower;
import shadowpriest.powers.ShadowWeavingPower;
import shadowpriest.powers.SurrenderDeadlinePower;
import shadowpriest.powers.SurrenderExposurePower;
import shadowpriest.powers.TitheEvasionPower;
import shadowpriest.powers.ValanyrPower;
import shadowpriest.powers.VampiricEmbracePower;
import shadowpriest.powers.VoidformPower;

/**
 * Replaces the hard-coded English power tooltips of the Shadow Priest mod with
 * the Chinese text from PowerStrings.json. Every power refreshes its tooltip in
 * updateDescription(), so a postfix there covers both the constructor call and
 * later amount changes.
 */
public final class PowerZhPatches {

    private PowerZhPatches() {
    }

    static boolean zh() {
        return Settings.language == Settings.GameLanguage.ZHS;
    }

    @SpirePatch2(clz = AtonementPower.class, method = "updateDescription", paramtypez = {})
    public static class Atonement {
        @SpirePostfixPatch
        public static void postfix(AtonementPower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:Atonement", __instance.amount);
        }
    }

    @SpirePatch2(clz = MadnessPower.class, method = "updateDescription", paramtypez = {})
    public static class Madness {
        @SpirePostfixPatch
        public static void postfix(MadnessPower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:Madness", __instance.tickDamage());
        }
    }

    @SpirePatch2(clz = MasteryPower.class, method = "updateDescription", paramtypez = {})
    public static class Mastery {
        @SpirePostfixPatch
        public static void postfix(MasteryPower __instance) {
            if (!zh()) {
                return;
            }
            int amount = __instance.amount;
            PowerZh.setName(__instance, "shadowpriest:Mastery");
            if (amount < 0) {
                PowerZh.setDesc(__instance, "shadowpriest:Mastery", "DESCRIPTION_NEGATIVE", -amount);
            } else {
                PowerZh.setDesc(__instance, "shadowpriest:Mastery", "DESCRIPTION", amount);
            }
        }
    }

    @SpirePatch2(clz = HastePower.class, method = "updateDescription", paramtypez = {})
    public static class Haste {
        @SpirePostfixPatch
        public static void postfix(HastePower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:Haste", __instance.amount);
        }
    }

    @SpirePatch2(clz = BarrierPower.class, method = "updateDescription", paramtypez = {})
    public static class Barrier {
        @SpirePostfixPatch
        public static void postfix(BarrierPower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:Barrier", __instance.amount);
        }
    }

    @SpirePatch2(clz = ShadowDotPower.class, method = "updateDescription", paramtypez = {})
    public static class ShadowDot {
        @SpirePostfixPatch
        public static void postfix(ShadowDotPower __instance) {
            if (!zh()) {
                return;
            }
            boolean touch = ShadowDotPower.TOUCH.equals(__instance.ID);
            String id = touch ? "shadowpriest:Touch" : "shadowpriest:Pain";
            PowerZh.setName(__instance, id);
            PowerZh.setDesc(__instance, id, "DESCRIPTION", __instance.tickDamage(), __instance.amount);
        }
    }

    @SpirePatch2(clz = VoidformPower.class, method = "updateDescription", paramtypez = {})
    public static class Voidform {
        @SpirePostfixPatch
        public static void postfix(VoidformPower __instance) {
            if (!zh()) {
                return;
            }
            String id = "shadowpriest:VoidformActive";
            PowerZh.setName(__instance, id);
            if (__instance.permanent) {
                PowerZh.setDesc(__instance, id, "DESCRIPTION_PERMANENT");
            } else if (AbstractDungeon.player != null
                    && AbstractDungeon.player.hasRelic("shadowpriest:ImprovedVoidform")) {
                PowerZh.setDesc(__instance, id, "DESCRIPTION_IMPROVED");
            } else {
                PowerZh.setDesc(__instance, id, "DESCRIPTION");
            }
        }
    }

    @SpirePatch2(clz = InsightDebtPower.class, method = "updateDescription", paramtypez = {})
    public static class InsightDebt {
        @SpirePostfixPatch
        public static void postfix(InsightDebtPower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:InsightDebt", __instance.amount);
        }
    }

    @SpirePatch2(clz = InsightLockPower.class, method = "<ctor>", paramtypez = {AbstractCreature.class})
    public static class InsightUsed {
        @SpirePostfixPatch
        public static void postfix(InsightLockPower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:InsightUsed");
        }
    }

    @SpirePatch2(clz = ShadowMendDebtPower.class, method = "updateDescription", paramtypez = {})
    public static class ShadowMendDebt {
        @SpirePostfixPatch
        public static void postfix(ShadowMendDebtPower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:ShadowMendDebt", __instance.amount);
        }
    }

    @SpirePatch2(clz = FadePower.class, method = "updateDescription", paramtypez = {})
    public static class Fade {
        @SpirePostfixPatch
        public static void postfix(FadePower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:Fade", __instance.amount);
        }
    }

    @SpirePatch2(clz = GuardianAngelPower.class, method = "updateDescription", paramtypez = {})
    public static class GuardianAngel {
        @SpirePostfixPatch
        public static void postfix(GuardianAngelPower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:GuardianAngel");
        }
    }

    @SpirePatch2(clz = BodyAndSoulPower.class, method = "updateDescription", paramtypez = {})
    public static class BodyAndSoul {
        @SpirePostfixPatch
        public static void postfix(BodyAndSoulPower __instance) {
            if (!zh()) {
                return;
            }
            String chance = String.format(Locale.ROOT, "%.1f", __instance.missChance() * 100.0);
            PowerZh.set(__instance, "shadowpriest:BodyAndSoul", chance);
        }
    }

    @SpirePatch2(clz = DarkReinforcementPower.class, method = "updateDescription", paramtypez = {})
    public static class DarkReinforcement {
        @SpirePostfixPatch
        public static void postfix(DarkReinforcementPower __instance) {
            if (!zh()) {
                return;
            }
            String id = "shadowpriest:DarkReinforcement";
            PowerZh.set(__instance, id, __instance.amount);
            if (__instance.devourCopies > 0) {
                String extra = PowerZh.descOf(id, "DESCRIPTION_DEVOUR", __instance.devourCopies);
                if (extra != null) {
                    __instance.description += extra;
                }
            }
        }
    }

    @SpirePatch2(clz = EventHorizonPower.class, method = "updateDescription", paramtypez = {})
    public static class EventHorizon {
        @SpirePostfixPatch
        public static void postfix(EventHorizonPower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:EventHorizon", __instance.amount);
        }
    }

    @SpirePatch2(clz = HaloPower.class, method = "updateDescription", paramtypez = {})
    public static class Halo {
        @SpirePostfixPatch
        public static void postfix(HaloPower __instance) {
            if (!zh()) {
                return;
            }
            String id = "shadowpriest:Halo";
            PowerZh.setName(__instance, id, __instance.pulseDamage);
            PowerZh.setDesc(__instance, id, "DESCRIPTION",
                    __instance.pulseDamage, __instance.pulseHealing, __instance.amount);
        }
    }

    @SpirePatch2(clz = InsidiousIrePower.class, method = "updateDescription", paramtypez = {})
    public static class InsidiousIre {
        @SpirePostfixPatch
        public static void postfix(InsidiousIrePower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:InsidiousIre", __instance.amount);
        }
    }

    @SpirePatch2(clz = MindSoothePower.class, method = "updateDescription", paramtypez = {})
    public static class MindSoothe {
        @SpirePostfixPatch
        public static void postfix(MindSoothePower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:MindSoothe", __instance.amount);
        }
    }

    @SpirePatch2(clz = PowerInfusionPower.class, method = "updateDescription", paramtypez = {})
    public static class PowerInfusion {
        @SpirePostfixPatch
        public static void postfix(PowerInfusionPower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:PowerInfusion", __instance.amount);
        }
    }

    @SpirePatch2(clz = ProtectedChannelPower.class, method = "updateDescription", paramtypez = {})
    public static class ProtectedChannel {
        @SpirePostfixPatch
        public static void postfix(ProtectedChannelPower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:ProtectedChannel", __instance.amount);
        }
    }

    @SpirePatch2(clz = PsychicLinkPower.class, method = "updateDescription", paramtypez = {})
    public static class PsychicLink {
        @SpirePostfixPatch
        public static void postfix(PsychicLinkPower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:PsychicLink", __instance.amount);
        }
    }

    @SpirePatch2(clz = ReapingMadnessPower.class, method = "updateDescription", paramtypez = {})
    public static class ReapingMadness {
        @SpirePostfixPatch
        public static void postfix(ReapingMadnessPower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:ReapingMadness", __instance.amount);
        }
    }

    @SpirePatch2(clz = ReflectionThornsPower.class, method = "updateDescription", paramtypez = {})
    public static class ReflectionThorns {
        @SpirePostfixPatch
        public static void postfix(ReflectionThornsPower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:ReflectionThorns", __instance.amount);
        }
    }

    @SpirePatch2(clz = SearingNightmarePower.class, method = "updateDescription", paramtypez = {})
    public static class SearingNightmare {
        @SpirePostfixPatch
        public static void postfix(SearingNightmarePower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:SearingNightmare", __instance.amount);
        }
    }

    @SpirePatch2(clz = ShadowCommittalPower.class, method = "updateDescription", paramtypez = {})
    public static class ShadowCommittal {
        @SpirePostfixPatch
        public static void postfix(ShadowCommittalPower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:ShadowCommittal", __instance.amount);
        }
    }

    @SpirePatch2(clz = ShadowCrashPower.class, method = "<ctor>", paramtypez = {AbstractCreature.class, int.class})
    public static class ShadowCrash {
        @SpirePostfixPatch
        public static void postfix(ShadowCrashPower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:ShadowCrash", __instance.amount);
        }
    }

    @SpirePatch2(clz = ShadowWeavingPower.class, method = "updateDescription", paramtypez = {})
    public static class ShadowWeaving {
        @SpirePostfixPatch
        public static void postfix(ShadowWeavingPower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:ShadowWeaving", __instance.amount);
        }
    }

    @SpirePatch2(clz = SurrenderDeadlinePower.class, method = "updateDescription", paramtypez = {})
    public static class SurrenderDeadline {
        @SpirePostfixPatch
        public static void postfix(SurrenderDeadlinePower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:SurrenderDeadline", __instance.gain, __instance.amount);
        }
    }

    @SpirePatch2(clz = SurrenderExposurePower.class, method = "updateDescription", paramtypez = {})
    public static class SurrenderExposure {
        @SpirePostfixPatch
        public static void postfix(SurrenderExposurePower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:SurrenderExposure");
        }
    }

    @SpirePatch2(clz = TitheEvasionPower.class, method = "updateDescription", paramtypez = {})
    public static class TitheEvasion {
        @SpirePostfixPatch
        public static void postfix(TitheEvasionPower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:TitheEvasion", __instance.amount);
        }
    }

    @SpirePatch2(clz = ValanyrPower.class, method = "updateDescription", paramtypez = {})
    public static class Valanyr {
        @SpirePostfixPatch
        public static void postfix(ValanyrPower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:Valanyr");
        }
    }

    @SpirePatch2(clz = VampiricEmbracePower.class, method = "updateDescription", paramtypez = {})
    public static class VampiricEmbrace {
        @SpirePostfixPatch
        public static void postfix(VampiricEmbracePower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:VampiricEmbrace", __instance.amount);
        }
    }

    @SpirePatch2(clz = DragonwrathPower.class, method = "updateDescription", paramtypez = {})
    public static class Dragonwrath {
        @SpirePostfixPatch
        public static void postfix(DragonwrathPower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:Dragonwrath", __instance.amount);
        }
    }

    @SpirePatch2(clz = DesperatePrayerPower.class, method = "updateDescription", paramtypez = {})
    public static class DesperatePrayer {
        @SpirePostfixPatch
        public static void postfix(DesperatePrayerPower __instance) {
            if (!zh()) {
                return;
            }
            PowerZh.set(__instance, "shadowpriest:DesperatePrayer");
        }
    }
}
