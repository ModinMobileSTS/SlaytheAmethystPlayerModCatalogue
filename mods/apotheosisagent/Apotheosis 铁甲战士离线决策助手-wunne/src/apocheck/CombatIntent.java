package apocheck;

import apocheck.Encoder.Tok;
import com.megacrit.cardcrawl.monsters.AbstractMonster.Intent;

final class CombatIntent {
    static void encode(Encoder encoder, Tok target, Intent intent, int damage,
                       boolean multiDamage, int multiAmount, boolean hidden) {
        boolean attacking = !hidden && (intent == Intent.ATTACK || intent == Intent.ATTACK_BUFF
                || intent == Intent.ATTACK_DEBUFF || intent == Intent.ATTACK_DEFEND);
        int publicDamage = attacking ? Math.max(0, damage) : 0;
        int hits = attacking ? (multiDamage ? Math.max(1, multiAmount) : 1) : 0;
        target.v("intent", encoder.code("intent", hidden ? "HIDDEN" : intent.name()))
                .v("intent_dmg", publicDamage).v("intent_hits", hits)
                .v("intent_total", publicDamage * hits);
    }

    static void check(Encoder encoder) {
        for (Intent intent : Intent.values()) {
            Tok target = new Tok("MONSTER", "monsters");
            encode(encoder, target, intent, 12, true, 3, false);
            boolean attacking = intent.name().startsWith("ATTACK");
            if (target.val("intent") != encoder.code("intent", intent.name())
                    || target.val("intent_dmg") != (attacking ? 12 : 0)
                    || target.val("intent_hits") != (attacking ? 3 : 0)
                    || target.val("intent_total") != (attacking ? 36 : 0)) {
                throw new IllegalStateException("public combat intent " + intent);
            }
            encode(encoder, target, intent, 12, true, 3, true);
            if (target.val("intent") != encoder.code("intent", "HIDDEN")
                    || target.val("intent_dmg") != 0 || target.val("intent_hits") != 0
                    || target.val("intent_total") != 0) {
                throw new IllegalStateException("hidden combat intent " + intent);
            }
        }
        Tok target = new Tok("MONSTER", "monsters");
        encode(encoder, target, Intent.ATTACK, 0, false, -1, false);
        if (target.val("intent_hits") != 1 || target.val("intent_dmg") != 0) {
            throw new IllegalStateException("zero damage attack");
        }
        encode(encoder, target, Intent.ATTACK_DEBUFF, 0, true, 3, false);
        if (target.val("intent_hits") != 3 || target.val("intent_total") != 0) {
            throw new IllegalStateException("zero damage multi attack");
        }
        DefenseCorrectionCheck.check(encoder);
        System.out.println("[Apo] non-attack stale damage, zero damage attack and hidden intent OK");
        IntentCheck.check(encoder);
    }
}
