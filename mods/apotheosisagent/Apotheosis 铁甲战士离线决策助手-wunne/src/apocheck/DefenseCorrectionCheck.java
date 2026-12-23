package apocheck;

import apocheck.Encoder.Tok;
import com.megacrit.cardcrawl.cards.AbstractCard;
import com.megacrit.cardcrawl.cards.red.Defend_Red;

final class DefenseCorrectionCheck {
    static void check(Encoder encoder) {
        Board board = new Board(encoder);
        AbstractCard plainCard = new Defend_Red();
        AbstractCard upgradedCard = new Defend_Red();
        upgradedCard.upgrade();
        board.cards.put(1, plainCard);
        board.cards.put(2, upgradedCard);
        addAction(board, 1, 0, 5, "防御");
        addAction(board, 2, 1, 8, "防御+");

        Details corrected = new Details(board, "FIGHT", new float[]{2.0f, 1.0f});
        if (corrected.best != 0 || corrected.guarded != 1 || corrected.displayed() != 1
                || !corrected.title().contains("防御+")
                || !corrected.title().contains("人工纠偏")
                || !corrected.title().contains("百分比为原策略")
                || corrected.logits[0] != 2.0f || corrected.logits[1] != 1.0f
                || corrected.probs.get(1) <= corrected.probs.get(2)) {
            throw new IllegalStateException("defense upgrade correction");
        }

        Details originalUpgradeChoice = new Details(board, "FIGHT", new float[]{1.0f, 2.0f});
        if (originalUpgradeChoice.best != 1 || originalUpgradeChoice.guarded >= 0
                || originalUpgradeChoice.displayed() != 1) {
            throw new IllegalStateException("defense upgrade choice preservation");
        }
        Tok plus = board.moves.get(1);
        for (String field : new String[]{"effects3", "magic", "exhaust", "retain"}) {
            plus.v(field, 1);
            if (new Details(board, "FIGHT", new float[]{2, 1}).guarded >= 0) {
                throw new IllegalStateException("defense changed mechanics " + field);
            }
            plus.remove(field);
        }
        plus.v("block", 4);
        if (new Details(board, "FIGHT", new float[]{2, 1}).guarded >= 0) {
            throw new IllegalStateException("defense weaker live block");
        }
        plus.v("block", 8);
        board.cards.put(2, new com.megacrit.cardcrawl.cards.red.TrueGrit());
        if (new Details(board, "FIGHT", new float[]{2, 1}).guarded >= 0) {
            throw new IllegalStateException("defense correction class boundary");
        }
        System.out.println("[Apo] defense-only correction, changed mechanics/live block exclusion and original score preservation OK");
    }

    private static void addAction(Board board, int source, int upgrades, int block, String label) {
        Tok action = new Tok("ACTION", "card").v("verb", 1).v("card_id", 33)
                .v("upgrades", upgrades).v("base_block", block).v("block", block)
                .v("cost", 1).v("cost_for_turn", 1).v("playable_now", 1)
                .v("targeted", 0).v("lethal", 0)
                .v("blk_live", block)
                .v("effects2", block);
        action.src = source;
        action.label = label;
        board.rows.add(action);
        board.moves.add(action);
    }
}
