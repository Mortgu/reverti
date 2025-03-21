package de.oth.map;

import de.oth.utils.Coordinate;

public class Field {

    private final char type;
    private final Coordinate coordinate;

    public Field(char type, Coordinate coordinate) {
        this.type = type;
        this.coordinate = coordinate;
    }

    public char getType() {
        return type;
    }

    public Coordinate getCoordinate() {
        return coordinate;
    }
}
