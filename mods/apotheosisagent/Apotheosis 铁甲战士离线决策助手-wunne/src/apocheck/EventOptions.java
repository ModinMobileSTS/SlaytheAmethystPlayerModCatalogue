package apocheck;

import apocheck.Encoder.Tok;
import com.megacrit.cardcrawl.events.city.TheLibrary;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class EventOptions {
    private static final Pattern NUMBERS = Pattern.compile("-?[0-9]{1,5}");

    static void parameters(Object event, int label, String text, Tok option) {
        if (event instanceof TheLibrary) {
            libraryParameters(label, ModelCheck.count(event, "healAmt", -1), text, option);
            return;
        }
        textParameters(text, option);
    }

    private static void libraryParameters(int label, int heal, String text, Tok option) {
        // The model's event dialog has no parameters for Read and one for Sleep.
        // The twenty-card offer is a constant in OPTIONS[0], not a dialog parameter.
        if (label == 0) return;
        if (label == 1 && heal >= 0) {
            option.v("o_ev_p1", heal);
            return;
        }
        textParameters(text, option);
    }

    private static void textParameters(String text, Tok option) {
        Matcher match = NUMBERS.matcher(text);
        for (int i = 1; i <= 3 && match.find(); i++) {
            option.v("o_ev_p" + i, Integer.parseInt(match.group()));
        }
    }

    static void check(Encoder encoder) {
        String[] options = TheLibrary.OPTIONS;
        Tok read = new Tok("OPTION", "options");
        libraryParameters(0, 32, options[0], read);
        Tok sleep = new Tok("OPTION", "options");
        libraryParameters(1, 32, options[1] + 32 + options[2], sleep);
        Tok ascensionSleep = new Tok("OPTION", "options");
        libraryParameters(1, 20, options[1] + 20 + options[2], ascensionSleep);
        if (!read.isEmpty() || sleep.val("o_ev_p1") != 32 || sleep.size() != 1
                || ascensionSleep.val("o_ev_p1") != 20 || ascensionSleep.size() != 1) {
            throw new IllegalStateException("Library dialog parameters");
        }
        int id = encoder.id("events", "The Library");
        if (id <= 0) throw new IllegalStateException("Library event ID");
        for (int hp : new int[]{98, 30}) {
            Choices board = new Choices(encoder);
            board.global = board.add("GLOBAL", "scalars").v("decision_kind", 7)
                    .v("act", 2).v("floor", 19).v("ascension", 1).v("event_id", id)
                    .v("deck_size", 3).v("gold", 201).v("room_kind", 6);
            board.add("VALUE", null);
            board.add("PLAYER", "scalars").v("hp", hp).v("max_hp", 98)
                    .v("energy_master", 3).v("character", encoder.code("player_class", "IRONCLAD")).cr = 1;
            for (com.megacrit.cardcrawl.cards.AbstractCard card : new com.megacrit.cardcrawl.cards.AbstractCard[]{
                    new com.megacrit.cardcrawl.cards.red.Strike_Red(),
                    new com.megacrit.cardcrawl.cards.red.Defend_Red(),
                    new com.megacrit.cardcrawl.cards.red.Bash()}) {
                board.card(card, 8, null);
            }
            board.option(2, "read").v("o_event", id).v("o_ev_label", 0).putAll(read);
            board.option(2, "sleep").v("o_event", id).v("o_ev_label", 1).putAll(sleep);
            board.seal();
            Details result = new Details(board, "EVENT");
            if (board.moves.get(0).containsKey("o_ev_p1")
                    || board.moves.get(1).val("o_ev_p1") != 32
                    || board.rows.get(2).val("hp") != hp
                    || hp == 98 && result.best != 0) {
                throw new IllegalStateException("Library event regression hp=" + hp);
            }
            System.out.println("[Apo] Library regression hp=" + hp + "/98 " + result.header);
        }
    }
}
