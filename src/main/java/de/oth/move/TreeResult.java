package de.oth.move;

import de.oth.board.BoardField;

public class TreeResult {

    private final BoardField field;
    private int score = 0;

    private int visitedNodes = 0;
    private long time = 0;

    public TreeResult(BoardField field, int score) {
        this.field = field;
        this.score = score;
    }

    @Override
    public String toString() {
        return "TreeResult=[field=" + field + ", score=" + score + ", time=" + time + ", visitedNodes="
                + visitedNodes + "]";
    }

    public void setScore(int score) {
        this.score = score;
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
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