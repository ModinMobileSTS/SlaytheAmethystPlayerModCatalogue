package apocheck;

import apocheck.Encoder.Tok;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.red.SpotWeakness;
import com.megacrit.cardcrawl.cards.red.Strike_Red;
import com.megacrit.cardcrawl.monsters.AbstractMonster.Intent;

final class IntentCheck {
    static void check(Encoder encoder) {
        Board board = new Board(encoder);
        board.add("GLOBAL", "scalars").v("decision_kind", 1).v("turn", 1)
                .v("act", 2).v("floor", 20).v("hand_size", 2);
        board.add("VALUE", null);
        Tok player = board.add("PLAYER", "scalars").v("hp", 60).v("max_hp", 80)
                .v("energy", 1).v("energy_master", 3)
                .v("character", encoder.code("player_class", "IRONCLAD"));
        player.cr = 1;
        Tok target = board.add("MONSTER", "monsters")
                .v("monster_id", encoder.id("monsters", "GremlinFat"))
                .v("hp", 40).v("max_hp", 40).v("hp_block", 40)
                .v("intent", encoder.code("intent", "UNKNOWN"))
                .v("intent_dmg", 12).v("intent_hits", 3).v("intent_total", 36)
                .v("card_targetable", 1).v("potion_targetable", 1);
        target.cr = 2;
        int source = 0;
        for (AbstractCard card : new AbstractCard[]{new SpotWeakness(), new Strike_Red()}) {
            Tok token = board.add("CARD", "card").v("card_id", encoder.id("cards", card.cardID))
                    .v("loc", 1).v("count", 1).v("cost", card.cost)
                    .v("cost_for_turn", card.costForTurn).v("base_damage", card.baseDamage)
                    .v("damage", card.damage).v("base_block", card.baseBlock)
                    .v("block", card.block).v("magic", card.magicNumber).v("playable_now", 1);
            token.src = ++source;
            encoder.content(token);
            board.play(token, 1, card.cardID, target, card.damage);
        }
        board.finish();
        player.v("incoming", 36).v("incoming_net", 36);
        Details before = new Details(board, "INTENT_TEST");
        CombatIntent.encode(encoder, target, Intent.UNKNOWN, 12, true, 3, false);
        player.v("incoming", target.val("intent_total")).v("incoming_net", target.val("intent_total"));
        Details after = new Details(board, "INTENT_TEST");
        if (target.val("intent") != encoder.code("intent", "UNKNOWN")
                || target.val("intent_dmg") != 0 || target.val("intent_hits") != 0
                || player.val("incoming") != 0) {
            throw new IllegalStateException("non-attack policy input");
        }
        System.out.println("[Apo] unknown intent stale input " + before.header);
        System.out.println("[Apo] unknown intent corrected input " + after.header);
    }
}
