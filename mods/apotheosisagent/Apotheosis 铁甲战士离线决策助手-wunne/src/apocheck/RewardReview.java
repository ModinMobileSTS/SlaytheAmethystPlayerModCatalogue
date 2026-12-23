package apocheck;

import apocheck.Encoder.Tok;
import com.megacrit.cardcrawl.rewards.RewardItem;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import static com.megacrit.cardcrawl.dungeons.AbstractDungeon.*;
import selfsts.protocol.ChoiceScreenUtils;

final class RewardReview {
    private final Map<RewardItem, Boolean> seen = new IdentityHashMap<>();
    private Object roomOwner;
    private Object playerOwner;

    // Capture game objects on the update thread. Workers receive encoded boards only.
    Map<Integer, Choices> capture(Board board, String mode) {
        Object room = getCurrRoom();
        if (room != roomOwner || player != playerOwner) {
            seen.clear();
            roomOwner = room;
            playerOwner = player;
        }
        Map<Integer, Choices> offers = new LinkedHashMap<>();
        if (combatRewardScreen == null) return offers;
        seen.keySet().removeIf(r -> r.isDone || r.ignoreReward
                || !combatRewardScreen.rewards.contains(r));
        if ("CARD_REWARD".equals(mode) && cardRewardScreen.rItem != null
                && combatRewardScreen.rewards.contains(cardRewardScreen.rItem)
                && cardRewardScreen.rewardGroup == cardRewardScreen.rItem.cards) {
            seen.put(cardRewardScreen.rItem, ChoiceScreenUtils.isCardRewardSkipAvailable());
        }
        if (!"COMBAT_REWARD".equals(mode)) return offers;
        for (Tok action : board.moves) {
            RewardItem reward = ((Choices) board).rewardItems.get(action.src);
            if (reward == null || action.val("o_reward_type") != 1
                    || !seen.containsKey(reward) || reward.cards == null) continue;
            Choices choice = buildChoice(board, reward.cards, seen.get(reward),
                    seen.get(reward) && player.hasRelic("Singing Bowl"));
            if (!choice.moves.isEmpty() && choice.cards.size() == reward.cards.size()) {
                offers.put(action.src, choice);
            }
        }
        return offers;
    }

    static Choices buildChoice(Board board, List<com.megacrit.cardcrawl.cards.AbstractCard> cards,
                               boolean canSkip, boolean bowl) {
            Choices choice = new Choices(board.e);
            for (Tok row : board.rows) {
                if (row.label != null || "OPTION".equals(row.type)) continue;
                Tok copy = SearchProbe.copy(row);
                choice.rows.add(copy);
                if ("GLOBAL".equals(copy.type)) choice.global = copy;
                if ("CARD".equals(copy.type)) choice.source = Math.max(choice.source, copy.src);
            }
            int purpose = board.e.code("select_purpose", "CHOOSE");
            choice.global.remove("skip_meaning");
            choice.global.v("decision_kind", 10).v("select_min", 1).v("select_max", 1)
                    .v("select_can_cancel", canSkip ? 1 : 0)
                    .v("select_purpose", purpose);
            for (com.megacrit.cardcrawl.cards.AbstractCard card : cards) choice.card(card, 9, "");
            if (canSkip) choice.skip(1, "跳过");
            if (bowl) {
                choice.option(11, "歌唱碗").v("o_amount", 2);
            }
            for (Tok move : choice.moves) if (move.val("verb") == 4) move.v("purpose", purpose);
            choice.seal();
            return choice;
    }

    static String key(Map<Integer, Choices> offers) {
        StringBuilder key = new StringBuilder();
        for (Map.Entry<Integer, Choices> offer : offers.entrySet()) {
            key.append('|').append(offer.getKey());
            for (Tok row : offer.getValue().rows) {
                key.append(row.type).append(new TreeMap<>(row)).append(row.src).append(row.label);
            }
        }
        return key.toString();
    }

    static void review(Details result, Map<Integer, Choices> offers) {
        Map<Integer, Details> decisions = new LinkedHashMap<>();
        for (Map.Entry<Integer, Choices> offer : offers.entrySet()) {
            decisions.put(offer.getKey(), new Details(offer.getValue(), "CARD_REWARD"));
        }
        apply(result, decisions);
    }

    static void apply(Details result, Map<Integer, Details> decisions) {
        List<Integer> skipped = new ArrayList<>();
        for (Tok action : result.board.moves) {
            Details decision = decisions.get(action.src);
            if (decision == null || action.val("o_reward_type") != 1) continue;
            Tok selected = decision.board.moves.get(decision.best);
            if (selected.val("verb") == 7 && selected.val("skip") == 1) {
                skipped.add(action.src);
                action.label = "已查看·建议跳过";
            } else {
                action.label = "查看卡牌·建议" + selected.label;
            }
        }
        if (decisions.isEmpty()) return;
        int recommended = result.best;
        if (skipped.contains(result.board.moves.get(recommended).src)) {
            recommended = -1;
            for (int i = 0; i < result.logits.length; i++) {
                if (skipped.contains(result.board.moves.get(i).src)) continue;
                if (recommended < 0 || result.logits[i] > result.logits[recommended]) recommended = i;
            }
        }
        if (recommended >= 0) {
            result.guarded = recommended;
            result.rewardTitle = "奖励复核：" + result.board.moves.get(recommended).label
                    + "  ·  百分比为原策略";
        } else {
            result.rewardTitle = "奖励复核：已查看，建议跳过这组牌  ·  百分比为原策略";
        }
        if (!skipped.isEmpty()) result.preview = "已查看，建议跳过" + skipped.size() + "组卡牌奖励";
        System.out.println("[ApoReward] reviewed=" + decisions.size() + " skipped=" + skipped.size()
                + " original=" + result.best + " displayed=" + result.displayed());
    }
}
