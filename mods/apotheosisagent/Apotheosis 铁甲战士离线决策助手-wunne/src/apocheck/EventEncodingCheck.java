package apocheck;

import apocheck.Encoder.Tok;
import com.megacrit.cardcrawl.events.shrines.WomanInBlue;
import com.megacrit.cardcrawl.events.city.Ghosts;
import com.megacrit.cardcrawl.events.beyond.SensoryStone;
import com.megacrit.cardcrawl.events.beyond.MindBloom;
import com.megacrit.cardcrawl.events.city.CursedTome;
import com.megacrit.cardcrawl.events.city.KnowingSkull;
import com.megacrit.cardcrawl.events.city.ForgottenAltar;
import com.megacrit.cardcrawl.events.city.TheJoust;
import com.megacrit.cardcrawl.events.exordium.GoldenWing;

final class EventEncodingCheck {
    static void check() {
        String[] fish = com.megacrit.cardcrawl.events.exordium.BigFish.OPTIONS;
        expect("BigFish", 0, fish, fish[0] + 26 + fish[1], 26);
        expect("BigFish", 2, fish, fish[2] + 5 + fish[3], 5);
        expect("BigFish", 4, fish, fish[4]);
        String[] shrine = com.megacrit.cardcrawl.events.shrines.GoldShrine.OPTIONS;
        for (int gold : new int[]{50, 100}) {
            expect("GoldShrine", 0, shrine, shrine[0] + gold + shrine[1], gold);
        }
        expect("GoldShrine", 2, shrine, shrine[2]);
        String[] light = com.megacrit.cardcrawl.events.exordium.ShiningLight.OPTIONS;
        expect("ShiningLight", 0, light, light[0] + 18 + light[1], 18);
        String[] halls = com.megacrit.cardcrawl.events.beyond.WindingHalls.OPTIONS;
        expect("WindingHalls", 1, halls, halls[1] + 10 + halls[2], 10);
        String[] blue = WomanInBlue.OPTIONS;
        for (int label = 0; label < 3; label++) {
            int price = 20 + label * 10;
            expect("WomanInBlue", label, blue, blue[label] + price + blue[3], price);
        }
        expect("WomanInBlue", 4, blue, blue[4]);
        expect("WomanInBlue", 5, blue, blue[5] + 5 + blue[6], 5);
        String[] ghosts = Ghosts.OPTIONS;
        for (int label : new int[]{0, 3}) expect("Ghosts", label, ghosts, ghosts[label] + 44 + ghosts[1], 44);
        String[] stone = SensoryStone.OPTIONS;
        expect("SensoryStone", 0, stone, stone[0]);
        expect("SensoryStone", 1, stone, stone[1] + 5 + stone[3], 5);
        expect("SensoryStone", 2, stone, stone[2] + 10 + stone[3], 10);
        for (int label = 0; label < MindBloom.OPTIONS.length; label++) {
            expect("MindBloom", label, MindBloom.OPTIONS, MindBloom.OPTIONS[label]);
        }
        for (int label : new int[]{1, 2, 3, 4}) {
            expect("CursedTome", label, CursedTome.OPTIONS, CursedTome.OPTIONS[label]);
        }
        expect("CursedTome", 5, CursedTome.OPTIONS, CursedTome.OPTIONS[5] + 15 + CursedTome.OPTIONS[6], 15);
        String[] skull = KnowingSkull.OPTIONS;
        expect("KnowingSkull", 5, skull, skull[5] + 90 + skull[6] + 8 + skull[1], 90, 8);
        String[] altar = ForgottenAltar.OPTIONS;
        expect("ForgottenAltar", 2, altar, altar[2] + 5 + altar[3] + 28 + altar[4], 5, 28);
        String[] joust = TheJoust.OPTIONS;
        expect("TheJoust", 1, joust, joust[1] + 50 + joust[2] + 100 + joust[3], 50, 100);
        expect("TheJoust", 4, joust, joust[4] + 50 + joust[5] + 250 + joust[3], 50, 250);
        String[] wing = GoldenWing.OPTIONS;
        expect("GoldenWing", 2, wing, wing[2] + 50 + wing[3] + 80 + wing[4], 50, 80);
        for (String prefix : new String[]{"Buy 3 potions for ", "购买3瓶药水，花费"}) {
            expect("WomanInBlue", 0, new String[]{prefix}, prefix + "40", 40);
        }
        expect("MindBloom", 0, new String[]{""}, "999 gold and 2 curses");
        expect("MoaiHead", 2, new String[]{}, "333 gold");
        expect("ShiningLight", 0, new String[]{"Lose ", " HP. Upgrade 2 cards."}, "Lose 18 HP. Upgrade 2 cards.", 18);
        Designer designer = new Designer();
        for (boolean single : new boolean[]{true, false}) {
            designer.adjustmentUpgradesOne = single;
            designer.cleanUpRemovesCards = single;
            for (int label : new int[]{1, 2, 3, 4}) {
                Tok result = new Tok("OPTION", "options");
                EventOptions.parameters(designer, label, "90 gold, remove 1 and upgrade 1", result);
                int expected = label == 1 ? 50 : label == 2 ? 75 : label == 3 ? 110 : 5;
                if (result.val("o_ev_p1") != expected
                        || result.size() != (!single && label <= 2 ? 2 : 1)
                        || !single && label <= 2 && result.val("o_ev_p2") != 2) {
                    throw new IllegalStateException("Designer parameter regression");
                }
            }
        }
        System.out.println("[Apo] event protocol regression OK: localized fish/shrine/blue/ghost/stone/bloom/tome/skull/altar/joust/wing, Designer variants, Chinese/English fixed numbers");
    }

    private static void expect(String event, int label, String[] fragments, String text, int... expected) {
        Tok result = new Tok("OPTION", "options");
        EventOptions.protocolParameters(event, label, fragments, EventOptions.clean(text), result);
        if (result.size() != expected.length) throw new IllegalStateException("event parameter count " + event);
        for (int i = 0; i < expected.length; i++) {
            if (result.val("o_ev_p" + (i + 1)) != expected[i]) {
                throw new IllegalStateException("event parameter value " + event + "/" + label);
            }
        }
    }

    static final class Designer {
        private int adjustCost = 50, cleanUpCost = 75, fullServiceCost = 110, hpLoss = 5;
        private boolean adjustmentUpgradesOne, cleanUpRemovesCards;
    }
}
