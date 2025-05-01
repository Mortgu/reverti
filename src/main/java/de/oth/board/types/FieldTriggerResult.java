package de.oth.board.types;

import de.oth.board.BoardField;
import de.oth.board.snapshots.FieldTriggerSnapshot;

import java.util.HashSet;

public class FieldTriggerResult {

    private final HashSet<BoardField> result;

    private final FieldTriggerSnapshot snapshot;

    public FieldTriggerResult(HashSet<BoardField> result, FieldTriggerSnapshot snapshot) {
        this.result = result;
        this.snapshot = snapshot;
    }

    public HashSet<BoardField> getResult() {
        return result;
    }

    public FieldTriggerSnapshot getSnapshot() {
        return snapshot;
    }
}
