package de.oth.move;

public class CacheEntry {

    private final int depth;
    private final int score;

    public CacheEntry(int depth, int score) {
        this.depth = depth;
        this.score = score;
    }

    public int getDepth() {
        return depth;
    }

    public int getScore() {
        return score;
    }
}
