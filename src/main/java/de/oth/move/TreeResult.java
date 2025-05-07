package de.oth.move;

import de.oth.board.BoardField;

public class TreeResult {
    private BoardField field;
    private int score = 0;
    private int visitedNodes = 0;

    public TreeResult(BoardField field, int score) {
        this.field = field;
        this.score = score;
    }

    @Override
    public String toString() {
        return "TreeResult=[field=" + field + ", score=" + score + ", visitedNodes="
                + visitedNodes + "]";
    }

    public int getScore() {
        return score;
    }

    public BoardField getField() {
        return field;
    }

    public int getVisitedNodes() {
        return visitedNodes;
    }

    public void setVisitedNodes(int visitedNodes) {
        this.visitedNodes = visitedNodes;
    }

}