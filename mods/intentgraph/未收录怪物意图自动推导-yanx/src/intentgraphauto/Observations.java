package intentgraphauto;

import basemod.ReflectionHacks;
import com.megacrit.cardcrawl.actions.GameActionManager;
import com.megacrit.cardcrawl.dungeons.AbstractDungeon;
import com.megacrit.cardcrawl.monsters.AbstractMonster;
import com.megacrit.cardcrawl.rooms.AbstractRoom;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Samples the intent state machine of every monster in the current combat once per turn
 * and learns "current move -> next move" transitions, so monsters that Intent Graph has
 * no hand written graph for can still be displayed.
 */
public final class Observations {

    /** How many distinct recent states are kept for the history chain. */
    private static final int MAX_HISTORY = 4;
    /** Upper bound of learned states per monster identity. */
    private static final int MAX_STATES = 96;
    /** Upper bound of learned transition sources per monster identity. */
    private static final int MAX_TRANSITION_SOURCES = 64;

    private static final Map<AbstractMonster, Trace> TRACES = new IdentityHashMap<>();
    private static final Map<String, LearnedMonster> LEARNED = new HashMap<>();

    private static AbstractRoom lastRoom;

    private Observations() {
    }

    /** Clears per instance history (learned data is intentionally kept for the session). */
    public static void resetInstances() {
        TRACES.clear();
        lastRoom = null;
    }

    /** One observed (nextMove, intent) state. */
    public static final class State {
        public final byte move;
        public final AbstractMonster.Intent intent;
        public final String intentName;
        /** Damage per hit, -1 when unknown. */
        public final int damage;
        /** Multi attack amount, 0 or 1 when it is not a multi attack. */
        public final int multi;
        public final String key;

        State(byte move, AbstractMonster.Intent intent, int damage, int multi) {
            this.move = move;
            this.intent = intent;
            this.intentName = intent == null ? "NONE" : intent.name();
            this.damage = damage;
            this.multi = multi;
            this.key = move + "/" + this.intentName;
        }
    }

    /** A learned next state with its observed weight. */
    public static final class Branch {
        public final State state;
        public final int count;
        public final int percent;

        Branch(State state, int count, int percent) {
            this.state = state;
            this.count = count;
            this.percent = percent;
        }
    }

    private static final class Trace {
        int turn = Integer.MIN_VALUE;
        State last;
        final List<State> recent = new ArrayList<>();
    }

    private static final class LearnedMonster {
        final Map<String, State> states = new HashMap<>();
        final Map<String, Map<String, Integer>> transitions = new HashMap<>();
    }

    /**
     * Reads the live state of a monster. Returns null when the monster has no rolled intent yet.
     */
    public static State snapshot(AbstractMonster monster) {
        if (monster == null) {
            return null;
        }
        AbstractMonster.Intent intent = monster.intent;
        if (intent == null || intent == AbstractMonster.Intent.DEBUG) {
            return null;
        }
        int damage = -1;
        int multi = 0;
        try {
            damage = monster.getIntentDmg();
            Object multiValue = ReflectionHacks.getPrivate(monster, AbstractMonster.class, "intentMultiAmt");
            if (multiValue instanceof Integer) {
                multi = ((Integer) multiValue).intValue();
            }
        } catch (Throwable ignored) {
            // keep defaults
        }
        return new State(monster.nextMove, intent, damage, multi);
    }

