package de.oth.utils;

import java.util.Objects;

public class Coordinate {

    private final int x, y;
    private final int hashCode;

    public Coordinate(int x, int y) {
        this.x = x;
        this.y = y;

        // This is needed to make the HashMap work.
        this.hashCode = Objects.hash(x, y);
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void print() {
        System.out.println("(" + x + ", " + y + ")");
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)  return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        Coordinate that = (Coordinate) obj;
        return x == that.x && y == that.y;
    }

    @Override
    public int hashCode() {
        return this.hashCode;
    }
}
