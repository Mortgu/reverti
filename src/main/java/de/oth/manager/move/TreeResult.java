package de.oth.manager.move;

import de.oth.board.Stone;

public class TreeResult {
    private Stone stone;
    private final int score;

    public TreeResult(Stone stone, int score) {
        this.stone = stone;
        this.score = score;
    }

    @Override
    public String toString() {
        return "TreeResult [stone=" + stone + ", score=" + score + "]";
    }

    public int getScore() {
        return score;
    }

    public void setStone(Stone stone) {
        this.stone = stone;
    }
}