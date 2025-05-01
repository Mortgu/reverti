package de.oth.board.snapshots;

import de.oth.board.Board;
import de.oth.board.BoardField;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.stream.Collectors;

// This class stores a
public class MoveSnapshot {

    /* BoardField before changed */
    private final BoardField field;

    /* Previous owner of field (1...9) 9 for expansion-stones. */
    //private final int owner;

    /* The count of the override stones the player had before the move */
    private int overrideStoneCount;

    private HashSet<BoardField> previousPlayerPositions;
    private HashSet<BoardField> playerPositions;

    private HashMap<Integer, HashSet<BoardField>> playersPositions;

    /* Stores all the Fields before they flipped */
    private HashSet<BoardField> enclosedPreviousOwners;

    private FieldTriggerSnapshot fieldTriggerSnapshot;

    public MoveSnapshot(BoardField field) {
        this.field = new BoardField(field);
    }

    public BoardField getField() {
        return field;
    }

    public FieldTriggerSnapshot getFieldTriggerSnapshot() {
        return fieldTriggerSnapshot;
    }

    public HashSet<BoardField> getPreviousPlayerPositions() {
        return previousPlayerPositions;
    }

    public void setPreviousPlayerPositions(HashSet<BoardField> previousPlayerPositions) {
        this.previousPlayerPositions = new HashSet<>();
        for (BoardField field : previousPlayerPositions) {
            this.previousPlayerPositions.add(new BoardField(field));
        }
    }

    public void setFieldTriggerSnapshot(FieldTriggerSnapshot fieldTriggerSnapshot) {
        this.fieldTriggerSnapshot = fieldTriggerSnapshot;
    }

    public int getOverrideStoneCount() {
        return overrideStoneCount;
    }

    public void setOverrideStoneCount(int overrideStoneCount) {
        this.overrideStoneCount = overrideStoneCount;
    }

    public HashSet<BoardField> getEnclosedPreviousOwners() {
        return enclosedPreviousOwners;
    }

    public void setEnclosedPreviousOwners(HashSet<BoardField> enclosedPreviousOwners) {
        this.enclosedPreviousOwners = new HashSet<>();
        for (BoardField field : enclosedPreviousOwners) {
            this.enclosedPreviousOwners.add(new BoardField(field));
        }
    }

    public HashSet<BoardField> getPlayerPositions() {
        return playerPositions;
    }

    public void setPlayerPositions(HashSet<BoardField> playerPositions) {
        this.playerPositions = new HashSet<>();
        for (BoardField field : playerPositions) {
            this.playerPositions.add(new BoardField(field));
        }
    }

    public HashMap<Integer, HashSet<BoardField>> getPlayersPositions() {
        return playersPositions;
    }

    public void setPlayersPositions(HashMap<Integer, HashSet<BoardField>> playersPositions) {
        this.playersPositions = new HashMap<>();
        for (Map.Entry<Integer, HashSet<BoardField>> entry : playersPositions.entrySet()) {
            this.playersPositions.computeIfAbsent(entry.getKey(), k -> new HashSet<>());
            for (BoardField field : entry.getValue()) {
                this.playersPositions.get(entry.getKey()).add(new BoardField(field));
            }
        }
    }
}
