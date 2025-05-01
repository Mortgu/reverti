package de.oth.board.tree;

import de.oth.board.utils.MoveField;

public class TreeResult {
    public int score;
    public MoveField move;

    public TreeResult(MoveField move, int score) {
        this.move = move;
        this.score = score;
    }

    @Override
    public String toString() {
        return "TreeResult{" +
                "score=" + score +
                ", move=" + move +
                '}';
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public MoveField getMove() {
        return move;
    }

    public void setMove(MoveField move) {
        this.move = move;
    }
}
