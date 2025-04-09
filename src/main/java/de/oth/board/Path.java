package de.oth.board;

import java.util.Set;

public class Path {

    private Set<Stone> stones;
    private Stone destination;

    public Path(Set<Stone> stones, Stone destination) {
        this.stones = stones;
        this.destination = destination;
    }

    @Override
    public String toString() {
        return "Path{" +
                "stones=" + stones +
                ", destination=" + destination +
                '}';
    }

    public Set<Stone> getStones() {
        return stones;
    }

    public void setStones(Set<Stone> stones) {
        this.stones = stones;
    }

    public Stone getDestination() {
        return destination;
    }

    public void setDestination(Stone destination) {
        this.destination = destination;
    }
}
