package com.navsysfix;

import com.megacrit.cardcrawl.map.MapRoomNode;

import java.util.List;

/**
 * Path scoring.
 *
 * A route is not judged node by node - that produces paths that are locally
 * optimal and globally suicidal (three questions in a row, an elite with no
 * campfire behind it). The score is therefore
 *
 *     sum(weight(node_i) * decay^i)  +  combo bonus  -  safety penalty
 *
 * where weight already contains base x state x preference (see RouteWeights),
 * decay makes far-away floors count a little less (they are less certain), and
 * the rule layer below handles combinations.
 *
 * Two routes are produced: gold uses a low risk setting, red a high one. The
 * risk slider shifts both, so the two lines keep meaning something different at
 * any setting.
 */
public final class RouteScoring {

    public enum Kind {
        SAFE,
        AGGRESSIVE
    }

    /** Risk used by the neutral ordering of the left-hand list. */
    private static final int NEUTRAL_RISK = 50;

    private static float lastSafeScore;
    private static float lastAggroScore;

    private RouteScoring() {
    }

    /** Best route for the requested kind, or null when the map has no routes. */
    public static List<MapRoomNode> bestRoute(Kind kind) {
        int risk = riskPercent(kind);
        List<MapRoomNode> best = null;
        float bestScore = Float.NEGATIVE_INFINITY;
        for (List<MapRoomNode> path : RouteEnumerator.enumerate()) {
            if (path == null || path.size() < 2) {
                // A one-node path cannot be drawn and is not a suggestion.
                continue;
            }
            float score = scoreNodes(path, risk);
            if (best == null || score > bestScore || (score == bestScore && isPreferred(path, best))) {
                best = path;
                bestScore = score;
            }
        }
        if (kind == Kind.SAFE) {
            lastSafeScore = best == null ? 0.0f : bestScore;
        } else {
            lastAggroScore = best == null ? 0.0f : bestScore;
        }
        return best;
    }

    public static float lastScore(Kind kind) {
        return kind == Kind.SAFE ? lastSafeScore : lastAggroScore;
    }

    /**
     * Risk used for a route kind. The slider (0-100) moves both: gold stays in
     * 0-40 so it keeps dodging elites, red stays in 60-100 so it keeps taking
     * them. At 50 the two land on 20 and 80.
     */
    public static int riskPercent(Kind kind) {
        int slider = Math.max(0, Math.min(100, NavSysConfigPanel.riskTolerance));
        int offset = Math.round(slider * 0.4f);
        return kind == Kind.SAFE ? offset : 60 + offset;
    }

    /** Total score of a node list at the given risk setting. */
    public static float scoreNodes(List<MapRoomNode> path, int risk) {
        if (path == null || path.isEmpty()) {
            return 0.0f;
        }
        float decay = Math.max(0.5f, Math.min(1.0f, NavSysConfigPanel.decayPercent / 100.0f));
        float score = 0.0f;
        float factor = 1.0f;
        for (int i = 0; i < path.size(); i++) {
            // weightInPath also sees the rest of the route (a question mark counts
            // more when a shop follows), which a single node cannot know.
            score += RouteWeights.weightInPath(path, i, risk) * factor;
            factor *= decay;
        }
        score += comboBonus(path);
        return score * safetyFactor(path);
    }

    /** Neutral ordering helper for the left-hand list. */
    public static float neutralScore(List<MapRoomNode> path) {
        return scoreNodes(path, NEUTRAL_RISK);
    }

    /** "Shop before elite" makes the elite far cheaper to clear. */
    private static float comboBonus(List<MapRoomNode> path) {
        float bonus = 0.0f;
        float multiplier = NavSysConfigPanel.shopBeforeEliteBonus / 100.0f - 1.0f;
        if (multiplier <= 0.0f) {
            return 0.0f;
        }
        for (int i = 1; i < path.size(); i++) {
            if (RouteWeights.kindOf(path.get(i)) != RouteWeights.Kind.ELITE) {
                continue;
            }
            if (shopWithinPreviousTwo(path, i)) {
                bonus += RouteWeights.base(RouteWeights.Kind.ELITE) * multiplier;
            }
        }
        return bonus;
    }

    private static boolean shopWithinPreviousTwo(List<MapRoomNode> path, int index) {
        for (int j = Math.max(0, index - 2); j < index; j++) {
            if (RouteWeights.kindOf(path.get(j)) == RouteWeights.Kind.SHOP) {
                return true;
            }
        }
        return false;
    }

    /** Rule layer: the penalties that stop a greedy route from being chosen. */
    private static float safetyFactor(List<MapRoomNode> path) {
        float factor = 1.0f;
        if (longestStreak(path, RouteWeights.Kind.QUESTION) >= 3) {
            factor *= NavSysConfigPanel.questionStreakPenalty / 100.0f;
        }
        if (eliteWithoutRest(path)) {
            factor *= NavSysConfigPanel.eliteNoRestPenalty / 100.0f;
        }
        if (longestNonRestStreak(path) >= 5) {
            factor *= NavSysConfigPanel.noRestStreakPenalty / 100.0f;
        }
        // Low HP with no campfire anywhere ahead is the classic death run.
        if (RouteWeights.hpRatio() <= NavSysConfigPanel.hpLowPercent / 100.0f
                && longestStreak(path, RouteWeights.Kind.REST) == 0) {
            factor *= 0.85f;
        }
        return factor;
    }

    private static int longestStreak(List<MapRoomNode> path, RouteWeights.Kind kind) {
        int longest = 0;
        int current = 0;
        for (MapRoomNode node : path) {
            if (RouteWeights.kindOf(node) == kind) {
                ++current;
                longest = Math.max(longest, current);
            } else {
                current = 0;
            }
        }
        return longest;
    }

    private static int longestNonRestStreak(List<MapRoomNode> path) {
        int longest = 0;
        int current = 0;
        for (MapRoomNode node : path) {
            if (RouteWeights.kindOf(node) == RouteWeights.Kind.REST) {
                current = 0;
            } else {
                ++current;
                longest = Math.max(longest, current);
            }
        }
        return longest;
    }

    /** An elite followed by three or more fights before any campfire. */
    private static boolean eliteWithoutRest(List<MapRoomNode> path) {
        for (int i = 0; i < path.size(); i++) {
            if (RouteWeights.kindOf(path.get(i)) != RouteWeights.Kind.ELITE) {
                continue;
            }
            int fights = 0;
            for (int j = i + 1; j < path.size(); j++) {
                RouteWeights.Kind kind = RouteWeights.kindOf(path.get(j));
                if (kind == RouteWeights.Kind.REST) {
                    break;
                }
                if (kind == RouteWeights.Kind.MONSTER
                        || kind == RouteWeights.Kind.ELITE
                        || kind == RouteWeights.Kind.QUESTION) {
                    ++fights;
                }
            }
            if (fights >= 3) {
                return true;
            }
        }
        return false;
    }

    /** Shorter routes first, then earlier coordinates, for stable output. */
    private static boolean isPreferred(List<MapRoomNode> candidate, List<MapRoomNode> incumbent) {
        if (candidate.size() != incumbent.size()) {
            return candidate.size() < incumbent.size();
        }
        int shared = Math.min(candidate.size(), incumbent.size());
        for (int i = 0; i < shared; i++) {
            MapRoomNode a = candidate.get(i);
            MapRoomNode b = incumbent.get(i);
            if (a == null || b == null || a == b) {
                continue;
            }
            if (a.y != b.y) {
                return a.y < b.y;
            }
            if (a.x != b.x) {
                return a.x < b.x;
            }
        }
        return false;
    }
}
