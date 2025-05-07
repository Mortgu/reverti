package de.oth.move;

import de.oth.board.BoardField;
import de.oth.board.Player;
import de.oth.board.types.FieldProcessor;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

// This class stores a
public class MoveSnapshot {

    /* BoardField before changed */
    private BoardField field;

    /* Previous owner of field (1...9) 9 for expansion-stones. */
    //private final int owner;

    /* The count of the override stones the player had before the move */
    private int overrideStoneCount;

    private HashMap<Integer, HashSet<BoardField>> playerPositions;

    /* Stores all the Fields before they flipped */
    private HashSet<BoardField> enclosedPreviousOwners;

    private HashMap<Integer, HashSet<BoardField>> triggerSnapshot = new HashMap<>();
    private FieldProcessor fieldProcessor;

    public MoveSnapshot(BoardField field) {
        this.field = new BoardField(field);
    }

    public MoveSnapshot(MoveSnapshot other) {
        this.field = new BoardField(other.getField());
    }

    public void setField(BoardField field) {
        this.field = new BoardField(field);
    }

    public BoardField getField() {
        return field;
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

    public void setPlayerPositions(HashMap<Integer, HashSet<BoardField>> playerPositions) {
        this.playerPositions = new HashMap<>();
        for (Map.Entry<Integer, HashSet<BoardField>> entry : playerPositions.entrySet()) {
            this.playerPositions.computeIfAbsent(entry.getKey(), k -> new HashSet<>());
            for (BoardField field : entry.getValue()) {
                this.playerPositions.get(entry.getKey()).add(new BoardField(field));
            }
        }
    }

    public HashMap<Integer, HashSet<BoardField>> getPlayerPositions() {
        return playerPositions;
    }

    public HashMap<Integer, HashSet<BoardField>> getTriggerSnapshot() {
        return triggerSnapshot;
    }

    public void setTriggerSnapshot(HashMap<Integer, HashSet<BoardField>> triggerSnapshot) {
        this.triggerSnapshot = triggerSnapshot;
    }

    public FieldProcessor getFieldProcessor() {
        return fieldProcessor;
    }

    public void setFieldProcessor(FieldProcessor fieldProcessor) {
        this.fieldProcessor = fieldProcessor;
    }
}
