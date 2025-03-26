package de.oth.utils;

public class Transition {

    private final Coordinate coordinate;
    private final int direction;

    public Transition(Coordinate coordinate, int direction) {
        this.coordinate = coordinate;
        this.direction = direction;
    }

    public Coordinate getCoordinates() {
        return coordinate;
    }

    public int getDirection() {
        return direction;
    }
}