    /** Called once per rendered frame; records at most one sample per turn and monster. */
    public static void observe() {
        if (AbstractDungeon.player == null || AbstractDungeon.getCurrMapNode() == null) {
            return;
        }
        AbstractRoom room = AbstractDungeon.getCurrRoom();
        if (room == null || room.monsters == null || room.monsters.monsters == null) {
            return;
        }
        if (room.phase != AbstractRoom.RoomPhase.COMBAT) {
            return;
        }
        if (room != lastRoom) {
            lastRoom = room;
            TRACES.clear();
        }
        GameActionManager actions = AbstractDungeon.actionManager;
        if (actions == null || actions.actions == null || !actions.actions.isEmpty()) {
            return;
        }
        int turn = GameActionManager.turn;
        for (AbstractMonster monster : room.monsters.monsters) {
            if (monster == null || monster.isDeadOrEscaped()) {
                continue;
            }
            State state = snapshot(monster);
            if (state == null) {
                continue;
            }
            Trace trace = TRACES.get(monster);
            if (trace == null) {
                trace = new Trace();
                TRACES.put(monster, trace);
            }
            if (trace.turn == turn) {
                continue;
            }
            if (trace.last != null) {
                learn(monster, trace.last.key, state.key);
            }
            trace.last = state;
            trace.turn = turn;
            trace.recent.add(state);
            while (trace.recent.size() > MAX_HISTORY) {
                trace.recent.remove(0);
            }
            rememberState(monster, state);
        }
    }

    public static State currentState(AbstractMonster monster) {
        Trace trace = TRACES.get(monster);
        if (trace != null && trace.last != null) {
            return trace.last;
        }
        return snapshot(monster);
    }

    /** Recent states of this monster instance, oldest first, ending with the current one. */
    public static List<State> recentStates(AbstractMonster monster) {
        Trace trace = TRACES.get(monster);
        if (trace == null || trace.recent.isEmpty()) {
            State current = currentState(monster);
            if (current == null) {
                return Collections.emptyList();
            }
            return Collections.singletonList(current);
        }
        return new ArrayList<>(trace.recent);
    }

    /** Learned next states for the current state, most frequent first. */
    public static List<Branch> nextBranches(AbstractMonster monster) {
        State current = currentState(monster);
        if (current == null) {
            return Collections.emptyList();
        }
        LearnedMonster learned = LEARNED.get(identityKey(monster));
        if (learned == null) {
            return Collections.emptyList();
        }
        Map<String, Integer> targets = learned.transitions.get(current.key);
        if (targets == null || targets.isEmpty()) {
            return Collections.emptyList();
        }
        int total = 0;
        for (Integer value : targets.values()) {
            total += value.intValue();
        }
        if (total <= 0) {
            return Collections.emptyList();
        }
        List<Branch> branches = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : targets.entrySet()) {
            State state = learned.states.get(entry.getKey());
            if (state == null) {
                continue;
            }
            int count = entry.getValue().intValue();
            int percent = Math.round(count * 100f / total);
            branches.add(new Branch(state, count, Math.max(1, percent)));
        }
        Collections.sort(branches, new Comparator<Branch>() {
            @Override
            public int compare(Branch left, Branch right) {
                return Integer.compare(right.count, left.count);
            }
        });
        return branches;
    }

    private static void learn(AbstractMonster monster, String fromKey, String toKey) {
        LearnedMonster learned = learnedFor(monster);
        Map<String, Integer> targets = learned.transitions.get(fromKey);
        if (targets == null) {
            if (learned.transitions.size() >= MAX_TRANSITION_SOURCES) {
                return;
            }
            targets = new HashMap<>();
            learned.transitions.put(fromKey, targets);
        }
        Integer count = targets.get(toKey);
        targets.put(toKey, count == null ? 1 : count + 1);
    }

    private static void rememberState(AbstractMonster monster, State state) {
        LearnedMonster learned = learnedFor(monster);
        if (learned.states.size() >= MAX_STATES && !learned.states.containsKey(state.key)) {
            return;
        }
        learned.states.put(state.key, state);
    }

    private static LearnedMonster learnedFor(AbstractMonster monster) {
        String key = identityKey(monster);
        LearnedMonster learned = LEARNED.get(key);
        if (learned == null) {
            learned = new LearnedMonster();
            LEARNED.put(key, learned);
        }
        return learned;
    }

    private static String identityKey(AbstractMonster monster) {
        String id = monster.id == null ? "" : monster.id;
        return monster.getClass().getName() + "#" + id;
    }
}
