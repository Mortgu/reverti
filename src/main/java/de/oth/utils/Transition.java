package de.oth.utils;

import java.util.*;

public class Transition {

    private final int x, y, direction;

    public Transition(int x, int y, int direction) {
        this.x = x;
        this.y = y;
        this.direction = direction;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || getClass() != object.getClass()) return false;
        Transition that = (Transition) object;
        return x == that.x && y == that.y && direction == that.direction;
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ", " + direction + ")";
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y, direction);
    }

    public int getDirection() {
        return direction;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}

