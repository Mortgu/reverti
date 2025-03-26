package de.oth.utils;

import java.util.*;

public class Transition {

    private final Coordinate coordinate;
    private final int direction;

    public Transition(Coordinate coordinate, int direction) {
        this.coordinate = coordinate;
        this.direction = direction;
    }

    @Override
    public boolean equals(Object object) {
        if (object instanceof Transition) {
            Transition transition = (Transition) object;
            return this.coordinate.getX() == 
                transition.getCoordinates().getX() && this.coordinate.getY() == transition.getCoordinates().getY() && this.direction == transition.getDirection();
        }
        return false;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.coordinate.getX(), this.coordinate.getY(), direction);
    }

    public Coordinate getCoordinates() {
        return coordinate;
    }

    public int getDirection() {
        return direction;
    }
}

class TransitionGraph {
    Map<Transition, List<Transition>> transitions = new HashMap<>();

    void addTransition(int x1, int y1, int dir1, int x2, int y2, int dir2) {
        Transition start = new Transition(new Coordinate(x1, y1), dir1);
        Transition end = new Transition(new Coordinate(x2, y2), dir2);

        transitions.computeIfAbsent(start, k -> new ArrayList<>()).add(end);
        transitions.computeIfAbsent(end, k -> new ArrayList<>()).add(start);
    }
}
