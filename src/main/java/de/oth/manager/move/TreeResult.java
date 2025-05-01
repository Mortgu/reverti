package de.oth.manager.move;

import de.oth.board.BoardField;

public class TreeResult {
    private BoardField field;
    private final int score;

    public TreeResult(BoardField field, int score) {
        this.field = field;
        this.score = score;
    }

    @Override
    public String toString() {
        return "TreeResult [field=" + field + ", score=" + score + "]";
    }

    public int getScore() {
        return score;
    }

    public BoardField getField() {
        return field;
    }
}