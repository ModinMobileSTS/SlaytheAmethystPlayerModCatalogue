package apocheck;

import apocheck.Encoder.Tok;
import com.megacrit.cardcrawl.cards.red.Anger;
import com.megacrit.cardcrawl.cards.red.Bash;
import com.megacrit.cardcrawl.cards.red.Defend_Red;
import com.megacrit.cardcrawl.cards.red.Strike_Red;
import com.megacrit.cardcrawl.events.exordium.Cleric;

final class ClericEncodingCheck {
    static void check(Encoder encoder) {
        for (int cost : new int[]{50, 75}) {
            Tok heal = new Tok("OPTION", "options");
            Tok purify = new Tok("OPTION", "options");
            Tok leave = new Tok("OPTION", "options");
            EventOptions.clericParameters(0, 22, cost, heal);
            EventOptions.clericParameters(3, 22, cost, purify);
            EventOptions.clericParameters(6, 22, cost, leave);
            require(heal.size() == 1 && heal.val("o_ev_p1") == 22, "heal parameter");
            require(purify.size() == 1 && purify.val("o_ev_p1") == cost, "purify parameter");
            require(leave.isEmpty(), "leave parameters");
        }
        Tok disabled = new Tok("OPTION", "options");
        EventOptions.clericParameters(1, 0, 50, disabled);
        require(disabled.size() == 1 && disabled.val("o_ev_p1") == 35, "disabled heal parameter");
        require(label(Cleric.OPTIONS[0] + 22 + Cleric.OPTIONS[8]) == 0
                && label(Cleric.OPTIONS[3] + 50 + Cleric.OPTIONS[4]) == 3
                && label(Cleric.OPTIONS[6]) == 6, "localized option labels");

        for (int hp : new int[]{88, 30}) {
            Choices original = board(encoder, hp, 3, true);
            Choices corrected = board(encoder, hp, 3, false);
            Details before = new Details(original, "EVENT");
            Details after = new Details(corrected, "EVENT");
            require(corrected.moves.size() == 3, "all event choices retained");
            require(corrected.moves.get(0).val("o_ev_p1") == 22
                    && !corrected.moves.get(0).containsKey("o_ev_p2"), "sealed heal encoding");
            if (hp == 88) {
                require(before.best == 0 && after.best == 1, "full-health encoding regression");
                require(after.probs.get(corrected.moves.get(0).src) < 0.001,
                        "full-health heal probability");
            } else {
                require(after.best == 0, "injured player may still choose healing");
            }
            require(after.guarded < 0 && after.reviewed < 0, "unmodified model recommendation");
            System.out.println("[ApoCleric] hp=" + hp + "/88 gold=112 old=" + before.header
                    + " scores=" + before.sub + " corrected=" + after.header + " scores=" + after.sub);
        }
        Choices highAscension = board(encoder, 88, 15, false);
        require(highAscension.moves.get(1).val("o_ev_p1") == 75, "ascension removal cost");
        System.out.println("[Apo] Cleric dialog labels, parameters, full-health/injured policy regression and full choice retention OK");
    }

    private static int label(String message) {
        int match = -1;
        int longest = 0;
        for (int i = 0; i < Cleric.OPTIONS.length; i++) {
            String prefix = Cleric.OPTIONS[i];
            if (prefix.length() > longest && message.startsWith(prefix)) {
                longest = prefix.length();
                match = i;
            }
        }
        return match;
    }

    private static Choices board(Encoder encoder, int hp, int ascension, boolean oldEncoding) {
        int event = encoder.id("events", "The Cleric");
        require(event > 0, "event ID");
        Choices board = new Choices(encoder);
        board.global = board.add("GLOBAL", "scalars").v("decision_kind", 7)
                .v("act", 1).v("floor", 2).v("ascension", ascension)
                .v("event_id", event).v("gold", 112).v("purge_cost", 75).v("room_kind", 6);
        Choices.deckContext(board.global, encoder, 11, "Slime Boss", 0, 40,
                false, false, false, false, false);
        board.add("VALUE", null);
        board.add("PLAYER", "scalars").v("hp", hp).v("max_hp", 88)
                .v("energy_master", 3).v("potion_slots", 3)
                .v("character", encoder.code("player_class", "IRONCLAD")).cr = 1;
        board.add("RELIC", "relics").v("relic_id", encoder.id("relics", "Burning Blood"))
                .v("counter", -1).v("used_up", 0).v("grayscale", 0);
        for (int i = 0; i < 3; i++) {
            Tok potion = board.add("POTION", "potions").v("slot_exists", 1);
            potion.src = 97 + i;
        }
        for (int i = 0; i < 5; i++) board.card(new Strike_Red(), 8, null);
        for (int i = 0; i < 4; i++) board.card(new Defend_Red(), 8, null);
        board.card(new Bash(), 8, null);
        board.card(new Anger(), 8, null);
        Audit.merge(board);
        int cost = ascension >= 15 ? 75 : 50;
        Tok heal = board.option(2, "治疗").v("o_event", event).v("o_ev_label", 0);
        if (oldEncoding) heal.v("o_ev_p1", 35).v("o_ev_p2", 22);
        else EventOptions.clericParameters(0, 22, cost, heal);
        Tok purify = board.option(2, "净化").v("o_event", event).v("o_ev_label", 3);
        EventOptions.clericParameters(3, 22, cost, purify);
        Tok leave = board.option(2, "离开").v("o_event", event).v("o_ev_label", 6);
        EventOptions.clericParameters(6, 22, cost, leave);
        board.seal();
        return board;
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("Cleric encoding: " + message);
    }
}
