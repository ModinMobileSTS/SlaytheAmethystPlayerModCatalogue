package apocheck;

import apocheck.Encoder.Tok;
import java.util.LinkedHashMap;
import java.util.Map;

final class RewardReviewCheck {
    static void check(Encoder encoder) {
        Choices offer = new Choices(encoder);
        offer.global = offer.add("GLOBAL", "scalars").v("decision_kind", 10);
        Tok card = new Tok("ACTION", "card").v("verb", 4).v("sel_loc", 9).v("card_id", 116);
        card.src = 1;
        card.label = "打击";
        offer.moves.add(card);
        offer.skip(1, "跳过");
        offer.seal();
        Details skip = new Details(offer, "CARD_REWARD", new float[]{-10, 2});
        Map<Integer, Details> decisions = new LinkedHashMap<>();
        decisions.put(102, skip);

        Choices rewards = rewards(encoder);
        Details corrected = new Details(rewards, "COMBAT_REWARD", new float[]{3, 2, 1, 0});
        double original = corrected.probs.get(102);
        RewardReview.apply(corrected, decisions);
        require(corrected.best == 0 && corrected.displayed() == 1, "skip seen offer, take gold");
        require(corrected.probs.get(102) == original && corrected.logits[0] == 3,
                "preserve original reward scores");
        require(corrected.title().contains("金币") && corrected.preview.contains("建议跳过"),
                "review header and seen notice");
        require(rewards.moves.get(2).label.equals("查看卡牌"), "unseen offer stays available");

        decisions.put(104, skip);
        Details leave = new Details(rewards(encoder), "COMBAT_REWARD", new float[]{3, -2, 2, 1});
        RewardReview.apply(leave, decisions);
        require(leave.displayed() == 3, "leave after multiple skipped offers");

        Details take = new Details(offer, "CARD_REWARD", new float[]{2, -10});
        decisions.clear();
        decisions.put(102, take);
        Details keep = new Details(rewards(encoder), "COMBAT_REWARD", new float[]{3, 2, 1, 0});
        RewardReview.apply(keep, decisions);
        require(keep.displayed() == 0 && keep.title().contains("打击"), "keep useful card offer");

        offer.moves.clear();
        offer.rows.clear();
        offer.global = offer.add("GLOBAL", "scalars").v("decision_kind", 10);
        offer.option(11, "歌唱碗").v("o_amount", 2);
        offer.skip(1, "跳过");
        offer.seal();
        decisions.put(102, new Details(offer, "CARD_REWARD", new float[]{2, -10}));
        Details bowl = new Details(rewards(encoder), "COMBAT_REWARD", new float[]{3, 2, 1, 0});
        RewardReview.apply(bowl, decisions);
        require(bowl.displayed() == 0 && bowl.title().contains("歌唱碗"), "keep singing bowl offer");

        Map<Integer, Choices> offers = new LinkedHashMap<>();
        offers.put(102, offer);
        String before = RewardReview.key(offers);
        offer.global.v("gold", 100);
        require(!before.equals(RewardReview.key(offers)), "state changes invalidate evaluation key");
        Choices source = rewards(encoder);
        source.global.v("gold", 20).v("deck_size", 2);
        source.card(new com.megacrit.cardcrawl.cards.red.Strike_Red(), 8, null);
        java.util.List<com.megacrit.cardcrawl.cards.AbstractCard> cards = java.util.Arrays.asList(
                new com.megacrit.cardcrawl.cards.red.Defend_Red(),
                new com.megacrit.cardcrawl.cards.red.Bash(),
                new com.megacrit.cardcrawl.cards.red.Strike_Red());
        Choices encoded = RewardReview.buildChoice(source, cards, true, true);
        require(source.global.val("decision_kind") == 9 && encoded.global.val("decision_kind") == 10,
                "independent choice snapshot");
        require(encoded.moves.size() == 5 && encoded.cards.size() == 3
                && encoded.global.val("gold") == 20, "full choice actions and current context");
        for (Tok row : encoded.rows) require(!row.type.equals("OPTION") || row.val("kind") == 11,
                "reward list options excluded from card evaluation");
        for (Tok move : encoded.moves) if (move.val("verb") == 4) {
            require(move.val("sel_loc") == 9 && move.val("purpose") == encoder.code("select_purpose", "CHOOSE"),
                    "reward card selection encoding");
        }
        new Details(encoded, "CARD_REWARD");
        source.global.v("gold", 40);
        cards.get(0).upgrade();
        Choices refreshed = RewardReview.buildChoice(source, cards, true, false);
        require(refreshed.global.val("gold") == 40 && refreshed.moves.get(0).val("upgrades") == 1
                && encoded.moves.get(0).val("upgrades") == 0, "fresh state and changed reward contents");
        System.out.println("[Apo] seen reward skip, remaining rewards, multiple offers, Bowl and refresh OK");
    }

    private static Choices rewards(Encoder encoder) {
        Choices rewards = new Choices(encoder);
        rewards.global = rewards.add("GLOBAL", "scalars").v("decision_kind", 9);
        rewards.option(4, "查看卡牌").v("o_reward_type", 1);
        rewards.option(4, "金币 20").v("o_reward_type", 2).v("o_gold", 20);
        rewards.option(4, "查看卡牌").v("o_reward_type", 1);
        rewards.skip(2, "离开战利品");
        rewards.seal();
        return rewards;
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("reward review: " + message);
    }
}
