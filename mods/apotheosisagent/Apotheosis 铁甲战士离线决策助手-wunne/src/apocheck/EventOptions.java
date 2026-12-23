package apocheck;

import apocheck.Encoder.Tok;
import com.megacrit.cardcrawl.events.city.TheLibrary;
import com.megacrit.cardcrawl.events.exordium.Cleric;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class EventOptions {
    private static final Pattern NUMBERS = Pattern.compile("-?[0-9]{1,5}");

    static void parameters(Object event, int label, String text, Tok option) {
        if (event instanceof TheLibrary) {
            libraryParameters(label, ModelCheck.count(event, "healAmt", -1), text, option);
            return;
        }
        if (event instanceof Cleric) {
            clericParameters(label, ModelCheck.count(event, "healAmt", -1),
                    ModelCheck.count(event, "purifyCost", -1), option);
            return;
        }
        String name = event.getClass().getSimpleName();
        if (name.equals("Designer")) {
            designerParameters(event, label, option);
            return;
        }
        String[] fragments;
        try {
            fragments = (String[]) event.getClass().getField("OPTIONS").get(null);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalArgumentException("事件选项文案读取失败", ex);
        }
        protocolParameters(name, label, fragments, text, option);
    }

    private static void designerParameters(Object event, int label, Tok option) {
        String field = label == 1 ? "adjustCost" : label == 2 ? "cleanUpCost"
                : label == 3 ? "fullServiceCost" : label == 4 ? "hpLoss" : null;
        if (field == null) return;
        int amount = ModelCheck.count(event, field, -1);
        if (amount < 0) throw new IllegalArgumentException("设计师事件参数读取失败");
        option.v("o_ev_p1", amount);
        if (label == 1 && Boolean.FALSE.equals(ModelCheck.field(event, "adjustmentUpgradesOne"))
                || label == 2 && Boolean.FALSE.equals(ModelCheck.field(event, "cleanUpRemovesCards"))) {
            option.v("o_ev_p2", 2);
        }
    }

    static void protocolParameters(String event, int label, String[] fragments, String text, Tok option) {
        int count = parameterCount(event, label);
        if (count == 0) return;
        // OPTIONS[label] is a literal prefix. Its fixed numbers are not dialog parameters.
        String prefix = label >= 0 && label < fragments.length ? clean(fragments[label]) : "";
        String remainder = clean(text);
        if (prefix.isEmpty() || !remainder.startsWith(prefix)) {
            throw new IllegalArgumentException("事件选项编号不匹配 " + event + "/" + label);
        }
        remainder = remainder.substring(prefix.length());
        String suffix = "";
        for (String fragment : fragments) {
            String literal = clean(fragment);
            if (literal.length() > suffix.length() && remainder.endsWith(literal)) suffix = literal;
        }
        remainder = remainder.substring(0, remainder.length() - suffix.length());
        if (event.equals("TheJoust")) {
            String middle = clean(fragments[label == 1 ? 2 : 5]);
            remainder = remainder.replace(middle, " " );
        }
        Matcher match = NUMBERS.matcher(remainder);
        for (int i = 1; i <= count; i++) {
            if (!match.find()) throw new IllegalArgumentException("事件参数缺失 " + event + "/" + label);
            option.v("o_ev_p" + i, Integer.parseInt(match.group()));
        }
        if (match.find()) throw new IllegalArgumentException("事件参数不匹配 " + event + "/" + label);
    }

    static String clean(String text) {
        return text.replaceAll("#[a-zA-Z]", "").replace(" NL ", " ");
    }

    private static int parameterCount(String event, int label) {
        // Parameter arities from sts-engine/src/events, including result and disabled pages.
        switch (event) {
            case "MoaiHead": return label == 0 ? 1 : 0;
            case "SensoryStone": return label == 1 || label == 2 ? 1 : 0;
            case "TombRedMask": return label == 2 ? 1 : 0;
            case "WindingHalls": return label == 1 || label == 3 || label == 6 ? 1 : 0;
            case "Addict": case "Beggar": return label == 0 || label == 2 ? 1 : 0;
            case "CursedTome": return label == 5 ? 1 : 0;
            case "ForgottenAltar": return label == 2 ? 2 : 0;
            case "Ghosts": return label == 0 || label == 3 ? 1 : 0;
            case "KnowingSkull": return label == 5 ? 2 : label == 3 || label == 4 || label == 7 ? 1 : 0;
            case "Nest": return label == 0 || label == 2 ? 1 : 0;
            case "TheJoust": return label == 1 || label == 4 ? 2 : 0;
            case "TheLibrary": return label == 1 ? 1 : 0;
            case "TheMausoleum": case "Vampires": return label == 0 ? 1 : 0;
            case "BigFish": return label == 0 || label == 2 ? 1 : 0;
            case "Cleric": return label == 0 || label == 1 || label == 3 ? 1 : 0;
            case "DeadAdventurer": return label == 0 || label == 3 ? 1 : 0;
            case "GoldenIdolEvent": return label == 3 || label == 5 ? 1 : 0;
            case "GoldenWing": return label == 2 ? 2 : label == 0 || label == 5 ? 1 : 0;
            case "GoopPuddle": return label == 0 ? 2 : label == 3 ? 1 : 0;
            case "Mushrooms": return label == 1 ? 1 : 0;
            case "ScrapOoze": return label == 0 || label == 4 ? 2 : 0;
            case "ShiningLight": case "Sssserpent": case "GoldShrine": return label == 0 ? 1 : 0;
            case "FaceTrader": return label == 0 ? 2 : 0;
            case "GremlinWheelGame": return label == 6 ? 1 : 0;
            case "WeMeetAgain": return label == 2 ? 1 : 0;
            case "WomanInBlue": return label >= 0 && label <= 2 || label == 5 ? 1 : 0;
            default: return 0;
        }
    }

    static void clericParameters(int label, int heal, int purifyCost, Tok option) {
        // Match sts-engine events/exordium/cleric.rs first_page dialog parameters.
        // The 35-gold heal price is already part of OPTIONS[0].
        if (label == 0 || label == 3) {
            int amount = label == 0 ? heal : purifyCost;
            if (amount < 0) throw new IllegalArgumentException("牧师事件参数读取失败");
            option.v("o_ev_p1", amount);
        } else if (label == 1) {
            option.v("o_ev_p1", Cleric.HEAL_COST);
        }
    }

    private static void libraryParameters(int label, int heal, String text, Tok option) {
        if (label != 1) return;
        if (heal < 0) throw new IllegalArgumentException("图书馆治疗量读取失败");
        option.v("o_ev_p1", heal);
    }

    static void check(Encoder encoder) {
        ClericEncodingCheck.check(encoder);
        EventEncodingCheck.check();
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
