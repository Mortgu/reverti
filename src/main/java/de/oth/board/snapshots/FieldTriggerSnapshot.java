package de.oth.board.snapshots;

import de.oth.board.BoardField;

import java.util.HashMap;
import java.util.HashSet;

// This class is used to make a snapshot regarding the inversion and choice fields
public class FieldTriggerSnapshot {
    private final HashMap<Integer, HashSet<BoardField>> fields;

    public FieldTriggerSnapshot(HashMap<Integer, HashSet<BoardField>> fields) {
        this.fields = fields;
    }

    public FieldTriggerSnapshot() {
        this.fields = new HashMap<>();
    }

    public HashMap<Integer, HashSet<BoardField>> getFields() {
        return fields;
    }
}
