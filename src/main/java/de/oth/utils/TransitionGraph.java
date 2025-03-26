package de.oth.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TransitionGraph {

    private final Map<Transition, List<Transition>> transitions;

    public TransitionGraph() {
        this.transitions = new HashMap<>();
    }

    public void addTransition(int x1, int y1, int dir1, int x2, int y2, int dir2) {
        Transition start = new Transition(x1, y1, dir1);
        Transition end = new Transition(x2, y2, dir2);

        transitions.computeIfAbsent(start, k -> new ArrayList<>()).add(end);
        transitions.computeIfAbsent(end, k -> new ArrayList<>()).add(start);
    }

    public List<Transition> getTransitions(int x, int y, int dir) {
        return transitions.getOrDefault(new Transition(x, y, dir), new ArrayList<>());
    }
}
