package de.oth.move;

import de.oth.board.BoardField;

import java.util.Objects;

public class WeightedMove  {

    private BoardField boardField;
    private int enclosingEnemies = 0;
    private int accumulatedScore;

    public WeightedMove(BoardField boardField, int accumulatedScore) {
        this.boardField = boardField;
        this.accumulatedScore = accumulatedScore;
    }

    public WeightedMove() {
    }

    @Override
    public String toString() {
        return "(" + boardField.getColumn() + ", " + boardField.getRow() + ", " + enclosingEnemies + ")";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        WeightedMove field = (WeightedMove) obj;
        return field.getBoardField() == boardField;
    }

    @Override
    public int hashCode() {
        return Objects.hash(boardField.getRow(), boardField.getColumn());
    }

    public BoardField getBoardField() {
        return boardField;
    }

    public void setBoardField(BoardField boardField) {
        this.boardField = boardField;
    }

    public int getAccumulatedScore() {
        return accumulatedScore;
    }

    public void setAccumulatedScore(int accumulatedScore) {
        this.accumulatedScore = accumulatedScore;
    }

    public int getEnclosingEnemies() {
        return enclosingEnemies;
    }

    public void increaseSurroundingEnemyCount() {
        this.enclosingEnemies++;
    }

    public void setEnclosingEnemies(int enclosingEnemies) {
        this.enclosingEnemies = enclosingEnemies;
    }
}
