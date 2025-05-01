package de.oth.board.utils;

import de.oth.board.BoardField;

import java.util.Objects;

public class MoveField {
    private final BoardField boardField;
    private boolean needOverrideStone;
    private boolean visited = false;

    public MoveField(BoardField boardField, boolean needOverrideStone) {
        this.boardField = boardField;
        this.needOverrideStone = needOverrideStone;
    }

    public MoveField(BoardField boardField) {
        this.boardField = boardField;
        this.needOverrideStone = false;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        MoveField other = (MoveField) obj;
        return Objects.equals(boardField, other.boardField);
    }

    @Override
    public int hashCode() {
        return Objects.hash(boardField);
    }

    @Override
    public String toString() {
        return boardField.toString();
    }

    public boolean isVisited() {
        return visited;
    }

    public void setVisited(boolean visited) {
        this.visited = visited;
    }

    public BoardField getBoardField() {
        return boardField;
    }

    public boolean isNeedOverrideStone() {
        return needOverrideStone;
    }

    public void setNeedOverrideStone(boolean needOverrideStone) {
        this.needOverrideStone = needOverrideStone;
    }
}
